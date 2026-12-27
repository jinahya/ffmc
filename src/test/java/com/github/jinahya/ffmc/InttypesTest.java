package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;
import com.github.jinahya.ffmc.inttypes.type._T_intmax_t;
import com.github.jinahya.ffmc.inttypes.type._T_imaxdiv_t;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InttypesTest {

    private static final long ERANGE = 34L; // glibc, musl, and macOS

    private static int errno(final MemorySegment state) {
        final VarHandle handle = Linker.Option.captureStateLayout()
                .varHandle(MemoryLayout.PathElement.groupElement("errno"));
        return (int) handle.get(state, 0L);
    }

    /**
     * Allocates a wide string; {@code wchar_t} of 4 bytes on glibc, musl, and macOS.
     */
    private static MemorySegment wide(final Arena arena, final String s) {
        final var cps = s.codePoints().toArray();
        final var segment = arena.allocate(Handles.WCHAR_T, cps.length + 1L);
        for (int i = 0; i < cps.length; i++) {
            segment.setAtIndex(ValueLayout.JAVA_INT, i, cps[i]);
        }
        return segment;
    }

    @Test
    void intmax_t() {
        assertEquals(8L, _T_intmax_t.LAYOUT.byteSize());
    }

    @Test
    void imaxabs() throws Throwable {
        assertEquals(42L, Inttypes.imaxabs(-42L));
        assertEquals(Long.MAX_VALUE, Inttypes.imaxabs(-Long.MAX_VALUE));
        assertEquals(0L, Inttypes.imaxabs(0L));
    }

    @Test
    void imaxdiv() throws Throwable {
        assertEquals(new _T_imaxdiv_t(3L, 1L), Inttypes.imaxdiv(10L, 3L));
        assertEquals(new _T_imaxdiv_t(-3L, -1L), Inttypes.imaxdiv(-10L, 3L));
        assertEquals(new _T_imaxdiv_t(Long.MIN_VALUE, 0L), Inttypes.imaxdiv(Long.MIN_VALUE, 1L));
        assertEquals(16L, _T_imaxdiv_t.LAYOUT.byteSize());
        assertThrows(IllegalArgumentException.class, () -> Inttypes.imaxdiv(1L, 0L));
        assertThrows(IllegalArgumentException.class, () -> Inttypes.imaxdiv(Long.MIN_VALUE, -1L));
    }

    @Test
    void strtoimax() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(255L, Inttypes.strtoimax(arena.allocateFrom("ff"), MemorySegment.NULL, 16));
            assertEquals(-12L, Inttypes.strtoimax(arena.allocateFrom("  -12"), MemorySegment.NULL, 10));
            assertEquals(255L, Inttypes.strtoimax(arena, "ff", 16));
            assertEquals(-12L, Inttypes.strtoimax("  -12", 10));
            assertEquals(12L, Inttypes.strtoimax("12abc", 10));
            assertEquals(Long.MAX_VALUE, Inttypes.strtoimax("99999999999999999999", 10));
            assertThrows(NullPointerException.class, () -> Inttypes.strtoimax(null, "1", 10));
            assertThrows(NullPointerException.class, () -> Inttypes.strtoimax(arena, null, 10));
            assertThrows(NullPointerException.class, () -> Inttypes.strtoimax(null, 10));
            final var nptr = arena.allocateFrom("12abc");
            final var endptr = arena.allocate(ValueLayout.ADDRESS);
            assertEquals(12L, Inttypes.strtoimax(nptr, endptr, 10));
            assertEquals(nptr.address() + 2L, endptr.get(ValueLayout.ADDRESS, 0L).address());
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            assertEquals(Long.MAX_VALUE,
                         Inttypes.strtoimax(arena.allocateFrom("99999999999999999999"), MemorySegment.NULL, 10,
                                            state));
            assertEquals(ERANGE, errno(state));
        }
    }

    @Test
    void strtoumax() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(-1L, Inttypes.strtoumax(arena.allocateFrom("18446744073709551615"), MemorySegment.NULL, 10));
            assertEquals(-1L, Inttypes.strtoumax(arena.allocateFrom("-1"), MemorySegment.NULL, 10));
            assertEquals(-1L, Inttypes.strtoumax(arena, "18446744073709551615", 10));
            assertEquals(255L, Inttypes.strtoumax("0xff", 0));
            assertEquals(-1L, Inttypes.strtoumax("-1", 10));
            assertThrows(NullPointerException.class, () -> Inttypes.strtoumax(null, "1", 10));
            assertThrows(NullPointerException.class, () -> Inttypes.strtoumax(arena, null, 10));
            assertThrows(NullPointerException.class, () -> Inttypes.strtoumax(null, 10));
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            assertEquals(-1L, Inttypes.strtoumax(arena.allocateFrom("18446744073709551616"), MemorySegment.NULL, 10,
                                                 state));
            assertEquals(ERANGE, errno(state));
        }
    }

    @Test
    void strtoChecksArguments() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.strtoimax(MemorySegment.NULL, MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.strtoumax(arena.allocateFrom("12").asSlice(0L, 2L), MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.strtoimax(arena.allocateFrom("12"), arena.allocate(1L), 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.strtoimax(arena.allocateFrom("12"), MemorySegment.NULL, 10,
                                                  arena.allocate(1L)));
        }
    }

    @Test
    void strtoRejectsReadOnlyEndptr() {
        try (var arena = Arena.ofConfined()) {
            final var endptr = arena.allocate(ValueLayout.ADDRESS).asReadOnly();
            final var e = assertThrows(IllegalArgumentException.class,
                                       () -> Inttypes.strtoimax(arena.allocateFrom("1"), endptr, 10));
            assertEquals("endptr is read-only", e.getMessage());
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.wcstoumax(wide(arena, "1"), endptr, 10));
        }
    }

    @Test
    void wcstoimax() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(-255L, Inttypes.wcstoimax(wide(arena, " -ff"), MemorySegment.NULL, 16));
            final var nptr = wide(arena, "34x");
            final var endptr = arena.allocate(ValueLayout.ADDRESS);
            assertEquals(34L, Inttypes.wcstoimax(nptr, endptr, 0));
            assertEquals(nptr.address() + 2L * Handles.WCHAR_T.byteSize(),
                         endptr.get(ValueLayout.ADDRESS, 0L).address());
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            assertEquals(Long.MIN_VALUE,
                         Inttypes.wcstoimax(wide(arena, "-99999999999999999999"), MemorySegment.NULL, 10, state));
            assertEquals(ERANGE, errno(state));
        }
    }

    @Test
    void wcstoumax() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(-1L, Inttypes.wcstoumax(wide(arena, "ffffffffffffffff"), MemorySegment.NULL, 16));
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            assertEquals(-1L, Inttypes.wcstoumax(wide(arena, "1ffffffffffffffff"), MemorySegment.NULL, 16, state));
            assertEquals(ERANGE, errno(state));
        }
    }

    @Test
    void wcstoChecksArguments() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.wcstoimax(MemorySegment.NULL, MemorySegment.NULL, 10));
            final var w = wide(arena, "12");
            // unterminated: without the null wide character
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.wcstoimax(w.asSlice(0L, 2L * Handles.WCHAR_T.byteSize()), MemorySegment.NULL,
                                                  10));
            // a byte-wide null is not a null wide character
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.wcstoumax(arena.allocateFrom("12"), MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.wcstoumax(w, arena.allocate(1L), 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Inttypes.wcstoumax(w, MemorySegment.NULL, 10, arena.allocate(1L)));
        }
    }
}
