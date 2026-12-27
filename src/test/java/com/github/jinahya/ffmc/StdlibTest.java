package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stdlib.macro._M_EXIT_FAILURE;
import com.github.jinahya.ffmc.stdlib.macro._M_EXIT_SUCCESS;
import com.github.jinahya.ffmc.stdlib.macro._M_MB_CUR_MAX;
import com.github.jinahya.ffmc.stdlib.macro._M_RAND_MAX;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Comparator;
import java.util.function.Function;
import com.github.jinahya.ffmc.stdlib.type._T_div_t;
import com.github.jinahya.ffmc.stdlib.type._T_ldiv_t;
import com.github.jinahya.ffmc.stdlib.type._T_lldiv_t;
import com.github.jinahya.ffmc.stdlib.macro._M_MB_LEN_MAX;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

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
            final var path = Stdlib.getenv(arena.allocateFrom("PATH"));
            assertNotEquals(MemorySegment.NULL, path);
            assertEquals(System.getenv("PATH"), path.getString(0L));
            assertEquals(MemorySegment.NULL, Stdlib.getenv(arena.allocateFrom("FFMC_SURELY_NOT_SET")));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.getenv(arena.allocateFrom("PATH").asSlice(0L, 4L))); // unterminated
        }
    }

    @Test
    void getenvString() throws Throwable {
        assertEquals(System.getenv("PATH"), Stdlib.getenv("PATH"));
        assertNull(Stdlib.getenv("FFMC_SURELY_NOT_SET"));
        assertThrows(NullPointerException.class, () -> Stdlib.getenv((String) null));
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

    // -----------------------------------------------------------------------------------------------------------------

    private static final int ERANGE = 34; // on glibc, musl, and macOS

    private static final VarHandle ERRNO = Linker.Option.captureStateLayout().varHandle(
            MemoryLayout.PathElement.groupElement("errno"));

    private static int errno(final MemorySegment state) {
        return (int) ERRNO.get(state, 0L);
    }

    /**
     * A harmless C function {@code void (*)(void)}, to register with {@code atexit} and {@code at_quick_exit}.
     */
    private static MemorySegment tzset() {
        return Handles.find("tzset").orElseThrow();
    }

    // --------------------------------------------------------------------------------------------------------- Macro

    @Test
    void macros() throws Throwable {
        assertEquals(0, _M_EXIT_SUCCESS.VALUE);
        assertEquals(1, _M_EXIT_FAILURE.VALUE);
        assertEquals(Integer.MAX_VALUE, _M_RAND_MAX.value());
        final long mbCurMax = _M_MB_CUR_MAX.value();
        assertTrue(mbCurMax >= 1L && mbCurMax <= _M_MB_LEN_MAX.value(), "MB_CUR_MAX: " + mbCurMax);
    }

    // ---------------------------------------------------------------------------------------- atof, atoi, atol, atoll

    @Test
    void ato() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(1.5d, Stdlib.atof(arena.allocateFrom(" 1.5xyz")));
            assertEquals(0.0d, Stdlib.atof(arena.allocateFrom("xyz")));
            assertEquals(-42, Stdlib.atoi(arena.allocateFrom(" -42abc")));
            assertEquals(0, Stdlib.atoi(arena.allocateFrom("abc")));
            assertEquals(1234567L, Stdlib.atol(arena.allocateFrom("1234567")));
            assertEquals(Long.MAX_VALUE, Stdlib.atoll(arena.allocateFrom("9223372036854775807")));
            assertEquals(12, Stdlib.atoi(arena.allocateFrom("12")));
            assertEquals(12.0d, Stdlib.atof(arena.allocateFrom("12")));
            assertEquals(12L, Stdlib.atol(arena.allocateFrom("12")));
            assertEquals(12L, Stdlib.atoll(arena.allocateFrom("12")));
            final var unterminated = arena.allocateFrom("12").asSlice(0L, 2L);
            assertThrows(IllegalArgumentException.class, () -> Stdlib.atof(unterminated));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.atoi(unterminated));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.atol(unterminated));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.atoll(MemorySegment.NULL));
        }
    }

    // ------------------------------------------------------------------------------------------- strfromd, strfromf

    @Test
    void strfromdWrites() throws Throwable {
        assumeTrue(Handles.available("strfromd"));
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(16L);
            assertEquals(5, Stdlib.strfromd(s, s.byteSize(), arena.allocateFrom("%.3f"), 3.14159d));
            assertEquals("3.142", s.getString(0L));
            assertEquals(5, Stdlib.strfromd(MemorySegment.NULL, 0L, arena.allocateFrom("%.3f"), 3.14159d)); // count only
            assertEquals(5, Stdlib.strfromd(s, 3L, arena.allocateFrom("%.3f"), 3.14159d)); // truncated
            assertEquals("3.", s.getString(0L));
        }
    }

    @Test
    void strfromfWrites() throws Throwable {
        assumeTrue(Handles.available("strfromf"));
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(16L);
            assertEquals(3, Stdlib.strfromf(s, s.byteSize(), arena.allocateFrom("%g"), 0.5f));
            assertEquals("0.5", s.getString(0L));
            assertEquals(3, Stdlib.strfromf(s, s.byteSize(), arena.allocateFrom("%G"), 0.5f));
        }
    }

    @Test
    void strfromChecksArguments() {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(8L);
            for (final var format : new String[]{"%d", "%.*f", "%5f", "%lf", "x%f", "%f%f", "", "%"}) {
                assertThrows(IllegalArgumentException.class, () -> Stdlib.strfromd(s, 8L, arena.allocateFrom(format), 1.0d),
                             format);
                assertThrows(IllegalArgumentException.class, () -> Stdlib.strfromf(s, 8L, arena.allocateFrom(format), 1.0f),
                             format);
            }
            assertThrows(IllegalArgumentException.class, () -> Stdlib.strfromd(s, 9L, arena.allocateFrom("%f"), 1.0d));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strfromd(MemorySegment.NULL, 1L, arena.allocateFrom("%f"), 1.0d));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.strfromd(s, -1L, arena.allocateFrom("%f"), 1.0d));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strfromd(s, 8L, arena.allocateFrom("%f").asSlice(0L, 2L), 1.0d));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strfromf(s, 8L, arena.allocateFrom("%n"), 1.0f));
        }
    }

    // ----------------------------------------------------------------------------------------------- strtod, strtof

    @Test
    void strtodConverts() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var nptr = arena.allocateFrom(" 1.5e3xyz");
            final var endptr = arena.allocate(ValueLayout.ADDRESS);
            assertEquals(1500.0d, Stdlib.strtod(nptr, endptr));
            assertEquals(6L, endptr.get(ValueLayout.ADDRESS, 0L).address() - nptr.address()); // "xyz" remains
            assertEquals(0x1.8p1d, Stdlib.strtod(arena.allocateFrom("0x1.8p1"), MemorySegment.NULL));
            assertEquals(Double.NEGATIVE_INFINITY, Stdlib.strtod(arena.allocateFrom("-inf"), MemorySegment.NULL));
            assertTrue(Double.isNaN(Stdlib.strtod(arena.allocateFrom("nan"), MemorySegment.NULL)));
            assertEquals(0.25f, Stdlib.strtof(arena.allocateFrom("0.25"), MemorySegment.NULL));
        }
    }

    @Test
    void strtodCapturesErrnoOnOverflow() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            assertEquals(Double.POSITIVE_INFINITY,
                         Stdlib.strtod(arena.allocateFrom("1e999"), MemorySegment.NULL, state));
            assertEquals(ERANGE, errno(state));
            assertEquals(Float.NEGATIVE_INFINITY,
                         Stdlib.strtof(arena.allocateFrom("-1e99"), MemorySegment.NULL, state));
            assertEquals(ERANGE, errno(state));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtod(arena.allocateFrom("1"), MemorySegment.NULL, arena.allocate(1L)));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtof(arena.allocateFrom("1"), MemorySegment.NULL, MemorySegment.NULL));
        }
    }

    @Test
    void strtodChecksArguments() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class, () -> Stdlib.strtod(MemorySegment.NULL, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtof(arena.allocateFrom("1").asSlice(0L, 1L), MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtod(arena.allocateFrom("1"), arena.allocate(1L)));
        }
    }

    // ------------------------------------------------------------------------------------- strtol, strtoul, strtoull

    @Test
    void strtolConverts() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            assertEquals(-255L, Stdlib.strtol(arena.allocateFrom("-ff"), MemorySegment.NULL, 16));
            assertEquals(5L, Stdlib.strtol(arena.allocateFrom("101"), MemorySegment.NULL, 2));
            final long longMax = Handles.C_LONG.byteSize() == Long.BYTES ? Long.MAX_VALUE : Integer.MAX_VALUE;
            assertEquals(longMax, Stdlib.strtol(arena.allocateFrom("99999999999999999999"), MemorySegment.NULL, 10,
                                                state));
            assertEquals(ERANGE, errno(state));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtol(MemorySegment.NULL, MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtol(arena.allocateFrom("1"), arena.allocate(1L), 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtol(arena.allocateFrom("1"), MemorySegment.NULL, 10, arena.allocate(1L)));
        }
    }

    @Test
    void strtoulConverts() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            final long ulongMax = Handles.C_LONG.byteSize() == Long.BYTES ? -1L : 0xFFFFFFFFL;
            assertEquals(255L, Stdlib.strtoul(arena.allocateFrom("ff"), MemorySegment.NULL, 16));
            assertEquals(ulongMax, Stdlib.strtoul(arena.allocateFrom("-1"), MemorySegment.NULL, 10)); // negated
            assertEquals(ulongMax, Stdlib.strtoul(arena.allocateFrom("99999999999999999999"), MemorySegment.NULL, 10,
                                                  state));
            assertEquals(ERANGE, errno(state));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoul(MemorySegment.NULL, MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoul(arena.allocateFrom("1"), MemorySegment.NULL, 10, MemorySegment.NULL));
        }
    }

    @Test
    void strtoullConverts() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            final var endptr = arena.allocate(ValueLayout.ADDRESS);
            final var nptr = arena.allocateFrom("18446744073709551615 ");
            assertEquals(-1L, Stdlib.strtoull(nptr, endptr, 10)); // ULLONG_MAX
            assertEquals("18446744073709551615".length(),
                         endptr.get(ValueLayout.ADDRESS, 0L).address() - nptr.address());
            assertEquals("9223372036854775808", Long.toUnsignedString(
                    Stdlib.strtoull(arena.allocateFrom("9223372036854775808"), MemorySegment.NULL, 10)));
            assertEquals(-1L, Stdlib.strtoull(arena.allocateFrom("18446744073709551616"), MemorySegment.NULL, 10,
                                              state));
            assertEquals(ERANGE, errno(state));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoull(arena.allocateFrom("1").asSlice(0L, 1L), MemorySegment.NULL, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.strtoull(arena.allocateFrom("1"), MemorySegment.NULL, 10, arena.allocate(1L)));
        }
    }

    // ------------------------------------------------------------------------------------------------- aligned_alloc

    @Test
    void mallocFunction() throws Throwable {
        final var segment = Stdlib.malloc(8L, p -> {
            assertEquals(8L, p.byteSize());
            p.set(ValueLayout.JAVA_LONG, 0L, 42L);
            assertEquals(42L, p.get(ValueLayout.JAVA_LONG, 0L));
            return p;
        });
        assertFalse(segment.scope().isAlive()); // freed
        assertThrows(IllegalStateException.class, () -> Stdlib.malloc(8L, p -> {
            throw new IllegalStateException("thrown"); // freed as well
        }));
        assertThrows(NullPointerException.class, () -> Stdlib.malloc(8L, (Function<MemorySegment, Object>) null));
    }

    @Test
    void callocFunction() throws Throwable {
        final var segment = Stdlib.calloc(4L, 2L, p -> {
            assertEquals(8L, p.byteSize());
            assertArrayEquals(new byte[8], p.toArray(ValueLayout.JAVA_BYTE)); // zeroed
            return p;
        });
        assertFalse(segment.scope().isAlive());
        assertEquals(MemorySegment.NULL, Stdlib.calloc(Long.MAX_VALUE, 2L, p -> p)); // overflows; NULL
    }

    @Test
    void reallocFunction() throws Throwable {
        final var ptr = Stdlib.malloc(4L);
        ptr.reinterpret(4L).set(ValueLayout.JAVA_INT, 0L, 7);
        final var segment = Stdlib.realloc(ptr, 8L, p -> {
            assertEquals(8L, p.byteSize());
            assertEquals(7, p.get(ValueLayout.JAVA_INT, 0L)); // contents kept
            return p;
        });
        assertFalse(segment.scope().isAlive()); // freed; ptr consumed
    }

    @Test
    void aligned_allocAligns() throws Throwable {
        final var ptr = Stdlib.aligned_alloc(64L, 128L);
        assertNotEquals(MemorySegment.NULL, ptr);
        try {
            assertEquals(0L, ptr.address() % 64L);
        } finally {
            Stdlib.free(ptr);
        }
        // not a valid alignment; NULL, since C23; older glibc (e.g. 2.34) allocates anyway, 2.41 does not
        final var invalid = Stdlib.aligned_alloc(3L, 8L);
        if (!invalid.equals(MemorySegment.NULL)) {
            Stdlib.free(invalid);
            assertTrue(com.github.jinahya.ffmc.internal.Libc.glibcOlderThan(2, 41), "non-NULL: " + invalid);
        }
        final var segment = Stdlib.aligned_alloc(4096L, 4096L, p -> {
            assertEquals(4096L, p.byteSize());
            assertEquals(0L, p.address() % 4096L);
            p.fill((byte) 1);
            return p;
        });
        assertFalse(segment.scope().isAlive()); // freed
    }

    @Test
    void aligned_allocChecksArguments() {
        assertThrows(IllegalArgumentException.class, () -> Stdlib.aligned_alloc(-1L, 8L));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.aligned_alloc(8L, -1L));
        assertThrows(NullPointerException.class,
                     () -> Stdlib.aligned_alloc(8L, 8L, (Function<MemorySegment, Object>) null));
    }

    // -------------------------------------------------------------------- free_sized, free_aligned_sized, memalignment

    @Test
    void free_sized() throws Throwable {
        assumeTrue(Handles.available("free_sized"));
        Stdlib.free_sized(Stdlib.malloc(24L), 24L);
        Stdlib.free_sized(MemorySegment.NULL, 0L);
    }

    @Test
    void free_aligned_sized() throws Throwable {
        assumeTrue(Handles.available("free_aligned_sized"));
        Stdlib.free_aligned_sized(Stdlib.aligned_alloc(64L, 128L), 64L, 128L);
        Stdlib.free_aligned_sized(MemorySegment.NULL, 64L, 0L);
    }

    @Test
    void freeSizedChecksArguments() {
        assertThrows(IllegalArgumentException.class, () -> Stdlib.free_sized(MemorySegment.NULL, -1L));
        assertThrows(NullPointerException.class, () -> Stdlib.free_sized(null, 0L));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.free_aligned_sized(MemorySegment.NULL, -1L, 0L));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.free_aligned_sized(MemorySegment.NULL, 8L, -1L));
    }

    @Test
    void memalignment() throws Throwable {
        assumeTrue(Handles.available("memalignment"));
        assertEquals(0L, Stdlib.memalignment(MemorySegment.NULL));
        assertEquals(64L, Stdlib.memalignment(MemorySegment.ofAddress(64L * 3L)));
        final long address = Stdlib.aligned_alloc(256L, 256L, MemorySegment::address);
        assertTrue(Stdlib.memalignment(MemorySegment.ofAddress(address)) >= 256L); // only the address is inspected
    }

    // ---------------------------------------------------------------------------------------- atexit, at_quick_exit

    @Test
    void atexitRegistersCFunction() throws Throwable {
        assumeTrue(Handles.available("atexit")); // not exported by glibc
        assertEquals(0, Stdlib.atexit(tzset())); // harmless at the end of the process
    }

    @Test
    void atexitChecksArguments() {
        // never register a Runnable here: the upcall would crash the JVM when it exits
        assertThrows(IllegalArgumentException.class, () -> Stdlib.atexit(MemorySegment.NULL));
        assertThrows(NullPointerException.class, () -> Stdlib.atexit((Runnable) null));
        assertThrows(NullPointerException.class, () -> Stdlib.atexit((MemorySegment) null));
        if (!Handles.available("atexit")) { // e.g. glibc; nothing is registered
            assertThrows(UnsatisfiedLinkError.class, () -> Stdlib.atexit(() -> {
            }));
        }
    }

    @Test
    void at_quick_exitRegisters() throws Throwable {
        assumeTrue(Handles.available("at_quick_exit")); // not exported by glibc
        assertEquals(0, Stdlib.at_quick_exit(tzset()));
        // safe, as nothing here calls quick_exit
        assertEquals(0, Stdlib.at_quick_exit(() -> {
            throw new IllegalStateException("never called");
        }));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.at_quick_exit(MemorySegment.NULL));
        assertThrows(NullPointerException.class, () -> Stdlib.at_quick_exit((Runnable) null));
    }

    @Test
    void terminationFunctionsAreBound() {
        // never called; that would end the test JVM
        for (final var name : new String[]{"abort", "exit", "_Exit", "quick_exit"}) {
            assertTrue(Handles.available(name), name);
        }
    }

    // -------------------------------------------------------------------------------------------------------- system

    @Test
    void system() throws Throwable {
        assertNotEquals(0, Stdlib.system(MemorySegment.NULL)); // a command processor is available
        try (var arena = Arena.ofConfined()) {
            assertEquals(0, Stdlib.system(arena, "true"));
            assertEquals(3 << 8, Stdlib.system(arena.allocateFrom("exit 3"))); // a wait status, on POSIX
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.system(arena.allocateFrom("true").asSlice(0L, 4L)));
            assertThrows(NullPointerException.class, () -> Stdlib.system(arena, null));
        }
    }

    // ------------------------------------------------------------------------------------------------------- bsearch

    private static final Comparator<MemorySegment> INT_COMPARATOR =
            Comparator.comparingInt(e -> e.get(ValueLayout.JAVA_INT, 0L));

    @Test
    void bsearchFindsWithJavaComparator() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var base = arena.allocateFrom(ValueLayout.JAVA_INT, 1, 3, 5, 7, 9);
            final var key = arena.allocateFrom(ValueLayout.JAVA_INT, 7);
            final var found = Stdlib.bsearch(key, base, 5L, Integer.BYTES, (k, e) -> {
                assertEquals(key, k); // the key itself, of its size
                assertEquals(Integer.BYTES, e.byteSize());
                return INT_COMPARATOR.compare(k, e);
            });
            assertEquals(3L, (found.address() - base.address()) / Integer.BYTES);
            assertEquals(MemorySegment.NULL,
                         Stdlib.bsearch(arena.allocateFrom(ValueLayout.JAVA_INT, 4), base, 5L, Integer.BYTES,
                                        INT_COMPARATOR));
            assertEquals(MemorySegment.NULL, Stdlib.bsearch(key, base, 0L, Integer.BYTES, INT_COMPARATOR));
        }
    }

    private static int compareInts(final MemorySegment a, final MemorySegment b) {
        return Integer.compare(a.get(ValueLayout.JAVA_INT, 0L), b.get(ValueLayout.JAVA_INT, 0L));
    }

    @Test
    void bsearchFindsWithCFunction() throws Throwable {
        final var element = ValueLayout.ADDRESS.withTargetLayout(ValueLayout.JAVA_INT);
        try (var arena = Arena.ofConfined()) {
            final var compar = Linker.nativeLinker().upcallStub(
                    MethodHandles.lookup().findStatic(
                            StdlibTest.class, "compareInts",
                            MethodType.methodType(int.class, MemorySegment.class, MemorySegment.class)),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, element, element),
                    arena
            );
            final var base = arena.allocateFrom(ValueLayout.JAVA_INT, 2, 4, 6);
            final var found = Stdlib.bsearch(arena.allocateFrom(ValueLayout.JAVA_INT, 2), base, 3L, Integer.BYTES,
                                             compar);
            assertEquals(base.address(), found.address());
        }
    }

    @Test
    void bsearchRethrowsComparatorFailure() {
        try (var arena = Arena.ofConfined()) {
            final var base = arena.allocateFrom(ValueLayout.JAVA_INT, 1, 2, 3);
            final var failure = new IllegalStateException("boom");
            final var thrown = assertThrows(
                    IllegalStateException.class,
                    () -> Stdlib.bsearch(arena.allocateFrom(ValueLayout.JAVA_INT, 2), base, 3L, Integer.BYTES,
                                         (k, e) -> {
                                             throw failure;
                                         }));
            assertSame(failure, thrown);
        }
    }

    @Test
    void bsearchChecksArguments() {
        try (var arena = Arena.ofConfined()) {
            final var base = arena.allocate(8L);
            final var key = arena.allocate(4L);
            assertThrows(IllegalArgumentException.class, () -> Stdlib.bsearch(key, base, 3L, 4L, INT_COMPARATOR));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.bsearch(MemorySegment.NULL, base, 2L, 4L, INT_COMPARATOR));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.bsearch(key, MemorySegment.NULL, 0L, 4L, INT_COMPARATOR));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.bsearch(key, base, -1L, 4L, INT_COMPARATOR));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.bsearch(key, base, 2L, 4L, MemorySegment.NULL));
            assertThrows(NullPointerException.class,
                         () -> Stdlib.bsearch(key, base, 2L, 4L, (Comparator<MemorySegment>) null));
        }
    }

    // ----------------------------------------------------------------------------------------- labs, llabs, div, ...

    @Test
    void labs() throws Throwable {
        assertEquals(42L, Stdlib.labs(-42L));
        assertEquals(Long.MAX_VALUE, Stdlib.llabs(-Long.MAX_VALUE));
        assertEquals(0L, Stdlib.llabs(0L));
    }

    @Test
    void div() throws Throwable {
        assertEquals(new _T_div_t(3, 1), Stdlib.div(7, 2));
        assertEquals(new _T_div_t(-3, -1), Stdlib.div(-7, 2)); // truncated toward zero
        assertEquals(new _T_ldiv_t(-3L, 1L), Stdlib.ldiv(7L, -2L));
        assertEquals(new _T_lldiv_t(Long.MAX_VALUE / 10L, 7L), Stdlib.lldiv(Long.MAX_VALUE, 10L));
        assertEquals(new _T_lldiv_t(Long.MIN_VALUE, 0L), Stdlib.lldiv(Long.MIN_VALUE, 1L));
    }

    @Test
    void divChecksArguments() {
        assertThrows(IllegalArgumentException.class, () -> Stdlib.div(1, 0));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.div(Integer.MIN_VALUE, -1));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.ldiv(1L, 0L));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.lldiv(1L, 0L));
        assertThrows(IllegalArgumentException.class, () -> Stdlib.lldiv(Long.MIN_VALUE, -1L));
    }

    @Test
    void divLayouts() {
        assertEquals(8L, _T_div_t.LAYOUT.byteSize());
        assertEquals(0L, _T_div_t.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("quot")));
        assertEquals(2L * Handles.C_LONG.byteSize(), _T_ldiv_t.LAYOUT.byteSize());
        assertEquals(16L, _T_lldiv_t.LAYOUT.byteSize());
        assertEquals(8L, _T_lldiv_t.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("rem")));
    }

    // ------------------------------------------------------------------------------------ mblen, mbtowc, wctomb, ...

    @Test
    void mblen() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(1, Stdlib.mblen(arena.allocateFrom("a"), 1L));
            assertEquals(0, Stdlib.mblen(arena.allocateFrom(""), 4L));
            assertEquals(1, Stdlib.mblen(arena.allocateFrom("ab").asSlice(0L, 1L), 1L)); // n bytes, no terminator
            assertEquals(0, Stdlib.mblen(MemorySegment.NULL, 0L)); // no state-dependent encodings
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.mblen(arena.allocateFrom("ab").asSlice(0L, 2L), 4L));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.mblen(arena.allocateFrom("a"), -1L));
        }
    }

    @Test
    void mbtowc() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var pwc = arena.allocate(Handles.WCHAR_T);
            assertEquals(1, Stdlib.mbtowc(pwc, arena.allocateFrom("A"), 4L));
            assertEquals('A', pwc.get(ValueLayout.JAVA_INT, 0L));
            assertEquals(0, Stdlib.mbtowc(pwc, arena.allocateFrom(""), 4L));
            assertEquals(1, Stdlib.mbtowc(MemorySegment.NULL, arena.allocateFrom("A"), 1L));
            assertEquals(0, Stdlib.mbtowc(MemorySegment.NULL, MemorySegment.NULL, 0L));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.mbtowc(arena.allocate(1L), arena.allocateFrom("A"), 1L));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.mbtowc(pwc, arena.allocateFrom("AB").asSlice(0L, 2L), 4L));
        }
    }

    @Test
    void wctomb() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(_M_MB_LEN_MAX.value());
            assertEquals(1, Stdlib.wctomb(s, 'A'));
            assertEquals('A', s.get(ValueLayout.JAVA_BYTE, 0L));
            assertEquals(0, Stdlib.wctomb(MemorySegment.NULL, 0));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.wctomb(arena.allocate(1L), 'A'));
        }
    }

    @Test
    void multibyteInUtf8() throws Throwable {
        assumeTrue(_M_MB_CUR_MAX.value() > 1L, "not a multibyte locale");
        try (var arena = Arena.ofConfined()) {
            final var e = arena.allocateFrom("é"); // 2 bytes in UTF-8
            assertEquals(2, Stdlib.mblen(e, 4L));
            final var pwc = arena.allocate(Handles.WCHAR_T);
            assertEquals(2, Stdlib.mbtowc(pwc, e, 4L));
            assertEquals(0xE9, pwc.get(ValueLayout.JAVA_INT, 0L));
            final var s = arena.allocate(_M_MB_LEN_MAX.value());
            assertEquals(3, Stdlib.wctomb(s, 0x20AC)); // the euro sign
        }
    }

    @Test
    void mbstowcs() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var pwcs = arena.allocate(Handles.WCHAR_T, 4L);
            assertEquals(3L, Stdlib.mbstowcs(pwcs, arena.allocateFrom("abc"), 4L));
            assertArrayEquals(new int[]{'a', 'b', 'c', 0}, pwcs.toArray(ValueLayout.JAVA_INT));
            assertEquals(3L, Stdlib.mbstowcs(MemorySegment.NULL, arena.allocateFrom("abc"), 0L)); // count only; POSIX
            assertEquals(2L, Stdlib.mbstowcs(pwcs, arena.allocateFrom("abc"), 2L)); // not terminated
            assertThrows(IllegalArgumentException.class, () -> Stdlib.mbstowcs(pwcs, arena.allocateFrom("abc"), 5L));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.mbstowcs(pwcs, arena.allocateFrom("abc"), -1L));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.mbstowcs(pwcs, arena.allocateFrom("abc").asSlice(0L, 3L), 4L));
        }
    }

    @Test
    void wcstombs() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var pwcs = arena.allocate(Handles.WCHAR_T, 4L);
            for (int i = 0; i < 3; i++) {
                pwcs.setAtIndex(ValueLayout.JAVA_INT, i, 'x' + i);
            }
            final var s = arena.allocate(8L);
            assertEquals(3L, Stdlib.wcstombs(s, pwcs, s.byteSize()));
            assertEquals("xyz", s.getString(0L));
            assertEquals(3L, Stdlib.wcstombs(MemorySegment.NULL, pwcs, 0L)); // count only; POSIX
            assertThrows(IllegalArgumentException.class, () -> Stdlib.wcstombs(s, pwcs, 9L));
            assertThrows(IllegalArgumentException.class,
                         () -> Stdlib.wcstombs(s, pwcs.asSlice(0L, 3L * Handles.WCHAR_T.byteSize()), 8L));
            assertThrows(IllegalArgumentException.class, () -> Stdlib.wcstombs(s, MemorySegment.NULL, 8L));
        }
    }

    // ------------------------------------------------------------------------------------------------- Java forms

    @Test
    void atoString() throws Throwable {
        assertEquals(1.5d, Stdlib.atof(" 1.5xyz"));
        assertEquals(-42, Stdlib.atoi(" -42abc"));
        assertEquals(1234567L, Stdlib.atol("1234567"));
        assertEquals(Long.MAX_VALUE, Stdlib.atoll("9223372036854775807"));
        try (var arena = Arena.ofConfined()) {
            assertEquals(0.0d, Stdlib.atof(arena, "xyz"));
            assertEquals(0, Stdlib.atoi(arena, "abc"));
            assertEquals(12L, Stdlib.atol(arena, "12"));
            assertEquals(12L, Stdlib.atoll(arena, "12"));
            assertThrows(NullPointerException.class, () -> Stdlib.atoi(arena, null));
        }
        assertThrows(NullPointerException.class, () -> Stdlib.atof((String) null));
    }

    @Test
    void strtoIntegersString() throws Throwable {
        assertEquals(255L, Stdlib.strtoll("ff", 16));
        assertEquals(-12L, Stdlib.strtol("  -12", 10));
        assertEquals(-1L, Stdlib.strtoull("-1", 10)); // ULLONG_MAX
        assertEquals(0x1fL, Stdlib.strtoul("0x1f", 0));
        try (var arena = Arena.ofConfined()) {
            assertEquals(12L, Stdlib.strtoll(arena, "12abc", 10));
            assertEquals(7L, Stdlib.strtol(arena, "7", 10));
            assertEquals(8L, Stdlib.strtoul(arena, "10", 8));
            assertEquals(0L, Stdlib.strtoull(arena, "xyz", 10));
            assertThrows(NullPointerException.class, () -> Stdlib.strtol(null, "1", 10));
        }
        assertThrows(NullPointerException.class, () -> Stdlib.strtoll(null, 10));
    }

    @Test
    void strtoFloatingString() throws Throwable {
        assertEquals(1.5d, Stdlib.strtod("1.5xyz"));
        assertEquals(0.25f, Stdlib.strtof("0.25"));
        try (var arena = Arena.ofConfined()) {
            assertEquals(Double.POSITIVE_INFINITY, Stdlib.strtod(arena, "inf"));
            assertEquals(0.0f, Stdlib.strtof(arena, "xyz"));
        }
        assertThrows(NullPointerException.class, () -> Stdlib.strtod((String) null));
    }

    @Test
    void strfromdString() throws Throwable {
        assumeTrue(Handles.available("strfromd"));
        assertEquals("3.142", Stdlib.strfromd("%.3f", 3.14159d));
        try (var arena = Arena.ofConfined()) {
            assertEquals("0.1", Stdlib.strfromd(arena, "%g", 0.1d));
        }
        assertThrows(NullPointerException.class, () -> Stdlib.strfromd(null, 1.0d));
    }

    @Test
    void strfromfString() throws Throwable {
        assumeTrue(Handles.available("strfromf"));
        assertEquals("0.5", Stdlib.strfromf("%g", 0.5f));
        try (var arena = Arena.ofConfined()) {
            assertEquals("0X1P+0", Stdlib.strfromf(arena, "%A", 1.0f));
        }
    }

    @Test
    void systemString() throws Throwable {
        assertEquals(0, Stdlib.system("true"));
        assertEquals(3 << 8, Stdlib.system("exit 3")); // a wait status, on POSIX
        assertThrows(NullPointerException.class, () -> Stdlib.system((String) null));
    }

    @Test
    void mblenString() throws Throwable {
        assertEquals(1, Stdlib.mblen("a", 1L));
        assertEquals(0, Stdlib.mblen("", 4L));
        try (var arena = Arena.ofConfined()) {
            assertEquals(1, Stdlib.mblen(arena, "ab", 4L));
        }
    }

    @Test
    void wctombString() throws Throwable {
        assertEquals("A", Stdlib.wctomb('A'));
        assertEquals("", Stdlib.wctomb(0));
        try (var arena = Arena.ofConfined()) {
            assertEquals("z", Stdlib.wctomb(arena, 'z'));
        }
    }

    @Test
    void mbstowcsString() throws Throwable {
        assertEquals("abc", Stdlib.mbstowcs("abc"));
        assertEquals("", Stdlib.mbstowcs(""));
        try (var arena = Arena.ofConfined()) {
            assertEquals("xyz", Stdlib.mbstowcs(arena, "xyz"));
        }
        assertThrows(NullPointerException.class, () -> Stdlib.mbstowcs((String) null));
    }

    @Test
    void wcstombsString() throws Throwable {
        assertEquals("xyz", Stdlib.wcstombs("xyz"));
        assertEquals("", Stdlib.wcstombs(""));
        try (var arena = Arena.ofConfined()) {
            assertEquals("abc", Stdlib.wcstombs(arena, "abc"));
        }
        assertThrows(NullPointerException.class, () -> Stdlib.wcstombs((String) null));
    }

    @Test
    void multibyteStringsInUtf8() throws Throwable {
        assumeTrue(_M_MB_CUR_MAX.value() > 1L, "not a multibyte locale");
        assertEquals(2, Stdlib.mblen("\u00e9", 4L));
        assertEquals("\u20ac", Stdlib.wctomb(0x20AC));
        assertEquals("\u00e9t\u00e9", Stdlib.mbstowcs("\u00e9t\u00e9"));
        assertEquals("\u00e9t\u00e9", Stdlib.wcstombs("\u00e9t\u00e9"));
    }
}
