package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Comparator;
import java.util.Objects;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireNonNULL;
import static com.github.jinahya.ffmc.internal.Segments.requireString;

/**
 * Functions from {@code <stdlib.h>}.
 */
public final class Stdlib {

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
     *         href="https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/lang/foreign/Linker.html#by-ref">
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

    private static MemorySegment _getenv(final MemorySegment name) throws Throwable {
        return (MemorySegment) _F_getenv.HANDLE.invokeExact(name);
    }

    /**
     * Searches the environment for the specified name using C's {@code getenv}.
     *
     * @param name a segment holding the null-terminated name.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the value; or
     *         {@link MemorySegment#NULL} if not found. The value must not be modified, and may be overwritten by a
     *         later call.
     * @throws IllegalArgumentException if {@code name} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static MemorySegment getenv(final MemorySegment name) throws Throwable {
        return _getenv(requireString(name, "name"));
    }

    /**
     * Searches the environment for the specified name using C's {@code getenv}.
     * <p>
     * C's environment and {@link System#getenv(String)} start the same, but {@link System#getenv(String)} is a snapshot
     * taken at JVM startup; a later change through C (e.g. {@code setenv}) is seen here only.
     *
     * @param arena an arena for allocating the native copy of {@code name}.
     * @param name  the name; encoded as UTF-8.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the value; or
     *         {@link MemorySegment#NULL} if not found. The value must not be modified, and may be overwritten by a
     *         later call.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment getenv(final Arena arena, final String name) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(name, "name is null");
        return _getenv(arena.allocateFrom(name));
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
     * Checks the array of {@code qsort}.
     *
     * @param base  the array.
     * @param nmemb the number of elements.
     * @param size  the size of each element.
     * @throws IllegalArgumentException if {@code base} is {@link MemorySegment#NULL}, {@code nmemb} or {@code size} is
     *                                  not a valid {@code size_t}, {@code nmemb * size} overflows, or {@code base} is
     *                                  smaller than {@code nmemb * size} bytes.
     */
    private static void checkQsort(final MemorySegment base, final long nmemb, final long size) {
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
        checkQsort(base, nmemb, size);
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
        checkQsort(base, nmemb, size);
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
            super();
            this.delegate = delegate;
        }

        private int compare(final MemorySegment a, final MemorySegment b) {
            if (failure != null) {
                return 0;
            }
            try {
                return delegate.compare(a, b);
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
     * Checks the arguments of {@code strtoll}.
     *
     * @param nptr   the string.
     * @param endptr the {@code char **}, or {@link MemorySegment#NULL}.
     */
    private static void checkStrtoll(final MemorySegment nptr, final MemorySegment endptr) {
        requireString(nptr, "nptr");
        if (!Objects.requireNonNull(endptr, "endptr is null").equals(MemorySegment.NULL)) {
            requireBytes(endptr, ValueLayout.ADDRESS.byteSize(), "endptr");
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
        checkStrtoll(nptr, endptr);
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
     * }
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
        checkStrtoll(nptr, endptr);
        requireBytes(state, Linker.Option.captureStateLayout().byteSize(), "state");
        return _strtoll(nptr, endptr, base, state);
    }

    private Stdlib() {
        throw new AssertionError("instantiation is not allowed");
    }
}
