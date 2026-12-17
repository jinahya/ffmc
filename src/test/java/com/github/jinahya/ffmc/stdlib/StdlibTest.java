package com.github.jinahya.ffmc.stdlib;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StdlibTest {

    @Test
    void abs() throws Throwable {
        assertEquals(42, Stdlib.abs(-42));
        assertEquals(42, Stdlib.abs(42));
        assertEquals(0, Stdlib.abs(0));
    }

    @Test
    void getenv() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var path = Stdlib.getenv(arena, "PATH");
            assertNotEquals(MemorySegment.NULL, path);
            assertEquals(System.getenv("PATH"), path.getString(0L));
            assertEquals(MemorySegment.NULL, Stdlib.getenv(arena, "FFMC_SURELY_NOT_SET"));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.getenv(arena.allocateFrom("PATH").asSlice(0L, 4L))); // unterminated
        }
    }

    // ------------------------------------------------------------------------------------------------------- strtoll

    @Test
    void strtollConverts() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(255L, Stdlib.strtoll(arena.allocateFrom("ff"), MemorySegment.NULL, 16));
            assertEquals(-12L, Stdlib.strtoll(arena.allocateFrom("  -12"), MemorySegment.NULL, 10));
            assertEquals(0x1fL, Stdlib.strtoll(arena.allocateFrom("0x1f"), MemorySegment.NULL, 0));
        }
    }

    @Test
    void strtollStoresEndptr() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var nptr = arena.allocateFrom("12abc");
            final var endptr = arena.allocate(ValueLayout.ADDRESS);
            assertEquals(12L, Stdlib.strtoll(nptr, endptr, 10));
            assertEquals(2L, endptr.get(ValueLayout.ADDRESS, 0L).address() - nptr.address()); // "abc" remains

            final var none = arena.allocateFrom("abc");
            assertEquals(0L, Stdlib.strtoll(none, endptr, 10));
            assertEquals(none.address(), endptr.get(ValueLayout.ADDRESS, 0L).address()); // nothing converted
        }
    }

    @Test
    void strtollCapturesErrnoOnOverflow() throws Throwable {
        final var layout = Linker.Option.captureStateLayout();
        final var errno = layout.varHandle(MemoryLayout.PathElement.groupElement("errno"));
        try (var arena = Arena.ofConfined()) {
            final var state = arena.allocate(layout);
            assertEquals(Long.MAX_VALUE,
                         Stdlib.strtoll(arena.allocateFrom("99999999999999999999"), MemorySegment.NULL, 10, state));
            final int ERANGE = 34; // on glibc, musl, and macOS
            assertEquals(ERANGE, (int) errno.get(state, 0L));
            assertEquals(Long.MIN_VALUE,
                         Stdlib.strtoll(arena.allocateFrom("-99999999999999999999"), MemorySegment.NULL, 10, state));
            assertEquals(ERANGE, (int) errno.get(state, 0L));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoll(arena.allocateFrom("1"), MemorySegment.NULL, 10, arena.allocate(1L)));
        }
    }

    @Test
    void strtollChecksArguments() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoll(MemorySegment.NULL, MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoll(arena.allocateFrom("12").asSlice(0L, 2L), MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoll(arena.allocateFrom("12"), arena.allocate(1L), 10)); // endptr too small
        }
    }

    // --------------------------------------------------------------------------------------------------------- qsort

    @Test
    void qsortSortsWithJavaComparator() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var base = arena.allocateFrom(ValueLayout.JAVA_INT, 5, 3, 9, 1, 7);
            Stdlib.qsort(base, 5L, Integer.BYTES,
                         Comparator.comparingInt(e -> e.get(ValueLayout.JAVA_INT, 0L)));
            assertArrayEquals(new int[]{1, 3, 5, 7, 9}, base.toArray(ValueLayout.JAVA_INT));
        }
    }

    @Test
    void qsortPassesElementsOfSize() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var base = arena.allocateFrom(ValueLayout.JAVA_LONG, 3L, 1L, 2L);
            Stdlib.qsort(base, 3L, Long.BYTES, (a, b) -> {
                assertEquals(Long.BYTES, a.byteSize());
                assertEquals(Long.BYTES, b.byteSize());
                return Long.compare(b.get(ValueLayout.JAVA_LONG, 0L), a.get(ValueLayout.JAVA_LONG, 0L)); // descending
            });
            assertArrayEquals(new long[]{3L, 2L, 1L}, base.toArray(ValueLayout.JAVA_LONG));
        }
    }

    @Test
    void qsortRethrowsComparatorFailure() {
        try (var arena = Arena.ofConfined()) {
            final var base = arena.allocateFrom(ValueLayout.JAVA_INT, 2, 1, 3);
            final var failure = new IllegalStateException("boom");
            final var thrown = assertThrows(IllegalStateException.class, () -> Stdlib.qsort(base, 3L, Integer.BYTES,
                                                                                            (a, b) -> {
                                                                                                throw failure;
                                                                                            }));
            assertSame(failure, thrown);
        }
    }

    @Test
    void qsortChecksArguments() {
        final Comparator<MemorySegment> compar = (a, b) -> 0;
        try (var arena = Arena.ofConfined()) {
            final var base = arena.allocate(8L);
            assertThrows(IllegalArgumentException.class, () -> Stdlib.qsort(base, 3L, 4L, compar)); // 12 > 8
            assertThrows(IllegalArgumentException.class, () -> Stdlib.qsort(base, -1L, 4L, compar));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.qsort(base, Long.MAX_VALUE, 2L, compar));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.qsort(MemorySegment.NULL, 0L, 4L, compar));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.qsort(base, 2L, 4L, MemorySegment.NULL));
            assertThrows(NullPointerException.class,
                         () -> Stdlib.qsort(base, 2L, 4L, (Comparator<MemorySegment>) null));
        }
    }
}
