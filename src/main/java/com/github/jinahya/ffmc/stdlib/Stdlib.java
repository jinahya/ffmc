package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stddef.Stddef;
import com.github.jinahya.ffmc.stdlib.function._F__Exit;
import com.github.jinahya.ffmc.stdlib.function._F_abort;
import com.github.jinahya.ffmc.stdlib.function._F_abs;
import com.github.jinahya.ffmc.stdlib.function._F_aligned_alloc;
import com.github.jinahya.ffmc.stdlib.function._F_at_quick_exit;
import com.github.jinahya.ffmc.stdlib.function._F_atexit;
import com.github.jinahya.ffmc.stdlib.function._F_atof;
import com.github.jinahya.ffmc.stdlib.function._F_atoi;
import com.github.jinahya.ffmc.stdlib.function._F_atol;
import com.github.jinahya.ffmc.stdlib.function._F_atoll;
import com.github.jinahya.ffmc.stdlib.function._F_bsearch;
import com.github.jinahya.ffmc.stdlib.function._F_calloc;
import com.github.jinahya.ffmc.stdlib.function._F_div;
import com.github.jinahya.ffmc.stdlib.function._F_exit;
import com.github.jinahya.ffmc.stdlib.function._F_free;
import com.github.jinahya.ffmc.stdlib.function._F_free_aligned_sized;
import com.github.jinahya.ffmc.stdlib.function._F_free_sized;
import com.github.jinahya.ffmc.stdlib.function._F_getenv;
import com.github.jinahya.ffmc.stdlib.function._F_labs;
import com.github.jinahya.ffmc.stdlib.function._F_ldiv;
import com.github.jinahya.ffmc.stdlib.function._F_llabs;
import com.github.jinahya.ffmc.stdlib.function._F_lldiv;
import com.github.jinahya.ffmc.stdlib.function._F_malloc;
import com.github.jinahya.ffmc.stdlib.function._F_mblen;
import com.github.jinahya.ffmc.stdlib.function._F_mbstowcs;
import com.github.jinahya.ffmc.stdlib.function._F_mbtowc;
import com.github.jinahya.ffmc.stdlib.function._F_memalignment;
import com.github.jinahya.ffmc.stdlib.function._F_qsort;
import com.github.jinahya.ffmc.stdlib.function._F_quick_exit;
import com.github.jinahya.ffmc.stdlib.function._F_rand;
import com.github.jinahya.ffmc.stdlib.function._F_realloc;
import com.github.jinahya.ffmc.stdlib.function._F_srand;
import com.github.jinahya.ffmc.stdlib.function._F_strfromd;
import com.github.jinahya.ffmc.stdlib.function._F_strfromf;
import com.github.jinahya.ffmc.stdlib.function._F_strtod;
import com.github.jinahya.ffmc.stdlib.function._F_strtof;
import com.github.jinahya.ffmc.stdlib.function._F_strtol;
import com.github.jinahya.ffmc.stdlib.function._F_strtoll;
import com.github.jinahya.ffmc.stdlib.function._F_strtoul;
import com.github.jinahya.ffmc.stdlib.function._F_strtoull;
import com.github.jinahya.ffmc.stdlib.function._F_system;
import com.github.jinahya.ffmc.stdlib.function._F_wcstombs;
import com.github.jinahya.ffmc.stdlib.function._F_wctomb;
import com.github.jinahya.ffmc.stdlib.macro._M_MB_CUR_MAX;
import com.github.jinahya.ffmc.stdlib.macro._Values;
import com.github.jinahya.ffmc.wchar.Wchar;
import org.jspecify.annotations.Nullable;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireNonNULL;
import static com.github.jinahya.ffmc.internal.Segments.requireString;
import static com.github.jinahya.ffmc.internal.Segments.requireWritableBytes;
import static com.github.jinahya.ffmc.internal.Segments.terminated;

/**
 * Functions from {@code <stdlib.h>}.
 * <p>
 * Not bound: the functions of {@code long double} ({@code strfroml}, {@code strtold}) and of the decimal floating types
 * ({@code strfromd32}, {@code strfromd64}, {@code strfromd128}, {@code strtod32}, {@code strtod64}, {@code strtod128}),
 * which have no layout in the FFM API; and {@code call_once}, declared here but described with {@code <threads.h>}.
 *
 * @see Macro
 */
public final class Stdlib {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <stdlib.h>}.
     * <p>
     * Not included are {@code NULL} ({@link MemorySegment#NULL}), and {@code ONCE_FLAG_INIT} (of {@code <threads.h>}).
     */
    public static final class Macro {

        /**
         * Returns the value of {@code EXIT_SUCCESS}; an argument for {@link Stdlib#exit(int) exit} to return successful
         * termination status.
         *
         * @return the value of {@code EXIT_SUCCESS}; {@code 0} on glibc, musl, and macOS.
         */
        public static int EXIT_SUCCESS() {
            return 0;
        }

        /**
         * Returns the value of {@code EXIT_FAILURE}; an argument for {@link Stdlib#exit(int) exit} to return
         * unsuccessful termination status.
         *
         * @return the value of {@code EXIT_FAILURE}; {@code 1} on glibc, musl, and macOS.
         */
        public static int EXIT_FAILURE() {
            return 1;
        }

        /**
         * Returns the value of {@code RAND_MAX}; the maximum value returned by {@link Stdlib#rand() rand}.
         *
         * @return the value of {@code RAND_MAX}; {@code 2147483647} on glibc, musl, and macOS. The C standard requires
         *         at least {@code 32767}.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int RAND_MAX() {
            return _Values.require("RAND_MAX").randMax;
        }

        /**
         * Returns the value of {@code MB_CUR_MAX}; the maximum number of bytes in a multibyte character for the current
         * locale (category {@code LC_CTYPE}), which is never greater than {@code MB_LEN_MAX}.
         * <p>
         * Unlike the other macros, {@code MB_CUR_MAX} is not a constant: it expands to a call of a function of the C
         * library, {@code __ctype_get_mb_cur_max()} on glibc and musl, and {@code ___mb_cur_max()} on macOS, which is
         * called here. Its value is, e.g., {@code 1} in the {@code "C"} locale, and {@code 6} (glibc) or {@code 4}
         * (musl, macOS) in a UTF-8 locale; and may change when the locale is changed, e.g. by another thread.
         *
         * @return the value of {@code MB_CUR_MAX}.
         * @throws UnsupportedOperationException if the expansion is not known for the current platform.
         * @throws Throwable                     if the invocation fails.
         */
        public static long MB_CUR_MAX() throws Throwable {
            _Values.require("MB_CUR_MAX");
            return (long) _M_MB_CUR_MAX.HANDLE.invokeExact();
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Checks that the specified arena is alive.
     *
     * @param arena the arena to check.
     * @return the {@code arena}.
     * @throws NullPointerException  if {@code arena} is {@code null}.
     * @throws IllegalStateException if {@code arena} is already closed.
     */
    private static Arena requireAlive(final Arena arena) {
        Objects.requireNonNull(arena, "arena is null");
        if (!arena.scope().isAlive()) {
            throw new IllegalStateException("arena is already closed");
        }
        return arena;
    }

    /**
     * Returns a segment of the specified size, at the address of the specified pointer, which is freed, with C's
     * {@code free}, when the specified arena is closed. If associating with the arena fails, the memory is freed before
     * the failure is thrown.
     *
     * @param ptr      a zero-length segment returned by {@code malloc}, {@code calloc}, or {@code realloc}.
     * @param byteSize the size of the memory at {@code ptr}.
     * @param arena    the arena whose closing frees the memory.
     * @return a segment of {@code byteSize} bytes, associated with {@code arena}; or {@link MemorySegment#NULL} if
     *         {@code ptr} is {@code NULL}.
     * @throws IllegalStateException if {@code arena} is closed.
     * @throws WrongThreadException  if {@code arena} is a confined arena owned by another thread.
     */
    private static MemorySegment own(final MemorySegment ptr, final long byteSize, final Arena arena) {
        assert ptr != null && byteSize >= 0L && arena != null;
        if (ptr.equals(MemorySegment.NULL)) {
            return ptr;
        }
        try {
            return ptr.reinterpret(byteSize, arena, s -> {
                try {
                    _free(s);
                } catch (final Throwable t) {
                    throw new RuntimeException("failed to free " + s, t);
                }
            });
        } catch (final Throwable t) {
            // e.g. the arena got closed meanwhile, or is confined to another thread; the memory is not owned by the
            // arena
            try {
                _free(ptr);
            } catch (final Throwable t2) {
                t.addSuppressed(t2);
            }
            throw t; // unchecked only, by precise rethrow; reinterpret throws no checked exceptions
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code free} with the specified pointer.
     *
     * @param ptr a segment whose address was returned by {@code malloc}, or {@link MemorySegment#NULL}.
     * @throws Throwable if the invocation fails.
     */
    private static void _free(final MemorySegment ptr) throws Throwable {
        assert ptr != null;
        _F_free.HANDLE.invokeExact(ptr);
    }

    /**
     * Deallocates the specified memory using C's {@code free}.
     * <p>
     * Passing {@link MemorySegment#NULL} does nothing. Passing an address not returned by {@code malloc}, or one
     * already freed, is undefined behaviour in C and may crash the JVM. Never call this method on a segment returned by
     * {@link #malloc(long, Arena)} or {@link #calloc(long, long, Arena)}; it is freed when its arena is closed.
     *
     * @param ptr a segment whose address was returned by {@link #malloc(long)}, {@link #calloc(long, long)}, or
     *            {@link #realloc(MemorySegment, long)}; or {@link MemorySegment#NULL}.
     * @throws Throwable if the invocation fails.
     * @see <a href="https://en.cppreference.com/w/c/memory/free">free</a>
     */
    public static void free(final MemorySegment ptr) throws Throwable {
        Objects.requireNonNull(ptr, "ptr is null");
        _free(ptr);
    }

    // -----------------------------------------------------------------------------------------------------------------

//    /**
//     * Whether {@code size_t} is passed as an {@code int}; i.e. a 4-byte {@code size_t}.
//     */
//    private static final boolean SIZE_T_INT = Stddef.size_t().carrier() == int.class;
//
//    /**
//     * Invokes C's {@code malloc} with the specified size, using the handle of the native type.
//     *
//     * @param size the number of bytes to allocate; checked with {@link Stddef#requireValidSize_t(long)}.
//     * @return a zero-length segment whose address is the result of {@code malloc}.
//     * @throws Throwable if the invocation fails.
//     */
//    private static MemorySegment _malloc2(final long size) throws Throwable {
//        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0; // see Stddef#requireValidSize_t
//        final MemorySegment result;
//        if (SIZE_T_INT) {
//            // fits in 32 bits, as checked; a value above Integer.MAX_VALUE becomes a negative int, with the same
//            bits,
//            // which C reads as the unsigned value
//            result = (MemorySegment) _Malloc.HANDLE_NATIVE.invokeExact((int) size);
//        } else {
//            result = (MemorySegment) _Malloc.HANDLE_NATIVE.invokeExact(size);
//        }
//        assert result.byteSize() == 0; // zero-length, whether or not the result is MemorySegment.NULL
//        return result;
//    }

    /**
     * Invokes C's {@code malloc} with the specified size.
     *
     * @param size the number of bytes to allocate; checked with {@link Stddef#requireValidSize_t(long)}.
     * @return a zero-length segment whose address is the result of {@code malloc}.
     * @throws Throwable if the invocation fails.
     */
    private static MemorySegment _malloc(final long size) throws Throwable {
        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0; // see Stddef#requireValidSize_t
        final var result = (MemorySegment) _F_malloc.HANDLE.invokeExact(size);
        assert result.byteSize() == 0; // zero-length, whether or not the result is MemorySegment.NULL
        return result;
    }

    /**
     * Allocates the specified number of bytes using C's {@code malloc}.
     * <p>
     * The memory is uninitialized, and must be deallocated with {@link #free(MemorySegment)}. The returned segment is
     * zero-length, as returned by the linker; to access it, use {@link MemorySegment#reinterpret(long)}, or use
     * {@link #malloc(long, Arena)} instead.
     *
     * @param size the number of bytes to allocate.
     * @return a {@linkplain MemorySegment##wrapping-addresses zero-length} segment whose address is the allocated
     *         memory, or {@link MemorySegment#NULL} on failure. With {@code size} of {@code 0}, it is
     *         implementation-defined whether {@code NULL} or a unique address, which must still be freed, is returned.
     * @throws IllegalArgumentException if {@code size} is negative, or greater than {@link Stddef#MAX_SIZE_T}.
     * @throws Throwable                if the invocation fails.
     * @see <a href="https://en.cppreference.com/w/c/memory/malloc">malloc</a>
     */
    public static MemorySegment malloc(final long size) throws Throwable {
        return _malloc(Stddef.requireValidSize_t(size));
    }

    /**
     * Allocates the specified number of bytes using C's {@code malloc}, and returns a segment of {@code size} bytes
     * which is freed, with C's {@code free}, when the specified arena is closed.
     * <p>
     * The memory is uninitialized. The segment must not be passed to {@link #free(MemorySegment)}, nor to
     * {@link #realloc(MemorySegment, long)}.
     * <p>
     * With {@link Arena#global()}, which is never closed, the memory is never freed; for memory freed by the caller,
     * use {@link #malloc(long)} and {@link #free(MemorySegment)} instead.
     *
     * @param size  the number of bytes to allocate.
     * @param arena an arena whose closing frees the memory.
     * @return a segment of {@code size} bytes, associated with {@code arena}; or {@link MemorySegment#NULL} when
     *         {@code malloc} fails.
     * @throws IllegalArgumentException if {@code size} is negative, or greater than {@link Stddef#MAX_SIZE_T}.
     * @throws IllegalStateException    if {@code arena} is already closed; nothing is allocated.
     * @throws WrongThreadException     if {@code arena} is a confined arena owned by another thread; the allocated
     *                                  memory is freed.
     * @throws Throwable                if the invocation fails.
     * @see <a
     *         href="https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/foreign/Linker.html#by-ref">
     *         Functions returning pointers</a>
     */
    public static MemorySegment malloc(final long size, final Arena arena) throws Throwable {
        Stddef.requireValidSize_t(size);
        requireAlive(arena);
        return own(_malloc(size), size, arena);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code calloc} with the specified number and size of elements.
     *
     * @param nmemb the number of elements; checked with {@link Stddef#requireValidSize_t(long)}.
     * @param size  the size of each element, in bytes; checked with {@link Stddef#requireValidSize_t(long)}.
     * @return a zero-length segment whose address is the result of {@code calloc}.
     * @throws Throwable if the invocation fails.
     */
    private static MemorySegment _calloc(final long nmemb, final long size) throws Throwable {
        assert nmemb >= 0L && Long.compareUnsigned(nmemb, Stddef.MAX_SIZE_T) <= 0; // see Stddef#requireValidSize_t
        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0;
        final var result = (MemorySegment) _F_calloc.HANDLE.invokeExact(nmemb, size);
        assert result.byteSize() == 0; // zero-length, whether or not the result is MemorySegment.NULL
        return result;
    }

    /**
     * Allocates memory for an array of the specified number of elements of the specified size, initialized to zero,
     * using C's {@code calloc}.
     * <p>
     * The memory must be deallocated with {@link #free(MemorySegment)}. The returned segment is zero-length, as
     * returned by the linker; to access it, use {@link MemorySegment#reinterpret(long)}, or use
     * {@link #calloc(long, long, Arena)} instead.
     * <p>
     * Unlike {@code malloc(nmemb * size)}, {@code calloc} checks the product for overflow, and returns {@code NULL}
     * when it does not fit in {@code size_t}.
     *
     * @param nmemb the number of elements.
     * @param size  the size of each element, in bytes.
     * @return a zero-length segment whose address is the allocated memory, or {@link MemorySegment#NULL} on failure.
     *         With a total size of {@code 0}, it is implementation-defined whether {@code NULL} or a unique address,
     *         which must still be freed, is returned.
     * @throws IllegalArgumentException if {@code nmemb} or {@code size} is negative, or greater than
     *                                  {@link Stddef#MAX_SIZE_T}.
     * @throws Throwable                if the invocation fails.
     * @see <a href="https://en.cppreference.com/w/c/memory/calloc">calloc</a>
     */
    public static MemorySegment calloc(final long nmemb, final long size) throws Throwable {
        return _calloc(Stddef.requireValidSize_t(nmemb), Stddef.requireValidSize_t(size));
    }

    /**
     * Allocates memory for an array of the specified number of elements of the specified size, initialized to zero,
     * using C's {@code calloc}, and returns a segment of {@code nmemb * size} bytes which is freed, with C's
     * {@code free}, when the specified arena is closed.
     * <p>
     * The segment must not be passed to {@link #free(MemorySegment)}, nor to {@link #realloc(MemorySegment, long)}.
     * With {@link Arena#global()}, which is never closed, the memory is never freed.
     *
     * @param nmemb the number of elements.
     * @param size  the size of each element, in bytes.
     * @param arena an arena whose closing frees the memory.
     * @return a segment of {@code nmemb * size} bytes, associated with {@code arena}; or {@link MemorySegment#NULL}
     *         when {@code calloc} fails, e.g. when {@code nmemb * size} overflows, as with
     *         {@link #calloc(long, long)}.
     * @throws IllegalArgumentException if {@code nmemb} or {@code size} is negative, or greater than
     *                                  {@link Stddef#MAX_SIZE_T}.
     * @throws IllegalStateException    if {@code arena} is already closed; nothing is allocated.
     * @throws WrongThreadException     if {@code arena} is a confined arena owned by another thread; the allocated
     *                                  memory is freed.
     * @throws Throwable                if the invocation fails.
     * @see <a href="https://en.cppreference.com/w/c/memory/calloc">calloc</a>
     */
    public static MemorySegment calloc(final long nmemb, final long size, final Arena arena) throws Throwable {
        Stddef.requireValidSize_t(nmemb);
        Stddef.requireValidSize_t(size);
        requireAlive(arena);
        final var ptr = _calloc(nmemb, size);
        final long byteSize;
        try {
            byteSize = Math.multiplyExact(nmemb, size);
        } catch (final ArithmeticException ae) {
            // 2^63 bytes, or more; calloc returns NULL as no platform can allocate it, so this is the same as the
            // result of calloc(long, long). should it ever not, the memory cannot be a segment, so free it
            if (!ptr.equals(MemorySegment.NULL)) {
                _free(ptr);
                throw new OutOfMemoryError("nmemb(" + nmemb + ") * size(" + size + ") exceeds Long.MAX_VALUE");
            }
            return ptr;
        }
        return own(ptr, byteSize, arena);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code realloc} with the specified pointer and size.
     *
     * @param ptr  a segment whose address was returned by {@code malloc}, {@code calloc}, or {@code realloc}; or
     *             {@link MemorySegment#NULL}.
     * @param size the new size, in bytes; checked with {@link Stddef#requireValidSize_t(long)}, and not {@code 0}.
     * @return a zero-length segment whose address is the result of {@code realloc}.
     * @throws Throwable if the invocation fails.
     */
    private static MemorySegment _realloc(final MemorySegment ptr, final long size) throws Throwable {
        assert ptr != null;
        assert size > 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0; // see Stddef#requireValidSize_t
        final var result = (MemorySegment) _F_realloc.HANDLE.invokeExact(ptr, size);
        assert result.byteSize() == 0; // zero-length, whether or not the result is MemorySegment.NULL
        return result;
    }

    /**
     * Changes the size of the specified memory using C's {@code realloc}.
     * <p>
     * The contents are kept up to the smaller of the old and new sizes; any added memory is uninitialized. On success,
     * the memory may have been moved, and {@code ptr} must not be used, nor freed, any more; use the result instead. On
     * failure, {@link MemorySegment#NULL} is returned, and {@code ptr} is left untouched, and must still be freed.
     * <p>
     * With {@code ptr} of {@link MemorySegment#NULL}, this method behaves like {@link #malloc(long)}. A {@code size} of
     * {@code 0} is rejected; its behaviour is implementation-defined until C17, and undefined since C23; use
     * {@link #free(MemorySegment)} instead.
     * <p>
     * Never call this method on a segment returned by {@link #malloc(long, Arena)} or
     * {@link #calloc(long, long, Arena)}; its arena would free the old address when closed.
     *
     * @param ptr  a segment whose address was returned by {@link #malloc(long)}, {@link #calloc(long, long)}, or
     *             {@link #realloc(MemorySegment, long)}; or {@link MemorySegment#NULL}.
     * @param size the new size, in bytes.
     * @return a zero-length segment whose address is the reallocated memory, or {@link MemorySegment#NULL} on failure.
     * @throws IllegalArgumentException if {@code size} is {@code 0}, negative, or greater than
     *                                  {@link Stddef#MAX_SIZE_T}.
     * @throws Throwable                if the invocation fails.
     * @see <a href="https://en.cppreference.com/w/c/memory/realloc">realloc</a>
     */
    public static MemorySegment realloc(final MemorySegment ptr, final long size) throws Throwable {
        Objects.requireNonNull(ptr, "ptr is null");
        if (Stddef.requireValidSize_t(size) == 0L) {
            throw new IllegalArgumentException("size is 0; use free");
        }
        return _realloc(ptr, size);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code rand}.
     *
     * @return the result of {@code rand}.
     * @throws Throwable if the invocation fails.
     */
    private static int _rand() throws Throwable {
        final int result = (int) _F_rand.HANDLE.invokeExact();
        assert result >= 0; // 0 to RAND_MAX
        return result;
    }

    /**
     * Returns a pseudo-random integer, in the range {@code 0} to {@code RAND_MAX}, using C's {@code rand}.
     * <p>
     * {@code RAND_MAX} is {@code 2147483647} on glibc, musl, and macOS; the C standard requires only {@code 32767}. The
     * sequence is the same for the same seed, set with {@link #srand(long)}; without one, it is as if seeded with
     * {@code 1}. The state is shared by the whole process, including native code; and {@code rand} is not required to
     * avoid data races, so concurrent calls from several threads may not be safe. The quality of the sequence is
     * implementation-defined, and not suitable for cryptography.
     *
     * @return a pseudo-random integer in the range {@code 0} to {@code RAND_MAX}.
     * @throws Throwable if the invocation fails.
     * @see <a href="https://pubs.opengroup.org/onlinepubs/9799919799/functions/rand.html">rand</a>
     */
    public static int rand() throws Throwable {
        return _rand();
    }

    /**
     * Invokes C's {@code srand} with the specified seed.
     *
     * @param seed the seed; an {@code unsigned int}, as the same 32 bits.
     * @throws Throwable if the invocation fails.
     */
    private static void _srand(final int seed) throws Throwable {
        _F_srand.HANDLE.invokeExact(seed);
    }

    /**
     * Seeds the pseudo-random sequence returned by {@link #rand()} using C's {@code srand}.
     * <p>
     * Calling with the same seed repeats the same sequence. The seed is C's {@code unsigned int}, whose range,
     * {@code 0} to {@code UINT_MAX} ({@code 4294967295}), needs a {@code long} in Java; e.g.
     * {@code srand(4294967295L)}.
     *
     * @param seed the seed; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}), inclusive.
     * @throws IllegalArgumentException if {@code seed} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     * @see <a href="https://pubs.opengroup.org/onlinepubs/9799919799/functions/srand.html">srand</a>
     */
    public static void srand(final long seed) throws Throwable {
        if (seed < 0L || seed > 0xFFFFFFFFL) {
            throw new IllegalArgumentException("seed(" + seed + ") is not in the range of unsigned int");
        }
        _srand((int) seed); // the same 32 bits
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _abs(final int j) throws Throwable {
        final int result = (int) _F_abs.HANDLE.invokeExact(j);
        return result;
    }

    /**
     * Returns the absolute value of the specified integer using C's {@code abs}.
     * <p>
     * As in C, the absolute value of {@link Integer#MIN_VALUE} ({@code INT_MIN}) cannot be represented, and the result
     * is undefined; on common platforms, {@code INT_MIN} itself is returned, as {@link Math#abs(int)} does.
     *
     * @param j the integer.
     * @return the absolute value of {@code j}.
     * @throws Throwable if the invocation fails.
     */
    public static int abs(final int j) throws Throwable {
        return _abs(j);
    }

    // -----------------------------------------------------------------------------------------------------------------
    static MemorySegment _getenv(final MemorySegment name) throws Throwable {
        return (MemorySegment) _F_getenv.HANDLE.invokeExact(name);
    }

    /**
     * Searches the environment for the specified name using C's {@code getenv}.
     * <p>
     * C's environment and {@link System#getenv(String)} start the same, but {@link System#getenv(String)} is a snapshot
     * taken at JVM startup; a later change through C (e.g. {@code setenv}) is seen here only.
     *
     * @param name a segment holding the null-terminated name.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the value; or
     *         {@link MemorySegment#NULL} if not found. The value must not be modified, and may be overwritten by a
     *         later call.
     * @throws IllegalArgumentException if {@code name} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment getenv(final MemorySegment name) throws Throwable {
        return _getenv(requireString(name, "name"));
    }

    public static @Nullable String getenv(final Arena arena, final String name) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(name, "name is null");
        return Optional.of(Stdlib.getenv(arena.allocateFrom(name)))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> v.getString(0L))
                .orElse(null);
    }

    /**
     * Searches the environment for the specified name using C's {@code getenv}, and returns the value as a string.
     * <p>
     * The name is copied into a temporary arena, freed before this method returns; and the value is copied into the
     * returned string, so a later call, which may overwrite C's value, does not change it.
     * <p>
     * C's environment and {@link System#getenv(String)} start the same, but {@link System#getenv(String)} is a snapshot
     * taken at JVM startup; a later change through C (e.g. {@code setenv}) is seen here only.
     *
     * @param name the name; encoded as UTF-8.
     * @return the value, decoded as UTF-8; or {@code null} if not found.
     * @throws IllegalArgumentException if {@code name} contains a null character.
     * @throws Throwable                if the invocation fails.
     * @see Arena#ofConfined()
     * @see #getenv(Arena, String)
     */
    public static @Nullable String getenv(final String name) throws Throwable {
        Objects.requireNonNull(name, "name is null");
        try (var arena = Arena.ofConfined()) {
            return getenv(arena, name);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static void _qsort(final MemorySegment base, final long nmemb, final long size,
                               final MemorySegment compar)
            throws Throwable {
        assert nmemb >= 0L && Long.compareUnsigned(nmemb, Stddef.MAX_SIZE_T) <= 0; // see Stddef#requireValidSize_t
        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0;
        _F_qsort.HANDLE.invokeExact(base, nmemb, size, compar);
    }

    /**
     * Checks the array of {@code qsort} and {@code bsearch}.
     *
     * @param base  the array.
     * @param nmemb the number of elements.
     * @param size  the size of each element.
     * @throws IllegalArgumentException if {@code base} is {@link MemorySegment#NULL}, {@code nmemb} or {@code size} is
     *                                  not a valid {@code size_t}, {@code nmemb * size} overflows, or {@code base} is
     *                                  smaller than {@code nmemb * size} bytes.
     */
    private static void checkArray(final MemorySegment base, final long nmemb, final long size) {
        Stddef.requireValidSize_t(nmemb);
        Stddef.requireValidSize_t(size);
        final long bytes;
        try {
            bytes = Math.multiplyExact(nmemb, size);
        } catch (final ArithmeticException ae) {
            throw new IllegalArgumentException("nmemb(" + nmemb + ") * size(" + size + ") overflows", ae);
        }
        requireBytes(base, bytes, "base");
    }

    /**
     * Sorts the specified array, of {@code nmemb} elements of {@code size} bytes each, in ascending order of the
     * specified C comparison function using C's {@code qsort}.
     *
     * @param base   the array; at least {@code nmemb * size} bytes.
     * @param nmemb  the number of elements.
     * @param size   the size of each element, in bytes.
     * @param compar a pointer to a C function {@code int (*)(const void *, const void *)}, e.g. an upcall stub; must
     *               not be {@link MemorySegment#NULL}.
     * @throws IllegalArgumentException if {@code base} or {@code compar} is {@link MemorySegment#NULL}, {@code nmemb}
     *                                  or {@code size} is not a valid {@code size_t}, or {@code base} is smaller than
     *                                  {@code nmemb * size} bytes.
     * @throws Throwable                if the invocation fails.
     * @see #qsort(MemorySegment, long, long, Comparator)
     */
    public static void qsort(final MemorySegment base, final long nmemb, final long size, final MemorySegment compar)
            throws Throwable {
        checkArray(base, nmemb, size);
        requireWritableBytes(base, 0L, "base");
        _qsort(base, nmemb, size, requireNonNULL(compar, "compar"));
    }

    /**
     * Sorts the specified array, of {@code nmemb} elements of {@code size} bytes each, in ascending order of the
     * specified comparator using C's {@code qsort}.
     * <p>
     * The comparator is called back from C, through an upcall stub, with two segments of {@code size} bytes each,
     * pointing into {@code base}. An exception thrown by the comparator would terminate the JVM, were it let out of the
     * upcall; instead, the first one is caught, every later comparison returns {@code 0}, and it is rethrown once
     * {@code qsort} returns, leaving {@code base} in an unspecified order.
     *
     * @param base   the array; at least {@code nmemb * size} bytes.
     * @param nmemb  the number of elements.
     * @param size   the size of each element, in bytes.
     * @param compar the comparator.
     * @throws IllegalArgumentException if {@code base} is {@link MemorySegment#NULL}, {@code nmemb} or {@code size} is
     *                                  not a valid {@code size_t}, or {@code base} is smaller than {@code nmemb * size}
     *                                  bytes.
     * @throws Throwable                if the invocation fails, or what {@code compar} threw.
     */
    public static void qsort(final MemorySegment base, final long nmemb, final long size,
                             final Comparator<? super MemorySegment> compar)
            throws Throwable {
        Objects.requireNonNull(compar, "compar is null");
        checkArray(base, nmemb, size);
        requireWritableBytes(base, 0L, "base");
        final var guarded = new GuardedComparator(compar);
        final var element = ValueLayout.ADDRESS.withTargetLayout(
                MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE));
        try (var arena = Arena.ofConfined()) {
            final var stub = Linker.nativeLinker().upcallStub(
                    GuardedComparator.COMPARE.bindTo(guarded),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, element, element),
                    arena
            );
            _qsort(base, nmemb, size, stub);
        }
        guarded.rethrowIfFailed();
    }

    /**
     * A comparator called back from C, which must not throw; the first failure is kept, to be rethrown after the call.
     */
    private static final class GuardedComparator {

        private static final MethodHandle COMPARE;

        static {
            try {
                COMPARE = MethodHandles.lookup().findVirtual(
                        GuardedComparator.class, "compare",
                        MethodType.methodType(int.class, MemorySegment.class, MemorySegment.class)
                );
            } catch (final ReflectiveOperationException roe) {
                throw new ExceptionInInitializerError(roe);
            }
        }

        private GuardedComparator(final Comparator<? super MemorySegment> delegate) {
            this(delegate, null);
        }

        /**
         * Creates a new instance whose first argument is replaced with the specified key; for {@code bsearch}, whose
         * first argument is always {@code key}, but zero-length.
         *
         * @param delegate the comparator.
         * @param key      the key to pass as the first argument; or {@code null} to pass the first argument.
         */
        private GuardedComparator(final Comparator<? super MemorySegment> delegate, final MemorySegment key) {
            super();
            this.delegate = delegate;
            this.key = key;
        }

        private int compare(final MemorySegment a, final MemorySegment b) {
            if (failure != null) {
                return 0;
            }
            try {
                return delegate.compare(key == null ? a : key, b);
            } catch (final Throwable t) {
                failure = t;
                return 0;
            }
        }

        private void rethrowIfFailed() throws Throwable {
            if (failure != null) {
                throw failure;
            }
        }

        private final Comparator<? super MemorySegment> delegate;

        private final MemorySegment key;

        private Throwable failure;
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _strtoll(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_strtoll.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _strtoll(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_strtoll.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Checks the arguments of {@code strtod}, {@code strtol}, and the like.
     *
     * @param nptr   the string.
     * @param endptr the {@code char **}, or {@link MemorySegment#NULL}.
     */
    private static void checkStrto(final MemorySegment nptr, final MemorySegment endptr) {
        requireString(nptr, "nptr");
        if (!Objects.requireNonNull(endptr, "endptr is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(endptr, ValueLayout.ADDRESS.byteSize(), "endptr");
        }
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long} using C's {@code strtoll}.
     * <p>
     * Out-of-range values are clamped to {@link Long#MIN_VALUE} or {@link Long#MAX_VALUE}, with {@code errno} set to
     * {@code ERANGE}; but {@code errno} is not observable here, as the JVM may change it before this method returns.
     * Use {@link #strtoll(MemorySegment, MemorySegment, int, MemorySegment)} to capture it.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}. Compare its value's {@link MemorySegment#address() address} with
     *               {@code nptr}'s to learn how many bytes were converted; none if equal.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoll(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkStrto(nptr, endptr);
        return _strtoll(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long} using C's {@code strtoll}, and
     * captures {@code errno} into the specified segment.
     * <p>
     * Read the captured {@code errno} with:
     * {@snippet :
     * var layout = Linker.Option.captureStateLayout();
     * var state = arena.allocate(layout);
     * long value = Stdlib.strtoll(nptr, endptr, 10, state);
     * int errno = (int) layout.varHandle(MemoryLayout.PathElement.groupElement("errno")).get(state, 0L);
     *}
     * <p>
     * C sets {@code errno} on failure, but does not clear it on success; the value captured is meaningful only when the
     * result is {@link Long#MIN_VALUE} or {@link Long#MAX_VALUE}, where {@code ERANGE} tells an out-of-range input.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer, or {@code state} is
     *                                  {@link MemorySegment#NULL} or smaller than the capture state layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoll(final MemorySegment nptr, final MemorySegment endptr, final int base,
                               final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireWritableBytes(state, Linker.Option.captureStateLayout().byteSize(), "state");
        return _strtoll(nptr, endptr, base, state);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long} using C's {@code strtoll}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * See {@link #strtoll(MemorySegment, MemorySegment, int)}; {@code errno} is not observable here.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoll(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtoll(arena.allocateFrom(nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long} using C's {@code strtoll}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtoll(MemorySegment, MemorySegment, int)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoll(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtoll(arena, nptr, base);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Checks a {@code state} segment, to capture {@code errno} into.
     *
     * @param state the segment to check.
     * @return the {@code state}.
     */
    private static MemorySegment requireState(final MemorySegment state) {
        return requireWritableBytes(state, Linker.Option.captureStateLayout().byteSize(), "state");
    }

    // ---------------------------------------------------------------------------------------------------------- atof

    private static double _atof(final MemorySegment nptr) throws Throwable {
        final double result = (double) _F_atof.HANDLE.invokeExact(nptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code atof}.
     * <p>
     * Except for the behaviour on error, this is the same as {@code strtod(nptr, NULL)}; {@code errno} is not required
     * to be set. Use {@link #strtod(MemorySegment, MemorySegment, MemorySegment)} to tell an error. The decimal-point
     * character is that of the current C locale ({@code LC_NUMERIC}).
     *
     * @param nptr a segment holding the null-terminated string.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static double atof(final MemorySegment nptr) throws Throwable {
        return _atof(requireString(nptr, "nptr"));
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code atof}.
     * <p>
     * See {@link #atof(MemorySegment)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static double atof(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _atof(arena.allocateFrom(nptr));
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code atof}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See {@link #atof(MemorySegment)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static double atof(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return atof(arena, nptr);
        }
    }

    // ------------------------------------------------------------------------------------------ atoi, atol, atoll

    private static int _atoi(final MemorySegment nptr) throws Throwable {
        final int result = (int) _F_atoi.HANDLE.invokeExact(nptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to an {@code int} using C's {@code atoi}.
     * <p>
     * Except for the behaviour on error, this is the same as {@code (int)strtol(nptr, NULL, 10)}. A value which cannot
     * be represented is undefined behaviour in C; in practice, an unspecified value is returned.
     *
     * @param nptr a segment holding the null-terminated string.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int atoi(final MemorySegment nptr) throws Throwable {
        return _atoi(requireString(nptr, "nptr"));
    }

    /**
     * Converts the initial portion of the specified string to an {@code int} using C's {@code atoi}.
     * <p>
     * See {@link #atoi(MemorySegment)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static int atoi(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _atoi(arena.allocateFrom(nptr));
    }

    /**
     * Converts the initial portion of the specified string to an {@code int} using C's {@code atoi}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See {@link #atoi(MemorySegment)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static int atoi(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return atoi(arena, nptr);
        }
    }

    private static long _atol(final MemorySegment nptr) throws Throwable {
        final long result = (long) _F_atol.HANDLE.invokeExact(nptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code atol}.
     * <p>
     * Except for the behaviour on error, this is the same as {@code strtol(nptr, NULL, 10)}. A value which cannot be
     * represented is undefined behaviour in C; in practice, an unspecified value is returned.
     *
     * @param nptr a segment holding the null-terminated string.
     * @return the converted value, in the range of C's {@code long}; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long atol(final MemorySegment nptr) throws Throwable {
        return _atol(requireString(nptr, "nptr"));
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code atol}.
     * <p>
     * See {@link #atol(MemorySegment)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long atol(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _atol(arena.allocateFrom(nptr));
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code atol}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See {@link #atol(MemorySegment)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long atol(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return atol(arena, nptr);
        }
    }

    private static long _atoll(final MemorySegment nptr) throws Throwable {
        final long result = (long) _F_atoll.HANDLE.invokeExact(nptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long int} using C's {@code atoll}.
     * <p>
     * Except for the behaviour on error, this is the same as {@code strtoll(nptr, NULL, 10)}. A value which cannot be
     * represented is undefined behaviour in C; in practice, an unspecified value is returned.
     *
     * @param nptr a segment holding the null-terminated string.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long atoll(final MemorySegment nptr) throws Throwable {
        return _atoll(requireString(nptr, "nptr"));
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long int} using C's {@code atoll}.
     * <p>
     * See {@link #atoll(MemorySegment)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long atoll(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _atoll(arena.allocateFrom(nptr));
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long int} using C's {@code atoll}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #atoll(MemorySegment)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long atoll(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return atoll(arena, nptr);
        }
    }

    // ------------------------------------------------------------------------------------------ strfromd, strfromf

    /**
     * The format allowed for {@code strfromd} and {@code strfromf}: {@code %}, an optional precision without {@code *},
     * and one of the conversion specifiers {@code a A e E f F g G}; any other is undefined behaviour in C.
     */
    private static final Pattern STRFROM_FORMAT = Pattern.compile("%(?:\\.[0-9]*)?[aAeEfFgG]");

    /**
     * Checks the arguments of {@code strfromd} and {@code strfromf}.
     *
     * @param s      the array to write into, or {@link MemorySegment#NULL} with an {@code n} of {@code 0}.
     * @param n      the maximum number of bytes to write.
     * @param format the format.
     */
    private static void checkStrfrom(final MemorySegment s, final long n, final String format) {
        Stddef.requireValidSize_t(n);
        if (Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            if (n != 0L) {
                throw new IllegalArgumentException("s is NULL, and n(" + n + ") is not 0");
            }
        } else {
            requireWritableBytes(s, n, "s");
        }
        if (!STRFROM_FORMAT.matcher(format).matches()) {
            throw new IllegalArgumentException(
                    "format(" + format + ") is not %, an optional precision, and one of a A e E f F g G");
        }
    }

    private static int _strfromd(final MemorySegment s, final long n, final MemorySegment format, final double fp)
            throws Throwable {
        final int result = (int) _F_strfromd.HANDLE.invokeExact(s, n, format, fp);
        return result;
    }

    /**
     * Writes the specified {@code double}, under control of the specified format, into the specified array, of at most
     * {@code n} bytes including the terminating null character, using C's {@code strfromd}.
     * <p>
     * This is the same as {@code snprintf(s, n, format, fp)}, except that the format must be {@code %}, an optional
     * precision without {@code *} (e.g. {@code .3}), and one of the conversion specifiers {@code a}, {@code A},
     * {@code e}, {@code E}, {@code f}, {@code F}, {@code g}, or {@code G}; e.g. {@code "%.17g"}. {@code strfromd} is
     * new in C23, and missing from, e.g., musl and macOS.
     *
     * @param s      the array to write into; at least {@code n} bytes. Or {@link MemorySegment#NULL} with an {@code n}
     *               of {@code 0}, to only count the bytes that would be written.
     * @param n      the maximum number of bytes to write, including the terminating null character.
     * @param format a segment holding the null-terminated format.
     * @param fp     the value to write.
     * @return the number of bytes that would have been written had {@code n} been large enough, not counting the
     *         terminating null character; the output is complete if, and only if, it is not negative and less than
     *         {@code n}.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, {@code s} is smaller than {@code n}
     *                                  bytes, or {@code format} is {@link MemorySegment#NULL}, has no null character
     *                                  within its bounds, or is not of the form above.
     * @throws UnsatisfiedLinkError     if {@code strfromd} is not in the running C library.
     * @throws Throwable                if the invocation fails.
     */
    public static int strfromd(final MemorySegment s, final long n, final MemorySegment format, final double fp)
            throws Throwable {
        checkStrfrom(s, n, requireString(format, "format").getString(0L));
        return _strfromd(s, n, format, fp);
    }

    /**
     * Formats the specified {@code double}, under control of the specified format, using C's {@code strfromd}, and
     * returns the result as a string.
     * <p>
     * {@code strfromd} is called twice: with a {@code s} of {@code NULL} and an {@code n} of {@code 0}, to count the
     * bytes, and then with an array of that many bytes plus one, allocated in {@code arena}. See
     * {@link #strfromd(MemorySegment, long, MemorySegment, double)} for the format, which is not checked here.
     *
     * @param arena  an arena for allocating the native copy of {@code format}, and the array to write into.
     * @param format the format, e.g. {@code "%.17g"}; encoded as UTF-8.
     * @param fp     the value to write.
     * @return the written string, decoded as UTF-8.
     * @throws UnsatisfiedLinkError if {@code strfromd} is not in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public static String strfromd(final Arena arena, final String format, final double fp) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        final var f = arena.allocateFrom(format);
        final int length = _strfromd(MemorySegment.NULL, 0L, f, fp);
        final var s = arena.allocate(length + 1L);
        _strfromd(s, s.byteSize(), f, fp);
        return s.getString(0L);
    }

    /**
     * Formats the specified {@code double}, under control of the specified format, using C's {@code strfromd}, and
     * returns the result as a string.
     * <p>
     * The format and the array are allocated in a temporary arena, freed before this method returns. See
     * {@link #strfromd(Arena, String, double)}.
     *
     * @param format the format, e.g. {@code "%.17g"}; encoded as UTF-8.
     * @param fp     the value to write.
     * @return the written string, decoded as UTF-8.
     * @throws UnsatisfiedLinkError if {@code strfromd} is not in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public static String strfromd(final String format, final double fp) throws Throwable {
        Objects.requireNonNull(format, "format is null");
        try (var arena = Arena.ofConfined()) {
            return strfromd(arena, format, fp);
        }
    }

    private static int _strfromf(final MemorySegment s, final long n, final MemorySegment format, final float fp)
            throws Throwable {
        final int result = (int) _F_strfromf.HANDLE.invokeExact(s, n, format, fp);
        return result;
    }

    /**
     * Writes the specified {@code float}, under control of the specified format, into the specified array, of at most
     * {@code n} bytes including the terminating null character, using C's {@code strfromf}.
     * <p>
     * See {@link #strfromd(MemorySegment, long, MemorySegment, double) strfromd} for the format. Unlike
     * {@code snprintf}, the value is not promoted to {@code double}. {@code strfromf} is new in C23, and missing from,
     * e.g., musl and macOS.
     *
     * @param s      the array to write into; at least {@code n} bytes. Or {@link MemorySegment#NULL} with an {@code n}
     *               of {@code 0}, to only count the bytes that would be written.
     * @param n      the maximum number of bytes to write, including the terminating null character.
     * @param format a segment holding the null-terminated format.
     * @param fp     the value to write.
     * @return the number of bytes that would have been written had {@code n} been large enough, not counting the
     *         terminating null character.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, {@code s} is smaller than {@code n}
     *                                  bytes, or {@code format} is {@link MemorySegment#NULL}, has no null character
     *                                  within its bounds, or is not of the allowed form.
     * @throws UnsatisfiedLinkError     if {@code strfromf} is not in the running C library.
     * @throws Throwable                if the invocation fails.
     */
    public static int strfromf(final MemorySegment s, final long n, final MemorySegment format, final float fp)
            throws Throwable {
        checkStrfrom(s, n, requireString(format, "format").getString(0L));
        return _strfromf(s, n, format, fp);
    }

    /**
     * Formats the specified {@code float}, under control of the specified format, using C's {@code strfromf}, and
     * returns the result as a string.
     * <p>
     * {@code strfromf} is called twice: with a {@code s} of {@code NULL} and an {@code n} of {@code 0}, to count the
     * bytes, and then with an array of that many bytes plus one, allocated in {@code arena}. See
     * {@link #strfromf(MemorySegment, long, MemorySegment, float)} for the format, which is not checked here.
     *
     * @param arena  an arena for allocating the native copy of {@code format}, and the array to write into.
     * @param format the format, e.g. {@code "%.17g"}; encoded as UTF-8.
     * @param fp     the value to write.
     * @return the written string, decoded as UTF-8.
     * @throws UnsatisfiedLinkError if {@code strfromf} is not in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public static String strfromf(final Arena arena, final String format, final float fp) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        final var f = arena.allocateFrom(format);
        final int length = _strfromf(MemorySegment.NULL, 0L, f, fp);
        final var s = arena.allocate(length + 1L);
        _strfromf(s, s.byteSize(), f, fp);
        return s.getString(0L);
    }

    /**
     * Formats the specified {@code float}, under control of the specified format, using C's {@code strfromf}, and
     * returns the result as a string.
     * <p>
     * The format and the array are allocated in a temporary arena, freed before this method returns. See
     * {@link #strfromf(Arena, String, float)}.
     *
     * @param format the format, e.g. {@code "%.17g"}; encoded as UTF-8.
     * @param fp     the value to write.
     * @return the written string, decoded as UTF-8.
     * @throws UnsatisfiedLinkError if {@code strfromf} is not in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public static String strfromf(final String format, final float fp) throws Throwable {
        Objects.requireNonNull(format, "format is null");
        try (var arena = Arena.ofConfined()) {
            return strfromf(arena, format, fp);
        }
    }

    // ------------------------------------------------------------------------------------------- strtod, strtof

    private static double _strtod(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        final double result = (double) _F_strtod.HANDLE.invokeExact(nptr, endptr);
        return result;
    }

    private static double _strtod(final MemorySegment nptr, final MemorySegment endptr,
                                  final MemorySegment state)
            throws Throwable {
        final double result = (double) _F_strtod.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code strtod}.
     * <p>
     * Accepted are decimal and hexadecimal ({@code 0x}) floating constants, {@code INF}, {@code INFINITY}, and
     * {@code NAN}, ignoring case; the decimal-point character is that of the current C locale ({@code LC_NUMERIC}). On
     * overflow, {@code ±HUGE_VAL} ({@link Double#POSITIVE_INFINITY ±infinity}) is returned, with {@code errno} set to
     * {@code ERANGE}; use {@link #strtod(MemorySegment, MemorySegment, MemorySegment)} to capture it.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer.
     * @throws Throwable                if the invocation fails.
     */
    public static double strtod(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        checkStrto(nptr, endptr);
        return _strtod(nptr, endptr);
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code strtod}, and captures
     * {@code errno} into the specified segment.
     * <p>
     * See {@link #strtoll(MemorySegment, MemorySegment, int, MemorySegment)} for reading the captured {@code errno}. It
     * is meaningful only when the result is {@code ±HUGE_VAL} (overflow), or a value of a magnitude no greater than
     * {@link Double#MIN_NORMAL} (underflow, where whether {@code errno} is set to {@code ERANGE} is
     * implementation-defined).
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer, or {@code state} is
     *                                  {@link MemorySegment#NULL} or smaller than the capture state layout.
     * @throws Throwable                if the invocation fails.
     */
    public static double strtod(final MemorySegment nptr, final MemorySegment endptr, final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireState(state);
        return _strtod(nptr, endptr, state);
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code strtod}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * See {@link #strtod(MemorySegment, MemorySegment)}; {@code errno} is not observable here.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static double strtod(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtod(arena.allocateFrom(nptr), MemorySegment.NULL);
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code strtod}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtod(MemorySegment, MemorySegment)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static double strtod(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtod(arena, nptr);
        }
    }

    private static float _strtof(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        final float result = (float) _F_strtof.HANDLE.invokeExact(nptr, endptr);
        return result;
    }

    private static float _strtof(final MemorySegment nptr, final MemorySegment endptr,
                                 final MemorySegment state)
            throws Throwable {
        final float result = (float) _F_strtof.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to a {@code float} using C's {@code strtof}.
     * <p>
     * See {@link #strtod(MemorySegment, MemorySegment)} for the accepted forms. On overflow, {@code ±HUGE_VALF}
     * ({@link Float#POSITIVE_INFINITY ±infinity}) is returned, with {@code errno} set to {@code ERANGE}; use
     * {@link #strtof(MemorySegment, MemorySegment, MemorySegment)} to capture it.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @return the converted value; or {@code 0.0f} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer.
     * @throws Throwable                if the invocation fails.
     */
    public static float strtof(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        checkStrto(nptr, endptr);
        return _strtof(nptr, endptr);
    }

    /**
     * Converts the initial portion of the specified string to a {@code float} using C's {@code strtof}, and captures
     * {@code errno} into the specified segment.
     * <p>
     * See {@link #strtod(MemorySegment, MemorySegment, MemorySegment)} for when the captured {@code errno} is
     * meaningful.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0.0f} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer, or {@code state} is
     *                                  {@link MemorySegment#NULL} or smaller than the capture state layout.
     * @throws Throwable                if the invocation fails.
     */
    public static float strtof(final MemorySegment nptr, final MemorySegment endptr, final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireState(state);
        return _strtof(nptr, endptr, state);
    }

    /**
     * Converts the initial portion of the specified string to a {@code float} using C's {@code strtof}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * See {@link #strtof(MemorySegment, MemorySegment)}; {@code errno} is not observable here.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static float strtof(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtof(arena.allocateFrom(nptr), MemorySegment.NULL);
    }

    /**
     * Converts the initial portion of the specified string to a {@code float} using C's {@code strtof}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtof(MemorySegment, MemorySegment)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static float strtof(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtof(arena, nptr);
        }
    }

    // ------------------------------------------------------------------------------- strtol, strtoul, strtoull

    private static long _strtol(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_strtol.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _strtol(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_strtol.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code strtol}.
     * <p>
     * See {@link #strtoll(MemorySegment, MemorySegment, int)}. Out-of-range values are clamped to {@code LONG_MIN} or
     * {@code LONG_MAX}, which are {@link Long#MIN_VALUE} and {@link Long#MAX_VALUE} with an 8-byte {@code long}, and
     * {@link Integer#MIN_VALUE} and {@link Integer#MAX_VALUE} with a 4-byte one; with {@code errno} set to
     * {@code ERANGE}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtol(final MemorySegment nptr, final MemorySegment endptr, final int base) throws Throwable {
        checkStrto(nptr, endptr);
        return _strtol(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code strtol}, and captures
     * {@code errno} into the specified segment.
     * <p>
     * See {@link #strtoll(MemorySegment, MemorySegment, int, MemorySegment)}; the captured {@code errno} is meaningful
     * only when the result is {@code LONG_MIN} or {@code LONG_MAX}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer, or {@code state} is
     *                                  {@link MemorySegment#NULL} or smaller than the capture state layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtol(final MemorySegment nptr, final MemorySegment endptr, final int base,
                              final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireState(state);
        return _strtol(nptr, endptr, base, state);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code strtol}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * See {@link #strtol(MemorySegment, MemorySegment, int)}; {@code errno} is not observable here.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the converted value, in the range of C's {@code long}; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtol(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtol(arena.allocateFrom(nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code strtol}, with an
     * {@code endptr} of {@code NULL}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtol(MemorySegment, MemorySegment, int)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the converted value, in the range of C's {@code long}; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtol(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtol(arena, nptr, base);
        }
    }

    private static long _strtoul(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_strtoul.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _strtoul(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_strtoul.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long int} using C's {@code strtoul}.
     * <p>
     * The result is returned as the bits of the {@code unsigned long}, zero-extended with a 4-byte {@code long}; read
     * it with {@link Long#toUnsignedString(long)} or {@link Long#compareUnsigned(long, long)}. A minus sign negates the
     * value in the unsigned type; e.g. {@code "-1"} converts to {@code ULONG_MAX}. Out-of-range values are clamped to
     * {@code ULONG_MAX}, which is {@code -1L} (all bits set) with an 8-byte {@code long}, and {@code 0xFFFFFFFFL} with
     * a 4-byte one; with {@code errno} set to {@code ERANGE}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoul(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkStrto(nptr, endptr);
        return _strtoul(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long int} using C's {@code strtoul},
     * and captures {@code errno} into the specified segment.
     * <p>
     * See {@link #strtoul(MemorySegment, MemorySegment, int)} and
     * {@link #strtoll(MemorySegment, MemorySegment, int, MemorySegment)}; the captured {@code errno} is meaningful only
     * when the result is {@code ULONG_MAX}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer, or {@code state} is
     *                                  {@link MemorySegment#NULL} or smaller than the capture state layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoul(final MemorySegment nptr, final MemorySegment endptr, final int base,
                               final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireState(state);
        return _strtoul(nptr, endptr, base, state);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long int} using C's {@code strtoul},
     * with an {@code endptr} of {@code NULL}.
     * <p>
     * See {@link #strtoul(MemorySegment, MemorySegment, int)}; {@code errno} is not observable here.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoul(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtoul(arena.allocateFrom(nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long int} using C's {@code strtoul},
     * with an {@code endptr} of {@code NULL}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtoul(MemorySegment, MemorySegment, int)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoul(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtoul(arena, nptr, base);
        }
    }

    private static long _strtoull(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_strtoull.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _strtoull(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                  final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_strtoull.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long long int} using C's
     * {@code strtoull}.
     * <p>
     * The result is returned as the bits of the {@code unsigned long long}; read it with
     * {@link Long#toUnsignedString(long)} or {@link Long#compareUnsigned(long, long)}. A minus sign negates the value
     * in the unsigned type; e.g. {@code "-1"} converts to {@code ULLONG_MAX}. Out-of-range values are clamped to
     * {@code ULLONG_MAX}, {@code -1L} (all bits set), with {@code errno} set to {@code ERANGE}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoull(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkStrto(nptr, endptr);
        return _strtoull(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long long int} using C's
     * {@code strtoull}, and captures {@code errno} into the specified segment.
     * <p>
     * See {@link #strtoull(MemorySegment, MemorySegment, int)} and
     * {@link #strtoll(MemorySegment, MemorySegment, int, MemorySegment)}; the captured {@code errno} is meaningful only
     * when the result is {@code ULLONG_MAX}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer, or {@code state} is
     *                                  {@link MemorySegment#NULL} or smaller than the capture state layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoull(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireState(state);
        return _strtoull(nptr, endptr, base, state);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long long int} using C's
     * {@code strtoull}, with an {@code endptr} of {@code NULL}.
     * <p>
     * See {@link #strtoull(MemorySegment, MemorySegment, int)}; {@code errno} is not observable here.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoull(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtoull(arena.allocateFrom(nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long long int} using C's
     * {@code strtoull}, with an {@code endptr} of {@code NULL}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtoull(MemorySegment, MemorySegment, int)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoull(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtoull(arena, nptr, base);
        }
    }

    // ------------------------------------------------------------------------------------------------- aligned_alloc

    private static MemorySegment _aligned_alloc(final long alignment, final long size) throws Throwable {
        assert alignment >= 0L && Long.compareUnsigned(alignment, Stddef.MAX_SIZE_T) <= 0;
        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0;
        final var result = (MemorySegment) _F_aligned_alloc.HANDLE.invokeExact(alignment, size);
        assert result.byteSize() == 0; // zero-length, whether or not the result is MemorySegment.NULL
        return result;
    }

    /**
     * Allocates the specified number of bytes, aligned to the specified alignment, using C's {@code aligned_alloc}.
     * <p>
     * The memory is uninitialized, and must be deallocated with {@link #free(MemorySegment)}, or
     * {@link #free_aligned_sized(MemorySegment, long, long)}. The returned segment is zero-length; to access it, use
     * {@link MemorySegment#reinterpret(long)}, or use {@link #aligned_alloc(long, long, Arena)} instead.
     * <p>
     * In C23, an {@code alignment} which is not a valid alignment supported by the implementation makes
     * {@code aligned_alloc} fail, returning {@code NULL}. In C11, that, and a {@code size} which is not a multiple of
     * {@code alignment}, were undefined behaviour; C17 dropped the latter requirement. glibc (2.41), musl, and macOS
     * return {@code NULL} for an alignment which is not a power of two (e.g. {@code 3}), without crashing; an older
     * glibc (e.g. 2.34) allocates memory anyway, which must be freed; and macOS also returns {@code NULL} for an
     * alignment below the size of a pointer, or a {@code size} which is not a multiple of {@code alignment}; so neither
     * is checked here.
     *
     * @param alignment the alignment, in bytes; a power of two, such as {@code 16}.
     * @param size      the number of bytes to allocate.
     * @return a {@linkplain MemorySegment##wrapping-addresses zero-length} segment whose address is the allocated
     *         memory, or {@link MemorySegment#NULL} on failure.
     * @throws IllegalArgumentException if {@code alignment} or {@code size} is negative, or greater than
     *                                  {@link Stddef#MAX_SIZE_T}.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment aligned_alloc(final long alignment, final long size) throws Throwable {
        return _aligned_alloc(Stddef.requireValidSize_t(alignment), Stddef.requireValidSize_t(size));
    }

    /**
     * Allocates the specified number of bytes, aligned to the specified alignment, using C's {@code aligned_alloc}, and
     * returns a segment of {@code size} bytes which is freed, with C's {@code free}, when the specified arena is
     * closed.
     * <p>
     * See {@link #aligned_alloc(long, long)}. The segment must not be passed to {@link #free(MemorySegment)}, nor to
     * {@link #free_aligned_sized(MemorySegment, long, long)}. With {@link Arena#global()}, which is never closed, the
     * memory is never freed.
     *
     * @param alignment the alignment, in bytes; a power of two, such as {@code 16}.
     * @param size      the number of bytes to allocate.
     * @param arena     an arena whose closing frees the memory.
     * @return a segment of {@code size} bytes, associated with {@code arena}; or {@link MemorySegment#NULL} when
     *         {@code aligned_alloc} fails.
     * @throws IllegalArgumentException if {@code alignment} or {@code size} is negative, or greater than
     *                                  {@link Stddef#MAX_SIZE_T}.
     * @throws IllegalStateException    if {@code arena} is already closed; nothing is allocated.
     * @throws WrongThreadException     if {@code arena} is a confined arena owned by another thread; the allocated
     *                                  memory is freed.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment aligned_alloc(final long alignment, final long size, final Arena arena)
            throws Throwable {
        Stddef.requireValidSize_t(alignment);
        Stddef.requireValidSize_t(size);
        requireAlive(arena);
        return own(_aligned_alloc(alignment, size), size, arena);
    }

    // -------------------------------------------------------------------------------- free_sized, free_aligned_sized

    private static void _free_sized(final MemorySegment ptr, final long size) throws Throwable {
        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0;
        _F_free_sized.HANDLE.invokeExact(ptr, size);
    }

    /**
     * Deallocates the specified memory, of the specified size, using C's {@code free_sized}.
     * <p>
     * If {@code ptr} is {@link MemorySegment#NULL}, or was returned by {@code malloc}, {@code calloc}, or
     * {@code realloc} for exactly {@code size} bytes, this is the same as {@link #free(MemorySegment) free(ptr)};
     * otherwise (e.g. a pointer from {@code aligned_alloc}, or another size), the behaviour is undefined in C, and may
     * crash the JVM. {@code free_sized} is new in C23, and missing from many C libraries (e.g. glibc before 2.43, musl,
     * and macOS).
     *
     * @param ptr  a segment whose address was returned by {@link #malloc(long)}, {@link #calloc(long, long)}, or
     *             {@link #realloc(MemorySegment, long)}; or {@link MemorySegment#NULL}.
     * @param size the size requested for {@code ptr}.
     * @throws IllegalArgumentException if {@code size} is negative, or greater than {@link Stddef#MAX_SIZE_T}.
     * @throws UnsatisfiedLinkError     if {@code free_sized} is not in the running C library.
     * @throws Throwable                if the invocation fails.
     */
    public static void free_sized(final MemorySegment ptr, final long size) throws Throwable {
        Objects.requireNonNull(ptr, "ptr is null");
        _free_sized(ptr, Stddef.requireValidSize_t(size));
    }

    private static void _free_aligned_sized(final MemorySegment ptr, final long alignment, final long size)
            throws Throwable {
        assert alignment >= 0L && Long.compareUnsigned(alignment, Stddef.MAX_SIZE_T) <= 0;
        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0;
        _F_free_aligned_sized.HANDLE.invokeExact(ptr, alignment, size);
    }

    /**
     * Deallocates the specified memory, of the specified alignment and size, using C's {@code free_aligned_sized}.
     * <p>
     * If {@code ptr} is {@link MemorySegment#NULL}, or was returned by {@code aligned_alloc} for exactly
     * {@code alignment} and {@code size}, this is the same as {@link #free(MemorySegment) free(ptr)}; otherwise (e.g. a
     * pointer from {@code malloc}), the behaviour is undefined in C, and may crash the JVM. {@code free_aligned_sized}
     * is new in C23, and missing from many C libraries (e.g. glibc before 2.43, musl, and macOS).
     *
     * @param ptr       a segment whose address was returned by {@link #aligned_alloc(long, long)}; or
     *                  {@link MemorySegment#NULL}.
     * @param alignment the alignment requested for {@code ptr}.
     * @param size      the size requested for {@code ptr}.
     * @throws IllegalArgumentException if {@code alignment} or {@code size} is negative, or greater than
     *                                  {@link Stddef#MAX_SIZE_T}.
     * @throws UnsatisfiedLinkError     if {@code free_aligned_sized} is not in the running C library.
     * @throws Throwable                if the invocation fails.
     */
    public static void free_aligned_sized(final MemorySegment ptr, final long alignment, final long size)
            throws Throwable {
        Objects.requireNonNull(ptr, "ptr is null");
        _free_aligned_sized(ptr, Stddef.requireValidSize_t(alignment), Stddef.requireValidSize_t(size));
    }

    // -------------------------------------------------------------------------------------------------- memalignment

    private static long _memalignment(final MemorySegment p) throws Throwable {
        final long result = (long) _F_memalignment.HANDLE.invokeExact(p);
        return result;
    }

    /**
     * Returns the maximum alignment satisfied by the address of the specified pointer using C's {@code memalignment}.
     * <p>
     * {@code memalignment} is new in C23, and missing from many C libraries (e.g. glibc before 2.43, musl, and macOS);
     * where missing, compute it in Java as {@code Long.lowestOneBit(p.address())}.
     *
     * @param p a pointer; any address, or {@link MemorySegment#NULL}.
     * @return the alignment of {@code p}, a power of two; or {@code 0} if {@code p} is {@link MemorySegment#NULL}.
     * @throws UnsatisfiedLinkError if {@code memalignment} is not in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public static long memalignment(final MemorySegment p) throws Throwable {
        Objects.requireNonNull(p, "p is null");
        return _memalignment(p);
    }

    // --------------------------------------------------------------------------------------------------------- abort

    private static void _abort() throws Throwable {
        _F_abort.HANDLE.invokeExact();
    }

    /**
     * Causes abnormal program termination using C's {@code abort}; never returns, unless {@code SIGABRT} is caught by a
     * handler which does not return.
     * <p>
     * The whole JVM process is ended, by {@code raise(SIGABRT)}, at once: no shutdown hook runs, no {@code finally}
     * block of any thread runs, and the JVM may write a fatal error log and a core dump. Whether C's open streams are
     * flushed is implementation-defined.
     *
     * @throws Throwable if the invocation fails.
     */
    public static void abort() throws Throwable {
        _abort();
    }

    // --------------------------------------------------------------------------------------- atexit, at_quick_exit

    /**
     * Returns a C function pointer, of {@code void (*)(void)}, calling the specified runnable, and discarding whatever
     * it throws; the upcall stub is allocated in {@link Arena#global()}, as it may be called at any time until the
     * process ends, and is never freed.
     *
     * @param func      the runnable.
     * @param registrar the name of the function to register the stub with; {@code atexit} or {@code at_quick_exit}.
     * @return an upcall stub calling {@code func}.
     * @throws UnsatisfiedLinkError if {@code registrar} is not in the running C library.
     */
    private static MemorySegment exitHandler(final Runnable func, final String registrar) {
        if (!Handles.available(registrar)) {
            // fail before allocating a stub which would never be freed
            throw new UnsatisfiedLinkError("unresolved symbol: " + registrar);
        }
        return Linker.nativeLinker().upcallStub(
                QuietRunnable.RUN.bindTo(func),
                FunctionDescriptor.ofVoid(),
                Arena.global()
        );
    }

    /**
     * Runs a runnable called back from C at the end of the process, which must not throw.
     */
    private static final class QuietRunnable {

        private static final MethodHandle RUN;

        static {
            try {
                RUN = MethodHandles.lookup().findStatic(
                        QuietRunnable.class, "run", MethodType.methodType(void.class, Runnable.class));
            } catch (final ReflectiveOperationException roe) {
                throw new ExceptionInInitializerError(roe);
            }
        }

        /**
         * Runs the specified runnable; and discards, silently, whatever it throws, as an exception let out of an upcall
         * would crash the JVM, and nothing could be reported reliably at the end of the process.
         *
         * @param runnable the runnable.
         */
        @SuppressWarnings({"java:S1181", "java:S108"})
        private static void run(final Runnable runnable) {
            try {
                runnable.run();
            } catch (final Throwable t) {
                // discarded; see above
            }
        }

        private QuietRunnable() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    private static int _atexit(final MemorySegment func) throws Throwable {
        final int result = (int) _F_atexit.HANDLE.invokeExact(func);
        return result;
    }

    /**
     * Registers the specified C function to be called, without arguments, at normal program termination, using C's
     * {@code atexit}.
     * <p>
     * The functions registered are called by C's {@code exit}, in the reverse order of their registration; not by
     * {@code _Exit}, {@code quick_exit}, or {@code abort}. The JVM itself ends with C's {@code exit} (e.g. after
     * {@link System#exit(int)}), so {@code func} may be called after the JVM has shut down; a pointer to a C function
     * (e.g. found with a {@link java.lang.foreign.SymbolLookup}) is safe, whereas an upcall stub is not; see
     * {@link #atexit(Runnable)}.
     * <p>
     * glibc does not export {@code atexit} from its shared library (it is linked statically into each program, from
     * {@code libc_nonshared.a}); there, this method throws an {@link UnsatisfiedLinkError}.
     *
     * @param func a pointer to a C function {@code void (*)(void)}; must stay valid until the process ends.
     * @return {@code 0} if the registration succeeds; non-zero if it fails.
     * @throws IllegalArgumentException if {@code func} is {@link MemorySegment#NULL}.
     * @throws UnsatisfiedLinkError     if {@code atexit} is not in the running C library, e.g. on glibc.
     * @throws Throwable                if the invocation fails.
     */
    public static int atexit(final MemorySegment func) throws Throwable {
        return _atexit(requireNonNULL(func, "func"));
    }

    /**
     * Registers the specified runnable to be called, through an upcall stub, at normal program termination, using C's
     * {@code atexit}. <em>Dangerous: once registered, ending the JVM in the usual ways crashes it.</em>
     * <p>
     * C calls the functions registered with {@code atexit} from within its {@code exit}, which is called:
     * <ul>
     *   <li>by the JVM itself, at the very end of {@link System#exit(int)}: on the VM thread, after the shutdown hooks
     *   have run, and the JVM has been brought to a halt. The upcall then cannot enter Java, and the JVM crashes (on
     *   macOS with JDK 27: {@code SIGBUS} in the upcall stub, a fatal error log, and exit status {@code 134}, instead
     *   of the status given);</li>
     *   <li>by the {@code java} launcher, when the main thread, and the last non-daemon thread, have ended, after the
     *   JVM has been destroyed. The upcall then cannot attach its thread, and the JVM crashes likewise ({@code "Could
     *   not attach thread for upcall"});</li>
     *   <li>by native code, or by {@link #exit(int)}, on a Java thread, while the JVM is running. Only then does the
     *   runnable run (on that thread, while other Java threads keep running, and before any shutdown hook, none of
     *   which runs at all).</li>
     * </ul>
     * Use this method only in a program which always ends with {@link #exit(int)}; otherwise, use
     * {@link Runtime#addShutdownHook(Thread)}, or register a C function with {@link #atexit(MemorySegment)}.
     * <p>
     * The upcall stub is allocated in {@link Arena#global()}, as it must stay valid until the process ends, and is
     * never freed, even if the registration fails. Whatever {@code func} throws is caught, and discarded silently: an
     * exception let out of an upcall would crash the JVM, and nothing could be reported reliably at that point.
     * <p>
     * glibc does not export {@code atexit} from its shared library; there, this method throws an
     * {@link UnsatisfiedLinkError}, and nothing is registered.
     *
     * @param func the runnable to run at normal program termination.
     * @return {@code 0} if the registration succeeds; non-zero if it fails.
     * @throws UnsatisfiedLinkError if {@code atexit} is not in the running C library, e.g. on glibc.
     * @throws Throwable            if the invocation fails.
     */
    public static int atexit(final Runnable func) throws Throwable {
        Objects.requireNonNull(func, "func is null");
        return _atexit(exitHandler(func, "atexit"));
    }

    private static int _at_quick_exit(final MemorySegment func) throws Throwable {
        final int result = (int) _F_at_quick_exit.HANDLE.invokeExact(func);
        return result;
    }

    /**
     * Registers the specified C function to be called, without arguments, by {@code quick_exit}, using C's
     * {@code at_quick_exit}.
     * <p>
     * The registrations are distinct from those of {@link #atexit(MemorySegment) atexit}; the functions registered are
     * called, in the reverse order of their registration, only by {@link #quick_exit(int) quick_exit}.
     * <p>
     * glibc does not export {@code at_quick_exit} from its shared library (it is linked statically into each program,
     * from {@code libc_nonshared.a}); there, this method throws an {@link UnsatisfiedLinkError}.
     *
     * @param func a pointer to a C function {@code void (*)(void)}; must stay valid until the process ends.
     * @return {@code 0} if the registration succeeds; non-zero if it fails.
     * @throws IllegalArgumentException if {@code func} is {@link MemorySegment#NULL}.
     * @throws UnsatisfiedLinkError     if {@code at_quick_exit} is not in the running C library, e.g. on glibc.
     * @throws Throwable                if the invocation fails.
     */
    public static int at_quick_exit(final MemorySegment func) throws Throwable {
        return _at_quick_exit(requireNonNULL(func, "func"));
    }

    /**
     * Registers the specified runnable to be called, through an upcall stub, by {@code quick_exit}, using C's
     * {@code at_quick_exit}. <em>Use with care.</em>
     * <p>
     * Unlike {@link #atexit(Runnable)}, this is safe as long as {@code quick_exit} is called only on a Java thread: the
     * JVM never calls {@code quick_exit}, so the runnable runs only when native code, or {@link #quick_exit(int)},
     * does, on the calling thread, while the JVM is still running, and other Java threads keep running; no shutdown
     * hook runs. A {@code quick_exit} called by native code on a thread unknown to the JVM gets the thread attached for
     * the upcall.
     * <p>
     * The upcall stub is allocated in {@link Arena#global()}, and is never freed, even if the registration fails.
     * Whatever {@code func} throws is caught, and discarded silently.
     * <p>
     * glibc does not export {@code at_quick_exit} from its shared library; there, this method throws an
     * {@link UnsatisfiedLinkError}.
     *
     * @param func the runnable to run by {@code quick_exit}.
     * @return {@code 0} if the registration succeeds; non-zero if it fails.
     * @throws UnsatisfiedLinkError if {@code at_quick_exit} is not in the running C library, e.g. on glibc.
     * @throws Throwable            if the invocation fails.
     */
    public static int at_quick_exit(final Runnable func) throws Throwable {
        Objects.requireNonNull(func, "func is null");
        return _at_quick_exit(exitHandler(func, "at_quick_exit"));
    }

    // ------------------------------------------------------------------------------------- exit, _Exit, quick_exit

    private static void _exit(final int status) throws Throwable {
        _F_exit.HANDLE.invokeExact(status);
    }

    /**
     * Causes normal program termination using C's {@code exit}; never returns.
     * <p>
     * C calls the functions registered with {@code atexit} (including the JVM's own, and the C++ destructors of its
     * libraries), flushes and closes C's open streams, removes the files of {@code tmpfile}, and ends the process with
     * {@code status}. Unlike {@link System#exit(int)}, the JVM's shutdown hooks do not run, and other Java threads keep
     * running meanwhile; it is undefined behaviour in C to call {@code exit} more than once, or together with
     * {@code quick_exit}.
     *
     * @param status the status; {@code 0} or {@link Macro#EXIT_SUCCESS() EXIT_SUCCESS} for successful termination, or
     *               {@link Macro#EXIT_FAILURE() EXIT_FAILURE} for unsuccessful termination.
     * @throws Throwable if the invocation fails.
     */
    public static void exit(final int status) throws Throwable {
        _exit(status);
    }

    private static void __Exit(final int status) throws Throwable {
        _F__Exit.HANDLE.invokeExact(status);
    }

    /**
     * Causes normal program termination using C's {@code _Exit}, without calling the functions registered with
     * {@code atexit} or {@code at_quick_exit}, or signal handlers; never returns.
     * <p>
     * The process ends at once, like {@link Runtime#halt(int)}: no shutdown hook runs, and whether C's open streams are
     * flushed is implementation-defined (on POSIX, they are not).
     *
     * @param status the status; see {@link #exit(int)}.
     * @throws Throwable if the invocation fails.
     */
    public static void _Exit(final int status) throws Throwable {
        __Exit(status);
    }

    private static void _quick_exit(final int status) throws Throwable {
        _F_quick_exit.HANDLE.invokeExact(status);
    }

    /**
     * Causes normal program termination using C's {@code quick_exit}; never returns.
     * <p>
     * C calls the functions registered with {@code at_quick_exit}, in the reverse order of their registration, and then
     * {@code _Exit(status)}; the functions registered with {@code atexit} are not called, and no shutdown hook runs. It
     * is undefined behaviour in C to call {@code quick_exit} more than once, or together with {@code exit}.
     *
     * @param status the status; see {@link #exit(int)}.
     * @throws Throwable if the invocation fails.
     */
    public static void quick_exit(final int status) throws Throwable {
        _quick_exit(status);
    }

    // -------------------------------------------------------------------------------------------------------- system

    private static int _system(final MemorySegment string) throws Throwable {
        final int result = (int) _F_system.HANDLE.invokeExact(string);
        return result;
    }

    /**
     * Passes the specified command to the host environment's command processor using C's {@code system}; or, with
     * {@link MemorySegment#NULL}, tells whether there is one.
     * <p>
     * On POSIX, the command is run with {@code /bin/sh -c}, and the calling thread waits for it; the result is a wait
     * status, as of {@code waitpid}: e.g. {@code 0} for {@code "true"}, and {@code 3 << 8} for {@code "exit 3"}. The
     * command inherits the process's standard streams, and environment (as seen by
     * {@link #getenv(MemorySegment) getenv}). Consider {@link ProcessBuilder} instead.
     *
     * @param string a segment holding the null-terminated command; or {@link MemorySegment#NULL}.
     * @return with {@link MemorySegment#NULL}, non-zero if, and only if, a command processor is available; otherwise,
     *         an implementation-defined value, e.g. the wait status of the command, or {@code -1} if it could not be
     *         run.
     * @throws IllegalArgumentException if {@code string} has no null character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int system(final MemorySegment string) throws Throwable {
        if (!Objects.requireNonNull(string, "string is null").equals(MemorySegment.NULL)) {
            requireString(string, "string");
        }
        return _system(string);
    }

    /**
     * Passes the specified command to the host environment's command processor using C's {@code system}.
     * <p>
     * See {@link #system(MemorySegment)}.
     *
     * @param arena  an arena for allocating the native copy of {@code string}.
     * @param string the command; encoded as UTF-8.
     * @return an implementation-defined value; e.g. the wait status of the command, or {@code -1} if it could not be
     *         run.
     * @throws Throwable if the invocation fails.
     */
    public static int system(final Arena arena, final String string) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(string, "string is null");
        return _system(arena.allocateFrom(string));
    }

    /**
     * Passes the specified command to the host environment's command processor using C's {@code system}.
     * <p>
     * The command is copied into a temporary arena, freed before this method returns. See
     * {@link #system(MemorySegment)}.
     *
     * @param string the command; encoded as UTF-8.
     * @return an implementation-defined value; e.g. the wait status of the command, or {@code -1} if it could not be
     *         run.
     * @throws Throwable if the invocation fails.
     */
    public static int system(final String string) throws Throwable {
        Objects.requireNonNull(string, "string is null");
        try (var arena = Arena.ofConfined()) {
            return system(arena, string);
        }
    }

    // ------------------------------------------------------------------------------------------------------- bsearch

    private static MemorySegment _bsearch(final MemorySegment key, final MemorySegment base, final long nmemb,
                                          final long size, final MemorySegment compar)
            throws Throwable {
        assert nmemb >= 0L && Long.compareUnsigned(nmemb, Stddef.MAX_SIZE_T) <= 0; // see Stddef#requireValidSize_t
        assert size >= 0L && Long.compareUnsigned(size, Stddef.MAX_SIZE_T) <= 0;
        final var result = (MemorySegment) _F_bsearch.HANDLE.invokeExact(key, base, nmemb, size, compar);
        return result;
    }

    /**
     * Searches the specified sorted array, of {@code nmemb} elements of {@code size} bytes each, for an element
     * matching the specified key, with the specified C comparison function, using C's {@code bsearch}.
     * <p>
     * {@code compar} is called with {@code key} first, and a pointer to an element second; and must return a negative
     * integer, zero, or a positive integer if the key is less than, matches, or is greater than the element. The array
     * must be sorted accordingly.
     *
     * @param key    the key; not necessarily of the type of the elements.
     * @param base   the array; at least {@code nmemb * size} bytes.
     * @param nmemb  the number of elements.
     * @param size   the size of each element, in bytes.
     * @param compar a pointer to a C function {@code int (*)(const void *, const void *)}, e.g. an upcall stub; must
     *               not be {@link MemorySegment#NULL}.
     * @return a zero-length segment whose address is that of a matching element (which one, if several match, is
     *         unspecified); or {@link MemorySegment#NULL} if none. The index of the element is
     *         {@code (result.address() - base.address()) / size}.
     * @throws IllegalArgumentException if {@code key}, {@code base}, or {@code compar} is {@link MemorySegment#NULL},
     *                                  {@code nmemb} or {@code size} is not a valid {@code size_t}, or {@code base} is
     *                                  smaller than {@code nmemb * size} bytes.
     * @throws Throwable                if the invocation fails.
     * @see #bsearch(MemorySegment, MemorySegment, long, long, Comparator)
     */
    public static MemorySegment bsearch(final MemorySegment key, final MemorySegment base, final long nmemb,
                                        final long size, final MemorySegment compar)
            throws Throwable {
        requireNonNULL(key, "key");
        checkArray(base, nmemb, size);
        return _bsearch(key, base, nmemb, size, requireNonNULL(compar, "compar"));
    }

    /**
     * Searches the specified sorted array, of {@code nmemb} elements of {@code size} bytes each, for an element
     * matching the specified key, with the specified comparator, using C's {@code bsearch}.
     * <p>
     * The comparator is called back from C, through an upcall stub, with {@code key} itself first, and a segment of
     * {@code size} bytes, pointing into {@code base}, second; and must return a negative integer, zero, or a positive
     * integer if the key is less than, matches, or is greater than the element. The array must be sorted accordingly.
     * An exception thrown by the comparator would terminate the JVM, were it let out of the upcall; instead, the first
     * one is caught, every later comparison returns {@code 0}, and it is rethrown once {@code bsearch} returns.
     *
     * @param key    the key; not necessarily of the type of the elements.
     * @param base   the array; at least {@code nmemb * size} bytes.
     * @param nmemb  the number of elements.
     * @param size   the size of each element, in bytes.
     * @param compar the comparator; of {@code key} and an element.
     * @return a zero-length segment whose address is that of a matching element (which one, if several match, is
     *         unspecified); or {@link MemorySegment#NULL} if none. The index of the element is
     *         {@code (result.address() - base.address()) / size}.
     * @throws IllegalArgumentException if {@code key} or {@code base} is {@link MemorySegment#NULL}, {@code nmemb} or
     *                                  {@code size} is not a valid {@code size_t}, or {@code base} is smaller than
     *                                  {@code nmemb * size} bytes.
     * @throws Throwable                if the invocation fails, or what {@code compar} threw.
     */
    public static MemorySegment bsearch(final MemorySegment key, final MemorySegment base, final long nmemb,
                                        final long size, final Comparator<? super MemorySegment> compar)
            throws Throwable {
        Objects.requireNonNull(compar, "compar is null");
        requireNonNULL(key, "key");
        checkArray(base, nmemb, size);
        final var guarded = new GuardedComparator(compar, key);
        final var element = ValueLayout.ADDRESS.withTargetLayout(
                MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE));
        final MemorySegment result;
        try (var arena = Arena.ofConfined()) {
            final var stub = Linker.nativeLinker().upcallStub(
                    GuardedComparator.COMPARE.bindTo(guarded),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, element),
                    arena
            );
            result = _bsearch(key, base, nmemb, size, stub);
        }
        guarded.rethrowIfFailed();
        return result;
    }

    // ------------------------------------------------------------------------------------------------- labs, llabs

    private static long _labs(final long j) throws Throwable {
        final long result = (long) _F_labs.HANDLE.invokeExact(j);
        return result;
    }

    /**
     * Returns the absolute value of the specified {@code long int} using C's {@code labs}.
     * <p>
     * As in C, the absolute value of {@code LONG_MIN} cannot be represented, and the result is undefined; on common
     * platforms, {@code LONG_MIN} itself is returned.
     *
     * @param j the integer; in the range of C's {@code long}.
     * @return the absolute value of {@code j}.
     * @throws IllegalArgumentException if {@code j} does not fit in C's {@code long}; e.g. with a 4-byte {@code long}.
     * @throws Throwable                if the invocation fails.
     */
    public static long labs(final long j) throws Throwable {
        return _labs(Handles.requireValidLong(j, "j"));
    }

    private static long _llabs(final long j) throws Throwable {
        final long result = (long) _F_llabs.HANDLE.invokeExact(j);
        return result;
    }

    /**
     * Returns the absolute value of the specified {@code long long int} using C's {@code llabs}.
     * <p>
     * As in C, the absolute value of {@link Long#MIN_VALUE} ({@code LLONG_MIN}) cannot be represented, and the result
     * is undefined; on common platforms, {@code LLONG_MIN} itself is returned, as {@link Math#abs(long)} does.
     *
     * @param j the integer.
     * @return the absolute value of {@code j}.
     * @throws Throwable if the invocation fails.
     */
    public static long llabs(final long j) throws Throwable {
        return _llabs(j);
    }

    // ------------------------------------------------------------------------------------------ div, ldiv, lldiv

    /**
     * The result of {@code div}; C's {@code div_t}, as a value.
     * <p>
     * C returns the structure by value; as it holds no pointer, it is copied into this record, which needs no arena,
     * and whose members are named rather than placed, as C allows them in either order.
     *
     * @param quot the quotient.
     * @param rem  the remainder.
     * @see Stdlib#div(int, int)
     * @see Stdlib#div_t()
     */
    public record div_t(int quot, int rem) {

    }

    /**
     * The result of {@code ldiv}; C's {@code ldiv_t}, as a value. See {@link div_t}.
     *
     * @param quot the quotient; in the range of C's {@code long}.
     * @param rem  the remainder; in the range of C's {@code long}.
     * @see Stdlib#ldiv(long, long)
     * @see Stdlib#ldiv_t()
     */
    public record ldiv_t(long quot, long rem) {

    }

    /**
     * The result of {@code lldiv}; C's {@code lldiv_t}, as a value. See {@link div_t}.
     *
     * @param quot the quotient.
     * @param rem  the remainder.
     * @see Stdlib#lldiv(long, long)
     * @see Stdlib#lldiv_t()
     */
    public record lldiv_t(long quot, long rem) {

    }

    /**
     * Returns the layout of {@code div_t}; a structure of the {@code int} members {@code quot} and {@code rem}.
     * <p>
     * C allows the members in either order; they are {@code quot}, then {@code rem}, of 8 bytes in all, on glibc, musl,
     * and macOS, as measured with {@code offsetof}.
     *
     * @return the layout of {@code div_t}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static StructLayout div_t() {
        _Values.require("div_t");
        return _F_div.LAYOUT;
    }

    /**
     * Returns the layout of {@code ldiv_t}; a structure of the {@code long int} members {@code quot} and {@code rem}.
     * <p>
     * See {@link #div_t()}; 16 bytes in all on 64-bit glibc, musl, and macOS.
     *
     * @return the layout of {@code ldiv_t}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static StructLayout ldiv_t() {
        _Values.require("ldiv_t");
        return _F_ldiv.LAYOUT;
    }

    /**
     * Returns the layout of {@code lldiv_t}; a structure of the {@code long long int} members {@code quot} and
     * {@code rem}.
     * <p>
     * See {@link #div_t()}; 16 bytes in all on glibc, musl, and macOS.
     *
     * @return the layout of {@code lldiv_t}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static StructLayout lldiv_t() {
        _Values.require("lldiv_t");
        return _F_lldiv.LAYOUT;
    }

    /**
     * Reads the specified integer member of the specified structure.
     *
     * @param struct the structure.
     * @param layout the layout of {@code struct}.
     * @param name   the name of the member, of an {@code int} or {@code long} carrier.
     * @return the value of the member, as a {@code long}.
     */
    private static long member(final MemorySegment struct, final StructLayout layout, final String name) {
        final var path = MemoryLayout.PathElement.groupElement(name);
        final long offset = layout.byteOffset(path);
        return switch (layout.select(path)) {
            case ValueLayout.OfInt i -> struct.get(i, offset);
            case ValueLayout.OfLong l -> struct.get(l, offset);
            default -> throw new AssertionError("unexpected layout of " + name + ": " + layout);
        };
    }

    /**
     * Checks the operands of {@code div}, {@code ldiv}, and {@code lldiv}.
     *
     * @param numer the numerator.
     * @param denom the denominator.
     * @param min   the minimum value of the type of the operands.
     */
    private static void checkDiv(final long numer, final long denom, final long min) {
        if (denom == 0L) {
            throw new IllegalArgumentException("denom is 0");
        }
        if (numer == min && denom == -1L) {
            throw new IllegalArgumentException("numer(" + numer + ") / denom(" + denom + ") overflows");
        }
    }

    private static div_t _div(final int numer, final int denom) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var result = (MemorySegment) _F_div.HANDLE.invokeExact((SegmentAllocator) arena, numer, denom);
            return new div_t((int) member(result, _F_div.LAYOUT, "quot"), (int) member(result, _F_div.LAYOUT, "rem"));
        }
    }

    /**
     * Computes the quotient and the remainder of the specified division, in a single operation, using C's {@code div}.
     * <p>
     * The quotient is truncated toward zero, and {@code quot * denom + rem == numer}; as with Java's {@code /} and
     * {@code %}, unlike {@link Math#floorDiv(int, int)}.
     *
     * @param numer the numerator.
     * @param denom the denominator.
     * @return the quotient and the remainder.
     * @throws IllegalArgumentException      if {@code denom} is {@code 0}, or the quotient cannot be represented
     *                                       ({@code INT_MIN / -1}); undefined behaviour in C, which may crash the JVM.
     * @throws UnsupportedOperationException if the layout of {@code div_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static div_t div(final int numer, final int denom) throws Throwable {
        checkDiv(numer, denom, Integer.MIN_VALUE);
        _Values.require("div_t");
        return _div(numer, denom);
    }

    private static ldiv_t _ldiv(final long numer, final long denom) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var result = (MemorySegment) _F_ldiv.HANDLE.invokeExact((SegmentAllocator) arena, numer, denom);
            return new ldiv_t(member(result, _F_ldiv.LAYOUT, "quot"), member(result, _F_ldiv.LAYOUT, "rem"));
        }
    }

    /**
     * Computes the quotient and the remainder of the specified division, in a single operation, using C's
     * {@code ldiv}.
     * <p>
     * See {@link #div(int, int)}.
     *
     * @param numer the numerator; in the range of C's {@code long}.
     * @param denom the denominator; in the range of C's {@code long}.
     * @return the quotient and the remainder.
     * @throws IllegalArgumentException      if {@code numer} or {@code denom} does not fit in C's {@code long},
     *                                       {@code denom} is {@code 0}, or the quotient cannot be represented
     *                                       ({@code LONG_MIN / -1}); undefined behaviour in C, which may crash the
     *                                       JVM.
     * @throws UnsupportedOperationException if the layout of {@code ldiv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static ldiv_t ldiv(final long numer, final long denom) throws Throwable {
        Handles.requireValidLong(numer, "numer");
        Handles.requireValidLong(denom, "denom");
        checkDiv(numer, denom, Handles.C_LONG.byteSize() == Long.BYTES ? Long.MIN_VALUE : Integer.MIN_VALUE);
        _Values.require("ldiv_t");
        return _ldiv(numer, denom);
    }

    private static lldiv_t _lldiv(final long numer, final long denom) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var result = (MemorySegment) _F_lldiv.HANDLE.invokeExact((SegmentAllocator) arena, numer, denom);
            return new lldiv_t(member(result, _F_lldiv.LAYOUT, "quot"), member(result, _F_lldiv.LAYOUT, "rem"));
        }
    }

    /**
     * Computes the quotient and the remainder of the specified division, in a single operation, using C's
     * {@code lldiv}.
     * <p>
     * See {@link #div(int, int)}.
     *
     * @param numer the numerator.
     * @param denom the denominator.
     * @return the quotient and the remainder.
     * @throws IllegalArgumentException      if {@code denom} is {@code 0}, or the quotient cannot be represented
     *                                       ({@code LLONG_MIN / -1}); undefined behaviour in C, which may crash the
     *                                       JVM.
     * @throws UnsupportedOperationException if the layout of {@code lldiv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static lldiv_t lldiv(final long numer, final long denom) throws Throwable {
        checkDiv(numer, denom, Long.MIN_VALUE);
        _Values.require("lldiv_t");
        return _lldiv(numer, denom);
    }

    // -------------------------------------------------------------------------------------- mblen, mbtowc, wctomb

    /**
     * Checks the {@code s} of {@code mblen} and {@code mbtowc}, of which C inspects at most {@code n} bytes, and never
     * past a null character, as a null byte is never part of another multibyte character.
     *
     * @param s the multibyte character; or {@link MemorySegment#NULL}.
     * @param n the maximum number of bytes to inspect; checked with {@link Stddef#requireValidSize_t(long)}.
     * @throws IllegalArgumentException if {@code s} is smaller than {@code n} bytes, and has no null character within
     *                                  its bounds.
     */
    private static void checkMultibyte(final MemorySegment s, final long n) {
        if (Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            return;
        }
        if (s.byteSize() < n && !terminated(s)) {
            throw new IllegalArgumentException(
                    "s has " + s.byteSize() + " byte(s), less than n(" + n + "), and no null character");
        }
    }

    private static int _mblen(final MemorySegment s, final long n) throws Throwable {
        final int result = (int) _F_mblen.HANDLE.invokeExact(s, n);
        return result;
    }

    /**
     * Returns the number of bytes of the multibyte character at the specified pointer using C's {@code mblen}.
     * <p>
     * The encoding is that of the current C locale ({@code LC_CTYPE}); in the {@code "C"} locale, each byte is a
     * character. Except that the conversion state of {@code mbtowc} is not affected, this is the same as
     * {@code mbtowc(NULL, s, n)}.
     *
     * @param s the multibyte character, of which at most {@code n} bytes are inspected; or {@link MemorySegment#NULL}
     *          to tell whether the encoding is state-dependent.
     * @param n the maximum number of bytes to inspect; e.g. {@link Macro#MB_CUR_MAX() MB_CUR_MAX}.
     * @return with {@link MemorySegment#NULL}, non-zero if, and only if, the encoding is state-dependent; otherwise,
     *         {@code 0} if {@code s} points to the null character, the number of bytes of the multibyte character if
     *         the next {@code n} or fewer bytes form a valid one, or {@code -1} if they do not.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, or {@code s} is smaller than
     *                                  {@code n} bytes and has no null character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int mblen(final MemorySegment s, final long n) throws Throwable {
        Stddef.requireValidSize_t(n);
        checkMultibyte(s, n);
        return _mblen(s, n);
    }

    /**
     * Returns the number of bytes of the multibyte character at the start of the specified string using C's
     * {@code mblen}.
     * <p>
     * The string is passed as UTF-8, but C reads it in the encoding of the current C locale ({@code LC_CTYPE}). See
     * {@link #mblen(MemorySegment, long)}.
     *
     * @param arena an arena for allocating the native copy of {@code s}.
     * @param s     the string; encoded as UTF-8.
     * @param n     the maximum number of bytes to inspect; e.g. {@link Macro#MB_CUR_MAX() MB_CUR_MAX}.
     * @return {@code 0} if {@code s} is empty; the number of bytes of the first multibyte character if the next
     *         {@code n} or fewer bytes form a valid one; or {@code -1} if they do not.
     * @throws Throwable if the invocation fails.
     */
    public static int mblen(final Arena arena, final String s, final long n) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        return _mblen(arena.allocateFrom(s), n);
    }

    /**
     * Returns the number of bytes of the multibyte character at the start of the specified string using C's
     * {@code mblen}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #mblen(Arena, String, long)}.
     *
     * @param s the string; encoded as UTF-8.
     * @param n the maximum number of bytes to inspect; e.g. {@link Macro#MB_CUR_MAX() MB_CUR_MAX}.
     * @return {@code 0} if {@code s} is empty; the number of bytes of the first multibyte character if the next
     *         {@code n} or fewer bytes form a valid one; or {@code -1} if they do not.
     * @throws Throwable if the invocation fails.
     */
    public static int mblen(final String s, final long n) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return mblen(arena, s, n);
        }
    }

    private static int _mbtowc(final MemorySegment pwc, final MemorySegment s, final long n) throws Throwable {
        final int result = (int) _F_mbtowc.HANDLE.invokeExact(pwc, s, n);
        return result;
    }

    /**
     * Converts the multibyte character at the specified pointer to a wide character using C's {@code mbtowc}.
     * <p>
     * The encoding is that of the current C locale ({@code LC_CTYPE}). {@code mbtowc} keeps an internal conversion
     * state, for state-dependent encodings, which is reset by a call with {@code s} of {@link MemorySegment#NULL}; it
     * is not required to avoid data races.
     *
     * @param pwc a segment of at least {@code sizeof(wchar_t)} bytes ({@link Handles#WCHAR_T}) to store the wide
     *            character into; or {@link MemorySegment#NULL}.
     * @param s   the multibyte character, of which at most {@code n} bytes are inspected; or {@link MemorySegment#NULL}
     *            to reset the conversion state, and tell whether the encoding is state-dependent.
     * @param n   the maximum number of bytes to inspect; e.g. {@link Macro#MB_CUR_MAX() MB_CUR_MAX}.
     * @return with {@code s} of {@link MemorySegment#NULL}, non-zero if, and only if, the encoding is state-dependent;
     *         otherwise, {@code 0} if {@code s} points to the null character, the number of bytes converted if the next
     *         {@code n} or fewer bytes form a valid multibyte character, or {@code -1} if they do not. Never greater
     *         than {@code n} or {@code MB_CUR_MAX}.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, {@code pwc} is smaller than a
     *                                  {@code wchar_t}, or {@code s} is smaller than {@code n} bytes and has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int mbtowc(final MemorySegment pwc, final MemorySegment s, final long n) throws Throwable {
        Stddef.requireValidSize_t(n);
        if (!Objects.requireNonNull(pwc, "pwc is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(pwc, Handles.WCHAR_T.byteSize(), "pwc");
        }
        checkMultibyte(s, n);
        return _mbtowc(pwc, s, n);
    }

    /**
     * Returns the value of {@code MB_LEN_MAX}, of {@code <limits.h>}; the maximum number of bytes in a multibyte
     * character, for any supported locale.
     *
     * @return the value of {@code MB_LEN_MAX}; {@code 16} on glibc, {@code 4} on musl, {@code 6} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    static int MB_LEN_MAX() {
        return _Values.require("MB_LEN_MAX").mbLenMax;
    }

    /**
     * Checks that the specified value fits in C's {@code wchar_t}; always true with a 4-byte {@code wchar_t}.
     *
     * @param value the value to check.
     * @param name  the name of the parameter, for messages.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code value} does not fit in a 2-byte, unsigned, {@code wchar_t}.
     */
    private static int requireValidWchar_t(final int value, final String name) {
        if (Handles.WCHAR_T.byteSize() < Integer.BYTES && (value & ~0xFFFF) != 0) {
            throw new IllegalArgumentException(name + "(" + value + ") does not fit in a 2-byte wchar_t");
        }
        return value;
    }

    private static int _wctomb(final MemorySegment s, final int wc) throws Throwable {
        final int result = (int) _F_wctomb.HANDLE.invokeExact(s, wc);
        return result;
    }

    /**
     * Converts the specified wide character to a multibyte character, stored into the specified array, using C's
     * {@code wctomb}.
     * <p>
     * The encoding is that of the current C locale ({@code LC_CTYPE}). C stores at most {@code MB_CUR_MAX} bytes; as
     * {@code MB_CUR_MAX} changes with the locale, possibly from another thread, {@code s} must be at least
     * {@code MB_LEN_MAX} bytes ({@code 16} on glibc, {@code 4} on musl, {@code 6} on macOS), which no locale exceeds.
     * No null character is stored after the multibyte character, unless {@code wc} is the null wide character.
     * {@code wctomb} keeps an internal conversion state, for state-dependent encodings, which is reset by a call with
     * {@code s} of {@link MemorySegment#NULL}; it is not required to avoid data races.
     *
     * @param s  the array to store the multibyte character into; at least {@code MB_LEN_MAX} bytes. Or
     *           {@link MemorySegment#NULL} to reset the conversion state, and tell whether the encoding is
     *           state-dependent.
     * @param wc the wide character; e.g. a Unicode code point, in a UTF-8 locale on glibc, musl, and macOS.
     * @return with {@code s} of {@link MemorySegment#NULL}, non-zero if, and only if, the encoding is state-dependent;
     *         otherwise, the number of bytes stored, or {@code -1} if {@code wc} is not a valid character in the
     *         encoding.
     * @throws IllegalArgumentException      if {@code s} is smaller than {@code MB_LEN_MAX} bytes, or {@code wc} does
     *                                       not fit in C's {@code wchar_t}.
     * @throws UnsupportedOperationException if {@code MB_LEN_MAX} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int wctomb(final MemorySegment s, final int wc) throws Throwable {
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(s, MB_LEN_MAX(), "s");
        }
        return _wctomb(s, requireValidWchar_t(wc, "wc"));
    }

    /**
     * Converts the specified wide character to a multibyte character using C's {@code wctomb}, and returns it as a
     * string.
     * <p>
     * The array to store into is allocated in {@code arena}, of {@code MB_LEN_MAX + 1} zeroed bytes, so that the stored
     * multibyte character is null-terminated. The bytes are in the encoding of the current C locale ({@code LC_CTYPE}),
     * but are decoded as UTF-8. See {@link #wctomb(MemorySegment, int)}.
     *
     * @param arena an arena for allocating the array to store the multibyte character into.
     * @param wc    the wide character; e.g. a Unicode code point, in a UTF-8 locale on glibc, musl, and macOS.
     * @return the multibyte character, decoded as UTF-8 (empty for the null wide character); or {@code null} if
     *         {@code wc} is not a valid character in the encoding.
     * @throws UnsupportedOperationException if {@code MB_LEN_MAX} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String wctomb(final Arena arena, final int wc) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        final var s = arena.allocate(MB_LEN_MAX() + 1L);
        if (_wctomb(s, wc) == -1) {
            return null;
        }
        return s.getString(0L);
    }

    /**
     * Converts the specified wide character to a multibyte character using C's {@code wctomb}, and returns it as a
     * string.
     * <p>
     * The array is allocated in a temporary arena, freed before this method returns. See {@link #wctomb(Arena, int)}.
     *
     * @param wc the wide character; e.g. a Unicode code point, in a UTF-8 locale on glibc, musl, and macOS.
     * @return the multibyte character, decoded as UTF-8 (empty for the null wide character); or {@code null} if
     *         {@code wc} is not a valid character in the encoding.
     * @throws UnsupportedOperationException if {@code MB_LEN_MAX} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String wctomb(final int wc) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            return wctomb(arena, wc);
        }
    }

    // ------------------------------------------------------------------------------------------ mbstowcs, wcstombs

    private static long _mbstowcs(final MemorySegment pwcs, final MemorySegment s, final long n) throws Throwable {
        final long result = (long) _F_mbstowcs.HANDLE.invokeExact(pwcs, s, n);
        return result;
    }

    /**
     * Checks the {@code pwcs} and {@code n} of {@code mbstowcs}.
     *
     * @param pwcs the array of wide characters, or {@link MemorySegment#NULL}.
     * @param n    the maximum number of wide characters to store.
     */
    private static void checkMbstowcs(final MemorySegment pwcs, final long n) {
        Stddef.requireValidSize_t(n);
        if (!Objects.requireNonNull(pwcs, "pwcs is null").equals(MemorySegment.NULL)) {
            final long bytes;
            try {
                bytes = Math.multiplyExact(n, Handles.WCHAR_T.byteSize());
            } catch (final ArithmeticException ae) {
                throw new IllegalArgumentException("n(" + n + ") * sizeof(wchar_t) overflows", ae);
            }
            requireWritableBytes(pwcs, bytes, "pwcs");
        }
    }

    /**
     * Converts the specified multibyte string to a wide string using C's {@code mbstowcs}.
     * <p>
     * The encoding is that of the current C locale ({@code LC_CTYPE}); at most {@code n} wide characters are stored,
     * including the terminating null wide character, if there is room for it.
     *
     * @param pwcs the array to store the wide characters into, of at least {@code n} elements of {@code wchar_t}
     *             ({@link Handles#WCHAR_T}); or {@link MemorySegment#NULL} to only count them (an extension of POSIX,
     *             supported by glibc, musl, and macOS; not of C).
     * @param s    a segment holding the null-terminated multibyte string.
     * @param n    the maximum number of wide characters to store.
     * @return the number of wide characters stored (or, with {@code pwcs} of {@link MemorySegment#NULL}, required), not
     *         counting the terminating null wide character; or {@link Stddef#MAX_SIZE_T} ({@code (size_t)-1}) if an
     *         invalid multibyte character is met. The wide string is not null-terminated if the result is {@code n}.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, {@code pwcs} is smaller than
     *                                  {@code n} wide characters, or {@code s} is {@link MemorySegment#NULL} or has no
     *                                  null character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long mbstowcs(final MemorySegment pwcs, final MemorySegment s, final long n) throws Throwable {
        checkMbstowcs(pwcs, n);
        return _mbstowcs(pwcs, requireString(s, "s"), n);
    }

    /**
     * Converts the specified multibyte string to a wide string using C's {@code mbstowcs}, and returns it as a string.
     * <p>
     * {@code mbstowcs} is called twice: with a {@code pwcs} of {@code NULL}, to count the wide characters (an extension
     * of POSIX, supported by glibc, musl, and macOS; not of C), and then with an array of that many wide characters
     * plus one, allocated in {@code arena}. The string is passed as UTF-8, but C reads it in the encoding of the
     * current C locale ({@code LC_CTYPE}). The wide string is read with {@link Wchar#getString(MemorySegment)}. See
     * {@link #mbstowcs(MemorySegment, MemorySegment, long)}.
     *
     * @param arena an arena for allocating the native copy of {@code s}, and the array of wide characters.
     * @param s     the multibyte string; encoded as UTF-8.
     * @return the wide string, decoded as by {@link Wchar#getString(MemorySegment)}; or {@code null} if an invalid
     *         multibyte character is met.
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String mbstowcs(final Arena arena, final String s) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        final var source = arena.allocateFrom(s);
        final long length = _mbstowcs(MemorySegment.NULL, source, 0L);
        if (length == -1L) { // (size_t)-1
            return null;
        }
        final var pwcs = arena.allocate(Handles.WCHAR_T, length + 1L);
        _mbstowcs(pwcs, source, length + 1L);
        return Wchar.getString(pwcs);
    }

    /**
     * Converts the specified multibyte string to a wide string using C's {@code mbstowcs}, and returns it as a string.
     * <p>
     * The string and the array are allocated in a temporary arena, freed before this method returns. See
     * {@link #mbstowcs(Arena, String)}.
     *
     * @param s the multibyte string; encoded as UTF-8.
     * @return the wide string, decoded as by {@link Wchar#getString(MemorySegment)}; or {@code null} if an invalid
     *         multibyte character is met.
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String mbstowcs(final String s) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return mbstowcs(arena, s);
        }
    }

    private static long _wcstombs(final MemorySegment s, final MemorySegment pwcs, final long n) throws Throwable {
        final long result = (long) _F_wcstombs.HANDLE.invokeExact(s, pwcs, n);
        return result;
    }

    /**
     * Checks that the specified segment holds a wide string, terminated by a null wide character within its bounds.
     *
     * @param pwcs the segment to check.
     * @param name the name of the parameter, for messages.
     * @return the {@code pwcs}.
     */
    private static MemorySegment requireWideString(final MemorySegment pwcs, final String name) {
        final long size = requireNonNULL(pwcs, name).byteSize();
        final long width = Handles.WCHAR_T.byteSize();
        for (long offset = 0L; offset + width <= size; offset += width) {
            if (pwcs.asSlice(offset, width).mismatch(ZERO_WCHAR_T.asSlice(0L, width)) == -1L) {
                return pwcs;
            }
        }
        throw new IllegalArgumentException(name + " has no null wide character within its " + size + " byte(s)");
    }

    /**
     * A null wide character, to compare with.
     */
    private static final MemorySegment ZERO_WCHAR_T = MemorySegment.ofArray(new byte[Long.BYTES]);

    /**
     * Converts the specified wide string to a multibyte string using C's {@code wcstombs}.
     * <p>
     * The encoding is that of the current C locale ({@code LC_CTYPE}); at most {@code n} bytes are stored, including
     * the terminating null character, if there is room for it; a multibyte character which would not fit is not
     * stored.
     *
     * @param s    the array to store the multibyte characters into, of at least {@code n} bytes; or
     *             {@link MemorySegment#NULL} to only count them (an extension of POSIX, supported by glibc, musl, and
     *             macOS; not of C).
     * @param pwcs a segment holding the wide string, of {@code wchar_t} ({@link Handles#WCHAR_T}) elements, terminated
     *             by a null wide character.
     * @param n    the maximum number of bytes to store.
     * @return the number of bytes stored (or, with {@code s} of {@link MemorySegment#NULL}, required), not counting the
     *         terminating null character; or {@link Stddef#MAX_SIZE_T} ({@code (size_t)-1}) if a wide character which
     *         is not a valid multibyte character is met. The string is not null-terminated if the result is {@code n}.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, {@code s} is smaller than {@code n}
     *                                  bytes, or {@code pwcs} is {@link MemorySegment#NULL} or has no null wide
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstombs(final MemorySegment s, final MemorySegment pwcs, final long n) throws Throwable {
        Stddef.requireValidSize_t(n);
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(s, n, "s");
        }
        return _wcstombs(s, requireWideString(pwcs, "pwcs"), n);
    }

    /**
     * Converts the specified wide string to a multibyte string using C's {@code wcstombs}, and returns it as a string.
     * <p>
     * The wide string is allocated with {@link Wchar#allocateFrom(Arena, String)}. {@code wcstombs} is called twice:
     * with a {@code s} of {@code NULL}, to count the bytes (an extension of POSIX, supported by glibc, musl, and macOS;
     * not of C), and then with an array of that many bytes plus one, allocated in {@code arena}. The bytes are in the
     * encoding of the current C locale ({@code LC_CTYPE}), but are decoded as UTF-8. See
     * {@link #wcstombs(MemorySegment, MemorySegment, long)}.
     *
     * @param arena an arena for allocating the native copy of {@code pwcs}, and the array of bytes.
     * @param pwcs  the wide string; encoded as by {@link Wchar#allocateFrom(Arena, String)}.
     * @return the multibyte string, decoded as UTF-8; or {@code null} if a wide character which is not a valid
     *         multibyte character is met.
     * @throws IllegalArgumentException      if {@code pwcs} contains a null character (by
     *                                       {@link Wchar#allocateFrom(Arena, String)}).
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String wcstombs(final Arena arena, final String pwcs) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(pwcs, "pwcs is null");
        final var source = Wchar.allocateFrom(arena, pwcs);
        final long length = _wcstombs(MemorySegment.NULL, source, 0L);
        if (length == -1L) { // (size_t)-1
            return null;
        }
        final var s = arena.allocate(length + 1L);
        _wcstombs(s, source, s.byteSize());
        return s.getString(0L);
    }

    /**
     * Converts the specified wide string to a multibyte string using C's {@code wcstombs}, and returns it as a string.
     * <p>
     * The wide string and the array are allocated in a temporary arena, freed before this method returns. See
     * {@link #wcstombs(Arena, String)}.
     *
     * @param pwcs the wide string; encoded as by {@link Wchar#allocateFrom(Arena, String)}.
     * @return the multibyte string, decoded as UTF-8; or {@code null} if a wide character which is not a valid
     *         multibyte character is met.
     * @throws IllegalArgumentException      if {@code pwcs} contains a null character (by
     *                                       {@link Wchar#allocateFrom(Arena, String)}).
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String wcstombs(final String pwcs) throws Throwable {
        Objects.requireNonNull(pwcs, "pwcs is null");
        try (var arena = Arena.ofConfined()) {
            return wcstombs(arena, pwcs);
        }
    }

    private Stdlib() {
        throw new AssertionError("instantiation is not allowed");
    }
}
