package com.github.jinahya.ffmc.stdlib;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StdlibReadOnlyTest {

    @Test
    void outputsMustBeWritable() {
        try (var arena = Arena.ofConfined()) {
            final var buffer = arena.allocate(64L).asReadOnly();
            assertThrows(IllegalArgumentException.class, () -> Stdlib.strfromd(buffer, 64L, arena.allocateFrom("%f"), 1.0d));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.mbtowc(buffer, arena.allocateFrom("a"), 1L));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.wctomb(buffer, 'a'));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.wcstombs(buffer, arena.allocate(8L), 8L));
            final var ints = arena.allocateFrom(JAVA_INT, 3, 1, 2).asReadOnly();
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.qsort(ints, 3L, 4L, (a, b) -> 0));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtol(arena.allocateFrom("1"), buffer, 10));
        }
    }
}
