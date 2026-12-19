package com.github.jinahya.ffmc.stdio;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StdioReadOnlyTest {

    @Test
    void outputsMustBeWritable() throws Throwable {
        final var stream = Stdio.tmpfile();
        try (var arena = Arena.ofConfined()) {
            final var buffer = arena.allocate(64L).asReadOnly();
            assertThrows(IllegalArgumentException.class, () -> Stdio.fgets(buffer, 64, stream));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fread(buffer, 1L, 64L, stream));
            assertThrows(IllegalArgumentException.class, () -> Stdio.sprintf(arena, buffer, "x"));
            assertThrows(IllegalArgumentException.class, () -> Stdio.snprintf(arena, buffer, 64L, "x"));
            assertEquals(1, Stdio.snprintf(arena, buffer, 0L, "x")); // writes nothing
            assertThrows(IllegalArgumentException.class, () -> Stdio.sprintf(buffer, arena.allocateFrom("x")));
            final var i = arena.allocate(JAVA_INT).asReadOnly();
            assertThrows(IllegalArgumentException.class, () -> Stdio.fscanf(stream, arena.allocateFrom("%d"), i));
            assertThrows(IllegalArgumentException.class, () -> Stdio.sscanf(arena, "1", "%d", i));
        } finally {
            Stdio.fclose(stream);
        }
    }
}
