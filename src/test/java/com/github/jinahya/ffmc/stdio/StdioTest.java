package com.github.jinahya.ffmc.stdio;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StdioTest {

    @Test
    void clearerrClearsErrorIndicator() throws Throwable {
        final var stderr = Stdio.Macro.stderr();
        Stdio.clearerr(stderr);
        assertEquals(0, Stdio.ferror(stderr));
    }

    @Test
    void clearerrRejectsNullStream() {
        assertThrows(NullPointerException.class, () -> Stdio.clearerr(null));
        assertThrows(IllegalArgumentException.class, () -> Stdio.clearerr(MemorySegment.NULL));
    }

    @Test
    void fputsWritesToStderr() throws Throwable {
        System.err.flush();
        try (var arena = Arena.ofConfined()) {
            final var stderr = Stdio.Macro.stderr();
            assertTrue(Stdio.fputs(arena, "fputs to stderr\n", stderr) >= 0);
            assertEquals(0, Stdio.fflush(stderr));
            assertEquals(0, Stdio.ferror(stderr));
        }
    }

    @Test
    void fputsWritesSegmentToStderr() throws Throwable {
        System.err.flush();
        try (var arena = Arena.ofConfined()) {
            final var stderr = Stdio.Macro.stderr();
            assertTrue(Stdio.fputs(arena.allocateFrom("fputs segment to stderr\n"), stderr) >= 0);
            assertEquals(0, Stdio.fflush(stderr));
            assertEquals(0, Stdio.ferror(stderr));
        }
    }

    @Test
    void fputsRejectsNullString() {
        final var stderr = Stdio.Macro.stderr();
        assertThrows(NullPointerException.class, () -> Stdio.fputs((MemorySegment) null, stderr));
        assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(MemorySegment.NULL, stderr));
    }

    @Test
    void fputsRejectsUnterminatedString() {
        final var stderr = Stdio.Macro.stderr();
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("abc"); // 4 bytes: 'a', 'b', 'c', '\0'
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(s.asSlice(0L, 3L), stderr));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(s.asSlice(0L, 0L), stderr));
        }
    }

    @Test
    void fputsAcceptsReinterpretedPointer() throws Throwable {
        System.err.flush();
        final var stderr = Stdio.Macro.stderr();
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("fputs reinterpreted pointer to stderr\n");
            final var pointer = MemorySegment.ofAddress(s.address()); // zero-length, as received from C
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(pointer, stderr));
            assertTrue(Stdio.fputs(pointer.reinterpret(Long.MAX_VALUE), stderr) >= 0);
            assertEquals(0, Stdio.fflush(stderr));
        }
    }

    @Test
    void fputsRejectsNullStream() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(NullPointerException.class, () -> Stdio.fputs(arena, "", null));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(arena, "", MemorySegment.NULL));
        }
    }
}
