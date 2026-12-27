package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.string.function._F_memccpy;
import com.github.jinahya.ffmc.string.function._F_memchr;
import com.github.jinahya.ffmc.string.function._F_memcmp;
import com.github.jinahya.ffmc.string.function._F_memcpy;
import com.github.jinahya.ffmc.string.function._F_memmove;
import com.github.jinahya.ffmc.string.function._F_memset;
import com.github.jinahya.ffmc.string.function._F_memset_explicit;
import com.github.jinahya.ffmc.string.function._F_strcat;
import com.github.jinahya.ffmc.string.function._F_strchr;
import com.github.jinahya.ffmc.string.function._F_strcmp;
import com.github.jinahya.ffmc.string.function._F_strcoll;
import com.github.jinahya.ffmc.string.function._F_strcpy;
import com.github.jinahya.ffmc.string.function._F_strcspn;
import com.github.jinahya.ffmc.string.function._F_strdup;
import com.github.jinahya.ffmc.string.function._F_strerror;
import com.github.jinahya.ffmc.string.function._F_strlen;
import com.github.jinahya.ffmc.string.function._F_strncat;
import com.github.jinahya.ffmc.string.function._F_strncmp;
import com.github.jinahya.ffmc.string.function._F_strncpy;
import com.github.jinahya.ffmc.string.function._F_strndup;
import com.github.jinahya.ffmc.string.function._F_strpbrk;
import com.github.jinahya.ffmc.string.function._F_strrchr;
import com.github.jinahya.ffmc.string.function._F_strspn;
import com.github.jinahya.ffmc.string.function._F_strstr;
import com.github.jinahya.ffmc.string.function._F_strtok;
import com.github.jinahya.ffmc.string.function._F_strxfrm;
import org.jspecify.annotations.Nullable;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Objects;
import java.util.function.Function;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireNonNULL;
import static com.github.jinahya.ffmc.internal.Segments.requireString;

/**
 * Functions from {@code <string.h>}.
 * <p>
 * Named after C++'s {@code <cstring>}, as {@code String} would clash with {@link java.lang.String}.
 * <p>
 * The functions take native data, so most of them take {@link MemorySegment}s only. Unlike C, they check what C reads
 * and writes against the bounds of the segments, and throw an {@link IllegalArgumentException} instead of reading or
 * writing past them: a string must have its null character within its segment, and an array must be large enough for
 * what C reads or writes. A pointer received from C is a zero-length segment, whose bounds hold nothing; give it its
 * size with {@link MemorySegment#reinterpret(long)} first. A segment C writes to must not be
 * {@linkplain MemorySegment#isReadOnly() read-only}. Where C leaves copying between overlapping objects undefined
 * ({@code memcpy}, {@code memccpy}, {@code strcpy}, {@code strncpy}, {@code strcat}, {@code strncat},
 * {@code strxfrm}, {@code strtok}), the bytes C accesses in each argument must not overlap; use
 * {@link #memmove(MemorySegment, MemorySegment, long) memmove} for overlapping copies.
 * <p>
 * A function returning a pointer into an argument (e.g. {@code s1} of {@code memcpy}, or the located character of
 * {@code strchr}) returns C's result as given: a zero-length segment, or {@link MemorySegment#NULL}. The offset of a
 * located character in the searched segment {@code s} is {@code result.address() - s.address()}; e.g.
 * {@code s.asSlice(result.address() - s.address())} is the rest of {@code s} from that character on.
 */
public final class Cstring {

    // ---------------------------------------------------------------------------------------------------------- checks

    /**
     * Returns the index of the first occurrence of the specified byte in the first {@code limit} bytes of the specified
     * segment, or in all of it if smaller.
     *
     * @param s     the segment to search.
     * @param limit the maximum number of bytes to search.
     * @param b     the byte to find.
     * @return the index of the first {@code b}; {@code -1L} if not found.
     */
    private static long indexOf(final MemorySegment s, final long limit, final byte b) {
        final long end = Math.min(limit, s.byteSize());
        for (long i = 0L; i < end; i++) {
            if (s.get(ValueLayout.JAVA_BYTE, i) == b) {
                return i;
            }
        }
        return -1L;
    }

    /**
     * Checks that the specified segment holds a null-terminated string, and returns its length.
     *
     * @param s    the segment to check.
     * @param name the name of the parameter, for messages.
     * @return the number of bytes before the first null character of {@code s}.
     * @throws NullPointerException     if {@code s} is {@code null}.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     */
    private static long length(final MemorySegment s, final String name) {
        final long length = indexOf(requireNonNULL(s, name), s.byteSize(), (byte) 0);
        if (length < 0L) {
            throw new IllegalArgumentException(
                    name + " has no null character within its " + s.byteSize() + " byte(s)");
        }
        return length;
    }

    /**
     * Checks that the specified segment holds an array of which C reads not more than {@code n} characters, up to and
     * including the first null character; i.e. that it has a null character within its first {@code n} bytes, or at
     * least {@code n} bytes. Returns the number of characters before the first null character, or {@code n}.
     *
     * @param s    the segment to check.
     * @param n    the maximum number of characters C reads; already checked.
     * @param name the name of the parameter, for messages.
     * @return the number of characters before the first null character within the first {@code n} bytes; or
     *         {@code n}. C reads one more byte, the null character, when the result is less than {@code n}.
     * @throws NullPointerException     if {@code s} is {@code null}.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has neither a null character
     *                                  within its first {@code n} bytes nor at least {@code n} bytes.
     */
    private static long strnlen(final MemorySegment s, final long n, final String name) {
        final long index = indexOf(requireNonNULL(s, name), n, (byte) 0);
        if (index >= 0L) {
            return index;
        }
        requireBytes(s, n, name);
        return n;
    }

    /**
     * Checks that the specified segment, to which C writes, is not read-only.
     *
     * @param s    the segment to check; already checked not to be {@code null}.
     * @param name the name of the parameter, for messages.
     * @return the {@code s}.
     * @throws IllegalArgumentException if {@code s} is read-only.
     */
    private static MemorySegment requireWritable(final MemorySegment s, final String name) {
        if (s.isReadOnly()) {
            throw new IllegalArgumentException(name + " is read-only");
        }
        return s;
    }

    /**
     * Checks that the first {@code n1} bytes of {@code s1} and the first {@code n2} bytes of {@code s2} do not
     * overlap; i.e. the bytes C accesses in each, when copying between overlapping objects is undefined.
     *
     * @param s1 the first segment.
     * @param n1 the number of bytes accessed in {@code s1}.
     * @param s2 the second segment.
     * @param n2 the number of bytes accessed in {@code s2}.
     * @throws IllegalArgumentException if the bytes overlap.
     */
    private static void requireDisjoint(final MemorySegment s1, final long n1, final MemorySegment s2,
                                        final long n2) {
        if (n1 <= 0L || n2 <= 0L || !s1.isNative() || !s2.isNative()) {
            return; // nothing accessed; or a heap segment, which the linker rejects anyway
        }
        final long a1 = s1.address();
        final long a2 = s2.address();
        if (a1 < a2 + n2 && a2 < a1 + n1) {
            throw new IllegalArgumentException(
                    "s1(" + n1 + " byte(s) at 0x" + Long.toHexString(a1) + ") and s2(" + n2 + " byte(s) at 0x"
                    + Long.toHexString(a2) + ") overlap");
        }
    }

    /**
     * Returns a segment of the specified size, at the address of the specified pointer allocated as if by
     * {@code malloc}, which is freed, with {@link Stdlib#free(MemorySegment)}, when the specified arena is closed. If
     * associating with the arena fails, the memory is freed before the failure is thrown.
     *
     * @param ptr      a zero-length segment returned by {@code strdup} or {@code strndup}.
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
                    Stdlib.free(s);
                } catch (final Throwable t) {
                    throw new RuntimeException("failed to free " + s, t);
                }
            });
        } catch (final Throwable t) {
            // e.g. the arena got closed meanwhile, or is confined to another thread; the memory is not owned by the
            // arena
            try {
                Stdlib.free(ptr);
            } catch (final Throwable t2) {
                t.addSuppressed(t2);
            }
            throw t; // unchecked only, by precise rethrow; reinterpret throws no checked exceptions
        }
    }

    // -------------------------------------------------------------------------------------------------- 7.26.2 copying

    private static MemorySegment _memcpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_memcpy.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Copies the specified number of bytes from {@code s2} into {@code s1} using C's {@code memcpy}.
     *
     * @param s1 the destination; at least {@code n} bytes.
     * @param s2 the source; at least {@code n} bytes, not overlapping the first {@code n} bytes of {@code s1}.
     * @param n  the number of bytes to copy; may be {@code 0}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; if
     *                                  {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or smaller than
     *                                  {@code n} bytes; if {@code s1} is read-only; or if the {@code n} bytes of
     *                                  {@code s1} and {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     * @see #memmove(MemorySegment, MemorySegment, long)
     */
    public static MemorySegment memcpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        _T_size_t.require_valid_size_t(n);
        requireWritable(requireBytes(s1, n, "s1"), "s1");
        requireBytes(s2, n, "s2");
        requireDisjoint(s1, n, s2, n);
        return _memcpy(s1, s2, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _memccpy(final MemorySegment s1, final MemorySegment s2, final int c, final long n)
            throws Throwable {
        return (MemorySegment) _F_memccpy.HANDLE.invokeExact(s1, s2, c, n);
    }

    /**
     * Copies bytes from {@code s2} into {@code s1}, stopping after the first occurrence of {@code c} (converted to an
     * {@code unsigned char}) is copied, or after {@code n} bytes are copied, whichever comes first, using C's
     * {@code memccpy}.
     * <p>
     * The bytes copied are those of {@code s2} up to and including the first {@code c} within its first {@code n}
     * bytes; or, if there is none, its first {@code n} bytes. A C23 function, also in POSIX.
     *
     * @param s1 the destination; large enough for the bytes copied.
     * @param s2 the source; holding {@code c} within its first {@code n} bytes, or at least {@code n} bytes.
     * @param c  the byte to stop after; converted to an {@code unsigned char}.
     * @param n  the maximum number of bytes to copy.
     * @return a zero-length segment at the byte after the copy of {@code c} in {@code s1}; or
     *         {@link MemorySegment#NULL} if {@code c} was not found in the first {@code n} bytes of {@code s2}. The
     *         number of bytes copied is then {@code result.address() - s1.address()}.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; if
     *                                  {@code s1} or {@code s2} is {@link MemorySegment#NULL}; if {@code s2} has no
     *                                  {@code c} within its first {@code n} bytes and fewer than {@code n} bytes; if
     *                                  {@code s1} is smaller than the bytes copied, or read-only; or if the bytes
     *                                  copied of {@code s1} and {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment memccpy(final MemorySegment s1, final MemorySegment s2, final int c, final long n)
            throws Throwable {
        _T_size_t.require_valid_size_t(n);
        requireNonNULL(s1, "s1");
        final long index = indexOf(requireNonNULL(s2, "s2"), n, (byte) c);
        if (index < 0L) {
            requireBytes(s2, n, "s2");
        }
        final long count = index < 0L ? n : index + 1L;
        requireWritable(requireBytes(s1, count, "s1"), "s1");
        requireDisjoint(s1, count, s2, count);
        return _memccpy(s1, s2, c, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _memmove(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_memmove.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Copies the specified number of bytes from {@code s2} into {@code s1} using C's {@code memmove}; as if through a
     * temporary array, so {@code s1} and {@code s2} may overlap.
     *
     * @param s1 the destination; at least {@code n} bytes.
     * @param s2 the source; at least {@code n} bytes.
     * @param n  the number of bytes to copy; may be {@code 0}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; if
     *                                  {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or smaller than
     *                                  {@code n} bytes; or if {@code s1} is read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment memmove(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        _T_size_t.require_valid_size_t(n);
        requireWritable(requireBytes(s1, n, "s1"), "s1");
        requireBytes(s2, n, "s2");
        return _memmove(s1, s2, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strcpy(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_strcpy.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Copies the string in {@code s2}, including its terminating null character, into {@code s1} using C's
     * {@code strcpy}.
     *
     * @param s1 the destination; at least {@code strlen(s2) + 1} bytes.
     * @param s2 a segment holding a null-terminated string; not overlapping the bytes written in {@code s1}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}; if {@code s2} has no
     *                                  null character within its bounds; if {@code s1} is smaller than
     *                                  {@code strlen(s2) + 1} bytes, or read-only; or if the bytes copied of
     *                                  {@code s1} and {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strcpy(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        requireNonNULL(s1, "s1");
        final long count = length(s2, "s2") + 1L;
        requireWritable(requireBytes(s1, count, "s1"), "s1");
        requireDisjoint(s1, count, s2, count);
        return _strcpy(s1, s2);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strncpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_strncpy.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Copies not more than {@code n} characters, up to and including the first null character, from {@code s2} into
     * {@code s1} using C's {@code strncpy}; if the string in {@code s2} is shorter than {@code n}, null characters are
     * appended until {@code n} bytes in all have been written.
     * <p>
     * Exactly {@code n} bytes of {@code s1} are written. If {@code s2} has no null character within its first
     * {@code n} bytes, the result in {@code s1} is not null-terminated.
     *
     * @param s1 the destination; at least {@code n} bytes.
     * @param s2 the source; with a null character within its first {@code n} bytes, or at least {@code n} bytes.
     * @param n  the number of bytes to write in {@code s1}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; if
     *                                  {@code s1} or {@code s2} is {@link MemorySegment#NULL}; if {@code s1} is
     *                                  smaller than {@code n} bytes, or read-only; if {@code s2} has neither a null
     *                                  character within its first {@code n} bytes nor at least {@code n} bytes; or if
     *                                  the bytes written in {@code s1} and the bytes read in {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strncpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        _T_size_t.require_valid_size_t(n);
        requireWritable(requireBytes(s1, n, "s1"), "s1");
        final long length = strnlen(s2, n, "s2");
        requireDisjoint(s1, n, s2, length < n ? length + 1L : n);
        return _strncpy(s1, s2, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strdup(final MemorySegment s) throws Throwable {
        final var result = (MemorySegment) _F_strdup.HANDLE.invokeExact(s);
        assert result.byteSize() == 0; // zero-length, whether or not the result is MemorySegment.NULL
        return result;
    }

    /**
     * Creates a copy of the string in the specified segment, in space allocated as if by {@code malloc}, using C's
     * {@code strdup}.
     * <p>
     * The copy must be deallocated with {@link Stdlib#free(MemorySegment)}. The returned segment is zero-length, as
     * returned by the linker; to access it, use {@link MemorySegment#reinterpret(long)} with
     * {@code strlen(s) + 1}, or use {@link #strdup(MemorySegment, Function)} instead. A C23 function, also in POSIX.
     *
     * @param s a segment holding a null-terminated string.
     * @return a {@linkplain MemorySegment##wrapping-addresses zero-length} segment whose address is the copy; or
     *         {@link MemorySegment#NULL} if no space can be allocated.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strdup(final MemorySegment s) throws Throwable {
        requireString(s, "s");
        return _strdup(s);
    }

    /**
     * Creates a copy of the string in the specified segment, in space allocated as if by {@code malloc}, using C's
     * {@code strdup}, and returns a segment of {@code strlen(s) + 1} bytes which is freed, with
     * {@link Stdlib#free(MemorySegment)}, when the specified arena is closed.
     * <p>
     * The segment must not be passed to {@link Stdlib#free(MemorySegment)}, nor to
     * {@link Stdlib#realloc(MemorySegment, long)}. With {@link Arena#global()}, which is never closed, the memory is
     * never freed.
     *
     * @param s     a segment holding a null-terminated string.
     * @param arena an arena whose closing frees the copy.
     * @return a segment of {@code strlen(s) + 1} bytes holding the copy, associated with {@code arena}; or
     *         {@link MemorySegment#NULL} if no space can be allocated.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     * @throws IllegalStateException    if {@code arena} is already closed; nothing is allocated.
     * @throws WrongThreadException     if {@code arena} is a confined arena owned by another thread; the copy is
     *                                  freed.
     * @throws Throwable                if the invocation fails.
     */
    private static MemorySegment strdup(final MemorySegment s, final Arena arena) throws Throwable {
        final long length = length(s, "s");
        Objects.requireNonNull(arena, "arena is null");
        return own(_strdup(s), length + 1L, arena);
    }

    /**
     * Duplicates the specified string using C's {@code strdup}, applies the specified function to the copy, and frees
     * it, with C's {@code free}, when the function returns or throws.
     * <p>
     * See {@link #strdup(MemorySegment)}. The copy, of {@code strlen(s) + 1} bytes, is valid only while the function
     * runs, and only in the calling thread; it is {@link MemorySegment#NULL} when {@code strdup} fails.
     *
     * @param <R>      the type of the result.
     * @param s        a segment holding the null-terminated string.
     * @param function the function to apply to the copy.
     * @return the result of {@code function}.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static <R> R strdup(final MemorySegment s, final Function<? super MemorySegment, ? extends R> function)
            throws Throwable {
        Objects.requireNonNull(function, "function is null");
        try (var arena = Arena.ofConfined()) {
            return function.apply(strdup(s, arena));
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strndup(final MemorySegment s, final long n) throws Throwable {
        final var result = (MemorySegment) _F_strndup.HANDLE.invokeExact(s, n);
        assert result.byteSize() == 0; // zero-length, whether or not the result is MemorySegment.NULL
        return result;
    }

    /**
     * Creates a string of not more than {@code n} initial characters of the specified array, up to its first null
     * character, followed by a null character, in space allocated as if by {@code malloc}, using C's
     * {@code strndup}.
     * <p>
     * The string must be deallocated with {@link Stdlib#free(MemorySegment)}. The returned segment is zero-length, as
     * returned by the linker; to access it, use {@link MemorySegment#reinterpret(long)}, or use
     * {@link #strndup(MemorySegment, long, Function)} instead. A C23 function, also in POSIX.
     *
     * @param s a segment with a null character within its first {@code n} bytes, or of at least {@code n} bytes.
     * @param n the maximum number of characters to copy.
     * @return a {@linkplain MemorySegment##wrapping-addresses zero-length} segment whose address is the created
     *         string; or {@link MemorySegment#NULL} if space cannot be allocated.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; or if
     *                                  {@code s} is {@link MemorySegment#NULL}, or has neither a null character
     *                                  within its first {@code n} bytes nor at least {@code n} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strndup(final MemorySegment s, final long n) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        strnlen(s, n, "s");
        return _strndup(s, n);
    }

    /**
     * Creates a string of not more than {@code n} initial characters of the specified array, up to its first null
     * character, followed by a null character, in space allocated as if by {@code malloc}, using C's
     * {@code strndup}, and returns a segment of the created string's length plus one bytes which is freed, with
     * {@link Stdlib#free(MemorySegment)}, when the specified arena is closed.
     * <p>
     * The segment must not be passed to {@link Stdlib#free(MemorySegment)}, nor to
     * {@link Stdlib#realloc(MemorySegment, long)}. With {@link Arena#global()}, which is never closed, the memory is
     * never freed.
     *
     * @param s     a segment with a null character within its first {@code n} bytes, or of at least {@code n} bytes.
     * @param n     the maximum number of characters to copy.
     * @param arena an arena whose closing frees the created string.
     * @return a segment holding the created string, including its null character, associated with {@code arena}; or
     *         {@link MemorySegment#NULL} if space cannot be allocated.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; or if
     *                                  {@code s} is {@link MemorySegment#NULL}, or has neither a null character
     *                                  within its first {@code n} bytes nor at least {@code n} bytes.
     * @throws IllegalStateException    if {@code arena} is already closed; nothing is allocated.
     * @throws WrongThreadException     if {@code arena} is a confined arena owned by another thread; the created
     *                                  string is freed.
     * @throws Throwable                if the invocation fails.
     */
    private static MemorySegment strndup(final MemorySegment s, final long n, final Arena arena) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        final long length = strnlen(s, n, "s");
        Objects.requireNonNull(arena, "arena is null");
        return own(_strndup(s, n), length + 1L, arena);
    }

    /**
     * Duplicates at most the specified number of bytes of the specified string using C's {@code strndup}, applies the
     * specified function to the copy, and frees it, with C's {@code free}, when the function returns or throws.
     * <p>
     * See {@link #strndup(MemorySegment, long)}. The copy, null-terminated, is valid only while the function runs, and
     * only in the calling thread; it is {@link MemorySegment#NULL} when {@code strndup} fails.
     *
     * @param <R>      the type of the result.
     * @param s        a segment holding the string.
     * @param n        the maximum number of bytes to copy.
     * @param function the function to apply to the copy.
     * @return the result of {@code function}.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, or {@code s} is
     *                                  {@link MemorySegment#NULL}, or has neither a null character nor {@code n}
     *                                  bytes within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static <R> R strndup(final MemorySegment s, final long n, final Function<? super MemorySegment, ? extends R> function)
            throws Throwable {
        Objects.requireNonNull(function, "function is null");
        try (var arena = Arena.ofConfined()) {
            return function.apply(strndup(s, n, arena));
        }
    }

    // -------------------------------------------------------------------------------------------- 7.26.3 concatenation

    private static MemorySegment _strcat(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_strcat.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Appends a copy of the string in {@code s2}, including its terminating null character, to the end of the string
     * in {@code s1} using C's {@code strcat}; the initial character of {@code s2} overwrites the null character at the
     * end of {@code s1}.
     *
     * @param s1 a segment holding a null-terminated string; at least {@code strlen(s1) + strlen(s2) + 1} bytes.
     * @param s2 a segment holding a null-terminated string; not overlapping {@code s1}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds; if {@code s1} is smaller than
     *                                  {@code strlen(s1) + strlen(s2) + 1} bytes, or read-only; or if those bytes of
     *                                  {@code s1} and the string of {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strcat(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final long length1 = length(s1, "s1");
        final long length2 = length(s2, "s2");
        final long count = length1 + length2 + 1L;
        requireWritable(requireBytes(s1, count, "s1"), "s1");
        requireDisjoint(s1, count, s2, length2 + 1L);
        return _strcat(s1, s2);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strncat(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_strncat.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Appends not more than {@code n} characters, up to the first null character, from {@code s2} to the end of the
     * string in {@code s1}, followed by a null character, using C's {@code strncat}; the initial character of
     * {@code s2} overwrites the null character at the end of {@code s1}.
     *
     * @param s1 a segment holding a null-terminated string; large enough for the result, which is at most
     *           {@code strlen(s1) + n + 1} bytes.
     * @param s2 a segment with a null character within its first {@code n} bytes, or of at least {@code n} bytes.
     * @param n  the maximum number of characters to append.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; if
     *                                  {@code s1} or {@code s2} is {@link MemorySegment#NULL}; if {@code s1} has no
     *                                  null character within its bounds; if {@code s2} has neither a null character
     *                                  within its first {@code n} bytes nor at least {@code n} bytes; if {@code s1} is
     *                                  smaller than the result, or read-only; or if the bytes of the result in
     *                                  {@code s1} and the bytes read in {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strncat(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        _T_size_t.require_valid_size_t(n);
        final long length1 = length(s1, "s1");
        final long length2 = strnlen(s2, n, "s2");
        final long count = length1 + length2 + 1L;
        requireWritable(requireBytes(s1, count, "s1"), "s1");
        requireDisjoint(s1, count, s2, length2 < n ? length2 + 1L : n);
        return _strncat(s1, s2, n);
    }

    // ----------------------------------------------------------------------------------------------- 7.26.4 comparison

    private static int _memcmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final int result = (int) _F_memcmp.HANDLE.invokeExact(s1, s2, n);
        return result;
    }

    /**
     * Compares the first {@code n} bytes of {@code s1} and {@code s2}, as {@code unsigned char}s, using C's
     * {@code memcmp}.
     *
     * @param s1 a segment of at least {@code n} bytes.
     * @param s2 a segment of at least {@code n} bytes.
     * @param n  the number of bytes to compare; {@code 0} compares nothing and returns zero.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; or if
     *                                  {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or smaller than
     *                                  {@code n} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static int memcmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        requireBytes(s1, n, "s1");
        requireBytes(s2, n, "s2");
        return _memcmp(s1, s2, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _strcmp(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final int result = (int) _F_strcmp.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Compares the specified strings, byte by byte as {@code unsigned char}s, using C's {@code strcmp}.
     *
     * @param s1 a segment holding a null-terminated string.
     * @param s2 a segment holding a null-terminated string.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int strcmp(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _strcmp(requireString(s1, "s1"), requireString(s2, "s2"));
    }

    /**
     * Compares the specified strings, byte by byte as {@code unsigned char}s, using C's {@code strcmp}.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s1    the first string; encoded as UTF-8.
     * @param s2    the second string; encoded as UTF-8.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int strcmp(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _strcmp(arena.allocateFrom(s1), arena.allocateFrom(s2));
    }

    /**
     * Compares the specified strings, byte by byte as {@code unsigned char}s, using C's {@code strcmp}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the first string; encoded as UTF-8.
     * @param s2 the second string; encoded as UTF-8.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int strcmp(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strcmp(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _strcoll(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final int result = (int) _F_strcoll.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Compares the specified strings, both interpreted as appropriate to the {@code LC_COLLATE} category of the
     * current C locale, using C's {@code strcoll}.
     *
     * @param s1 a segment holding a null-terminated string.
     * @param s2 a segment holding a null-terminated string.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2} in the current locale; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int strcoll(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _strcoll(requireString(s1, "s1"), requireString(s2, "s2"));
    }

    /**
     * Compares the specified strings, both interpreted as appropriate to the {@code LC_COLLATE} category of the
     * current C locale, using C's {@code strcoll}.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s1    the first string; encoded as UTF-8.
     * @param s2    the second string; encoded as UTF-8.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2} in the current locale; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int strcoll(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _strcoll(arena.allocateFrom(s1), arena.allocateFrom(s2));
    }

    /**
     * Compares the specified strings, both interpreted as appropriate to the {@code LC_COLLATE} category of the
     * current C locale, using C's {@code strcoll}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the first string; encoded as UTF-8.
     * @param s2 the second string; encoded as UTF-8.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2} in the current locale; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int strcoll(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strcoll(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _strncmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final int result = (int) _F_strncmp.HANDLE.invokeExact(s1, s2, n);
        return result;
    }

    /**
     * Compares not more than {@code n} characters, up to the first null character, of {@code s1} and {@code s2}, as
     * {@code unsigned char}s, using C's {@code strncmp}.
     *
     * @param s1 a segment with a null character within its first {@code n} bytes, or of at least {@code n} bytes.
     * @param s2 a segment with a null character within its first {@code n} bytes, or of at least {@code n} bytes.
     * @param n  the maximum number of characters to compare; {@code 0} compares nothing and returns zero.
     * @return an integer greater than, equal to, or less than zero, as the possibly null-terminated array in
     *         {@code s1} is greater than, equal to, or less than that in {@code s2}; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; or if
     *                                  {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has neither a null
     *                                  character within its first {@code n} bytes nor at least {@code n} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static int strncmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        strnlen(s1, n, "s1");
        strnlen(s2, n, "s2");
        return _strncmp(s1, s2, n);
    }

    /**
     * Compares not more than {@code n} bytes, up to the first null character, of the specified strings, as
     * {@code unsigned char}s, using C's {@code strncmp}.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s1    the first string; encoded as UTF-8.
     * @param s2    the second string; encoded as UTF-8.
     * @param n     the maximum number of bytes to compare.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int strncmp(final Arena arena, final String s1, final String s2, final long n) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _strncmp(arena.allocateFrom(s1), arena.allocateFrom(s2), n);
    }

    /**
     * Compares not more than {@code n} bytes, up to the first null character, of the specified strings, as
     * {@code unsigned char}s, using C's {@code strncmp}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the first string; encoded as UTF-8.
     * @param s2 the second string; encoded as UTF-8.
     * @param n  the maximum number of bytes to compare.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int strncmp(final String s1, final String s2, final long n) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strncmp(arena, s1, s2, n);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _strxfrm(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final long result = (long) _F_strxfrm.HANDLE.invokeExact(s1, s2, n);
        return result;
    }

    /**
     * Transforms the string in {@code s2}, and places the result, of not more than {@code n} bytes including its
     * terminating null character, into {@code s1} using C's {@code strxfrm}; {@code strcmp} of two transformed strings
     * orders them as {@code strcoll} orders the original strings.
     * <p>
     * {@code 1 + strxfrm(MemorySegment.NULL, s2, 0)} is the size of the array needed to hold the transformation.
     *
     * @param s1 the destination; at least {@code n} bytes; may be {@link MemorySegment#NULL} if {@code n} is
     *           {@code 0}.
     * @param s2 a segment holding a null-terminated string; not overlapping the first {@code n} bytes of {@code s1}.
     * @param n  the maximum number of bytes to place into {@code s1}.
     * @return the length of the transformed string, not including its terminating null character. If it is {@code n}
     *         or more, the contents of {@code s1} are indeterminate.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; if
     *                                  {@code s1} is {@link MemorySegment#NULL} while {@code n} is not {@code 0}; if
     *                                  {@code s1} is smaller than {@code n} bytes, or read-only; if {@code s2} is
     *                                  {@link MemorySegment#NULL}, or has no null character within its bounds; or if
     *                                  the first {@code n} bytes of {@code s1} and the string of {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static long strxfrm(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        Objects.requireNonNull(s1, "s1 is null");
        if (n != 0L || !s1.equals(MemorySegment.NULL)) {
            requireWritable(requireBytes(s1, n, "s1"), "s1");
        }
        final long length = length(s2, "s2");
        requireDisjoint(s1, n, s2, length + 1L);
        return _strxfrm(s1, s2, n);
    }

    /**
     * Transforms the specified string using C's {@code strxfrm}, and returns the transformed string; {@code strcmp}
     * of two transformed strings orders them as {@code strcoll} orders the original strings.
     * <p>
     * C's {@code strxfrm} is called twice: first with a null {@code s1} and {@code n} of {@code 0} to get the length
     * of the transformation, then into an array of that length plus one, allocated in the arena.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s2    the string to transform; encoded as UTF-8.
     * @return the transformed string, decoded as UTF-8; its bytes are implementation-defined, and may not be valid
     *         UTF-8.
     * @throws Throwable if the invocation fails.
     */
    public static String strxfrm(final Arena arena, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s2, "s2 is null");
        final MemorySegment s2Segment = arena.allocateFrom(s2);
        final long length = _strxfrm(MemorySegment.NULL, s2Segment, 0L);
        final MemorySegment s1 = arena.allocate(length + 1L);
        _strxfrm(s1, s2Segment, length + 1L);
        return s1.getString(0L);
    }

    /**
     * Transforms the specified string using C's {@code strxfrm}, and returns the transformed string; {@code strcmp}
     * of two transformed strings orders them as {@code strcoll} orders the original strings.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     * <p>
     * C's {@code strxfrm} is called twice: first with a null {@code s1} and {@code n} of {@code 0} to get the length
     * of the transformation, then into an array of that length plus one, allocated in the arena.
     *
     * @param s2 the string to transform; encoded as UTF-8.
     * @return the transformed string, decoded as UTF-8; its bytes are implementation-defined, and may not be valid
     *         UTF-8.
     * @throws Throwable if the invocation fails.
     */
    public static String strxfrm(final String s2) throws Throwable {
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strxfrm(arena, s2);
        }
    }

    // --------------------------------------------------------------------------------------------------- 7.26.5 search

    private static MemorySegment _memchr(final MemorySegment s, final int c, final long n) throws Throwable {
        return (MemorySegment) _F_memchr.HANDLE.invokeExact(s, c, n);
    }

    /**
     * Locates the first occurrence of {@code c} (converted to an {@code unsigned char}) in the first {@code n} bytes
     * of the specified segment using C's {@code memchr}.
     * <p>
     * C reads the bytes sequentially and stops at the first match; so {@code s} needs only the bytes up to the match,
     * or {@code n} bytes if there is none.
     *
     * @param s a segment holding {@code c} within its first {@code n} bytes, or of at least {@code n} bytes.
     * @param c the byte to locate; converted to an {@code unsigned char}.
     * @param n the number of bytes to search.
     * @return a zero-length segment at the located byte, whose offset in {@code s} is
     *         {@code result.address() - s.address()}; or {@link MemorySegment#NULL} if not found.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; or if
     *                                  {@code s} is {@link MemorySegment#NULL}, or has neither {@code c} within its
     *                                  first {@code n} bytes nor at least {@code n} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment memchr(final MemorySegment s, final int c, final long n) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        if (indexOf(requireNonNULL(s, "s"), n, (byte) c) < 0L) {
            requireBytes(s, n, "s");
        }
        return _memchr(s, c, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strchr(final MemorySegment s, final int c) throws Throwable {
        return (MemorySegment) _F_strchr.HANDLE.invokeExact(s, c);
    }

    /**
     * Locates the first occurrence of {@code c} (converted to a {@code char}) in the string in the specified segment
     * using C's {@code strchr}; the terminating null character is part of the string, so {@code c} of {@code 0}
     * locates it.
     *
     * @param s a segment holding a null-terminated string.
     * @param c the character to locate; converted to a {@code char}.
     * @return a zero-length segment at the located character, whose offset in {@code s} is
     *         {@code result.address() - s.address()}; or {@link MemorySegment#NULL} if not found.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strchr(final MemorySegment s, final int c) throws Throwable {
        return _strchr(requireString(s, "s"), c);
    }

    /**
     * Locates the first occurrence of {@code c} (converted to a {@code char}) in the specified string using C's
     * {@code strchr}, and returns the rest of the string from that character on.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s     the string to search; encoded as UTF-8.
     * @param c     the character to locate; converted to a {@code char}.
     * @return the rest of {@code s}, decoded as UTF-8, from the located character on; or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strchr(final Arena arena, final String s, final int c) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        final MemorySegment sSegment = arena.allocateFrom(s);
        final MemorySegment result = _strchr(sSegment, c);
        if (result.equals(MemorySegment.NULL)) {
            return null;
        }
        return sSegment.getString(result.address() - sSegment.address());
    }

    /**
     * Locates the first occurrence of {@code c} (converted to a {@code char}) in the specified string using C's
     * {@code strchr}, and returns the rest of the string from that character on.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s the string to search; encoded as UTF-8.
     * @param c the character to locate; converted to a {@code char}.
     * @return the rest of {@code s}, decoded as UTF-8, from the located character on; or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strchr(final String s, final int c) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return strchr(arena, s, c);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _strcspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final long result = (long) _F_strcspn.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Returns the length of the maximum initial segment of the string in {@code s1} which consists entirely of
     * characters not from the string in {@code s2}, using C's {@code strcspn}.
     *
     * @param s1 a segment holding a null-terminated string to scan.
     * @param s2 a segment holding a null-terminated string of the characters to stop at.
     * @return the length of the initial segment.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long strcspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _strcspn(requireString(s1, "s1"), requireString(s2, "s2"));
    }

    /**
     * Returns the length, in bytes, of the maximum initial segment of {@code s1} which consists entirely of
     * characters not from {@code s2}, using C's {@code strcspn}.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s1    the string to scan; encoded as UTF-8.
     * @param s2    the characters to stop at; encoded as UTF-8.
     * @return the length of the initial segment, in bytes of the UTF-8 encoding of {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static long strcspn(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _strcspn(arena.allocateFrom(s1), arena.allocateFrom(s2));
    }

    /**
     * Returns the length, in bytes, of the maximum initial segment of {@code s1} which consists entirely of
     * characters not from {@code s2}, using C's {@code strcspn}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to scan; encoded as UTF-8.
     * @param s2 the characters to stop at; encoded as UTF-8.
     * @return the length of the initial segment, in bytes of the UTF-8 encoding of {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static long strcspn(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strcspn(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strpbrk(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_strpbrk.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Locates the first occurrence in the string in {@code s1} of any character from the string in {@code s2} using
     * C's {@code strpbrk}.
     *
     * @param s1 a segment holding a null-terminated string to search.
     * @param s2 a segment holding a null-terminated string of the characters to locate.
     * @return a zero-length segment at the located character, whose offset in {@code s1} is
     *         {@code result.address() - s1.address()}; or {@link MemorySegment#NULL} if no character from {@code s2}
     *         occurs in {@code s1}.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strpbrk(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _strpbrk(requireString(s1, "s1"), requireString(s2, "s2"));
    }

    /**
     * Locates the first occurrence in {@code s1} of any character from {@code s2} using C's {@code strpbrk}, and
     * returns the rest of {@code s1} from that character on.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s1    the string to search; encoded as UTF-8.
     * @param s2    the characters to locate; encoded as UTF-8.
     * @return the rest of {@code s1}, decoded as UTF-8, from the located character on; or {@code null} if no character
     *         from {@code s2} occurs in {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strpbrk(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        final MemorySegment s1Segment = arena.allocateFrom(s1);
        final MemorySegment s2Segment = arena.allocateFrom(s2);
        final MemorySegment result = _strpbrk(s1Segment, s2Segment);
        if (result.equals(MemorySegment.NULL)) {
            return null;
        }
        return s1Segment.getString(result.address() - s1Segment.address());
    }

    /**
     * Locates the first occurrence in {@code s1} of any character from {@code s2} using C's {@code strpbrk}, and
     * returns the rest of {@code s1} from that character on.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to search; encoded as UTF-8.
     * @param s2 the characters to locate; encoded as UTF-8.
     * @return the rest of {@code s1}, decoded as UTF-8, from the located character on; or {@code null} if no character
     *         from {@code s2} occurs in {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strpbrk(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strpbrk(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strrchr(final MemorySegment s, final int c) throws Throwable {
        return (MemorySegment) _F_strrchr.HANDLE.invokeExact(s, c);
    }

    /**
     * Locates the last occurrence of {@code c} (converted to a {@code char}) in the string in the specified segment
     * using C's {@code strrchr}; the terminating null character is part of the string, so {@code c} of {@code 0}
     * locates it.
     *
     * @param s a segment holding a null-terminated string.
     * @param c the character to locate; converted to a {@code char}.
     * @return a zero-length segment at the located character, whose offset in {@code s} is
     *         {@code result.address() - s.address()}; or {@link MemorySegment#NULL} if not found.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strrchr(final MemorySegment s, final int c) throws Throwable {
        return _strrchr(requireString(s, "s"), c);
    }

    /**
     * Locates the last occurrence of {@code c} (converted to a {@code char}) in the specified string using C's
     * {@code strrchr}, and returns the rest of the string from that character on.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s     the string to search; encoded as UTF-8.
     * @param c     the character to locate; converted to a {@code char}.
     * @return the rest of {@code s}, decoded as UTF-8, from the located character on; or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strrchr(final Arena arena, final String s, final int c) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        final MemorySegment sSegment = arena.allocateFrom(s);
        final MemorySegment result = _strrchr(sSegment, c);
        if (result.equals(MemorySegment.NULL)) {
            return null;
        }
        return sSegment.getString(result.address() - sSegment.address());
    }

    /**
     * Locates the last occurrence of {@code c} (converted to a {@code char}) in the specified string using C's
     * {@code strrchr}, and returns the rest of the string from that character on.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s the string to search; encoded as UTF-8.
     * @param c the character to locate; converted to a {@code char}.
     * @return the rest of {@code s}, decoded as UTF-8, from the located character on; or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strrchr(final String s, final int c) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return strrchr(arena, s, c);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _strspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final long result = (long) _F_strspn.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Returns the length of the maximum initial segment of the string in {@code s1} which consists entirely of
     * characters from the string in {@code s2}, using C's {@code strspn}.
     *
     * @param s1 a segment holding a null-terminated string to scan.
     * @param s2 a segment holding a null-terminated string of the characters to accept.
     * @return the length of the initial segment.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long strspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _strspn(requireString(s1, "s1"), requireString(s2, "s2"));
    }

    /**
     * Returns the length, in bytes, of the maximum initial segment of {@code s1} which consists entirely of
     * characters from {@code s2}, using C's {@code strspn}.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s1    the string to scan; encoded as UTF-8.
     * @param s2    the characters to accept; encoded as UTF-8.
     * @return the length of the initial segment, in bytes of the UTF-8 encoding of {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static long strspn(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _strspn(arena.allocateFrom(s1), arena.allocateFrom(s2));
    }

    /**
     * Returns the length, in bytes, of the maximum initial segment of {@code s1} which consists entirely of
     * characters from {@code s2}, using C's {@code strspn}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to scan; encoded as UTF-8.
     * @param s2 the characters to accept; encoded as UTF-8.
     * @return the length of the initial segment, in bytes of the UTF-8 encoding of {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static long strspn(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strspn(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strstr(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_strstr.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Locates the first occurrence in the string in {@code s1} of the sequence of characters, excluding the
     * terminating null character, of the string in {@code s2} using C's {@code strstr}.
     *
     * @param s1 a segment holding a null-terminated string to search.
     * @param s2 a segment holding a null-terminated string to locate.
     * @return a zero-length segment at the located string, whose offset in {@code s1} is
     *         {@code result.address() - s1.address()}; or {@link MemorySegment#NULL} if not found. If {@code s2} is
     *         an empty string, the value of {@code s1}.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strstr(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _strstr(requireString(s1, "s1"), requireString(s2, "s2"));
    }

    /**
     * Locates the first occurrence in {@code s1} of the sequence of characters of {@code s2} using C's
     * {@code strstr}, and returns the rest of {@code s1} from that occurrence on.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s1    the string to search; encoded as UTF-8.
     * @param s2    the string to locate; encoded as UTF-8.
     * @return the rest of {@code s1}, decoded as UTF-8, from the located string on; or {@code null} if not found. If
     *         {@code s2} is empty, {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strstr(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        final MemorySegment s1Segment = arena.allocateFrom(s1);
        final MemorySegment s2Segment = arena.allocateFrom(s2);
        final MemorySegment result = _strstr(s1Segment, s2Segment);
        if (result.equals(MemorySegment.NULL)) {
            return null;
        }
        return s1Segment.getString(result.address() - s1Segment.address());
    }

    /**
     * Locates the first occurrence in {@code s1} of the sequence of characters of {@code s2} using C's
     * {@code strstr}, and returns the rest of {@code s1} from that occurrence on.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to search; encoded as UTF-8.
     * @param s2 the string to locate; encoded as UTF-8.
     * @return the rest of {@code s1}, decoded as UTF-8, from the located string on; or {@code null} if not found. If
     *         {@code s2} is empty, {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strstr(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return strstr(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Guards the state of the sequence of {@code strtok} calls made through this class.
     */
    private static final Object STRTOK_LOCK = new Object();

    /**
     * The {@code s1} of the first call of the current sequence; {@code null} before the first sequence. Kept reachable,
     * so that an automatic arena does not free it while C still points into it.
     */
    private static MemorySegment strtokS1;

    /**
     * The length of the string of {@link #strtokS1} at the first call; C never reads past its null character.
     */
    private static long strtokLength;

    /**
     * The thread of the first call of the current sequence.
     */
    private static Thread strtokThread;

    private static MemorySegment _strtok(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_strtok.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Breaks the string in {@code s1} into a sequence of tokens, each delimited by a character from the string in
     * {@code s2}, using C's {@code strtok}.
     * <p>
     * The first call of a sequence takes a non-{@code NULL} {@code s1}; each subsequent call takes
     * {@link MemorySegment#NULL} for {@code s1}, and continues from where the previous call stopped. {@code s2} may
     * differ from call to call. Each call overwrites the delimiter ending its token, in {@code s1}, with a null
     * character.
     * <p>
     * {@code strtok} keeps a pointer into {@code s1} in hidden static state of the C library, between calls:
     * <ul>
     *   <li>It is not thread-safe: the state is shared by every caller in the process, including native code and
     *   other libraries calling {@code strtok} directly. Calls through this method are serialized, and a subsequent
     *   call from a thread other than the first call's is rejected, as it is undefined in C.</li>
     *   <li>The segment of the first call must stay alive, and its string unchanged but for {@code strtok}'s own
     *   writes, until the sequence is no longer continued. This method keeps the segment reachable until the next
     *   sequence starts, and rejects a subsequent call once its scope is closed; a scope closed concurrently, during
     *   such a call, is not detected.</li>
     * </ul>
     *
     * @param s1 a segment holding a null-terminated string to break into tokens, starting a sequence; or
     *           {@link MemorySegment#NULL} to continue the current sequence.
     * @param s2 a segment holding a null-terminated string of the delimiters; not overlapping the string of
     *           {@code s1}.
     * @return a zero-length segment at the first character of the token, whose offset in the first call's {@code s1}
     *         is {@code result.address() - s1.address()}, and which is readable with
     *         {@code s1.asSlice(offset).getString(0)}; or {@link MemorySegment#NULL} if there is no token.
     * @throws IllegalArgumentException if {@code s1} has no null character within its bounds, or is read-only; if
     *                                  {@code s2} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds; or if the strings of the sequence's {@code s1} and of {@code s2}
     *                                  overlap.
     * @throws IllegalStateException    if {@code s1} is {@link MemorySegment#NULL} and no sequence was started through
     *                                  this method, or the first call's segment is no longer alive, or its string is
     *                                  no longer terminated where it was.
     * @throws WrongThreadException     if {@code s1} is {@link MemorySegment#NULL} and the current thread is not the
     *                                  thread of the sequence's first call.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment strtok(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        final long length2 = length(s2, "s2");
        synchronized (STRTOK_LOCK) {
            if (s1.equals(MemorySegment.NULL)) {
                if (strtokS1 == null) {
                    throw new IllegalStateException("no sequence of strtok calls was started");
                }
                if (strtokThread != Thread.currentThread()) {
                    throw new WrongThreadException(
                            "the sequence of strtok calls was started by another thread: " + strtokThread);
                }
                if (!strtokS1.scope().isAlive()) {
                    throw new IllegalStateException("the segment of the first strtok call is no longer alive");
                }
                if (strtokS1.get(ValueLayout.JAVA_BYTE, strtokLength) != 0) {
                    throw new IllegalStateException("the string of the first strtok call is no longer terminated");
                }
                requireDisjoint(strtokS1, strtokLength + 1L, s2, length2 + 1L);
                return _strtok(s1, s2);
            }
            final long length1 = length(s1, "s1");
            requireWritable(s1, "s1");
            requireDisjoint(s1, length1 + 1L, s2, length2 + 1L);
            final var result = _strtok(s1, s2);
            strtokS1 = s1;
            strtokLength = length1;
            strtokThread = Thread.currentThread();
            return result;
        }
    }

    // -------------------------------------------------------------------------------------------- 7.26.6 miscellaneous

    private static MemorySegment _memset(final MemorySegment s, final int c, final long n) throws Throwable {
        return (MemorySegment) _F_memset.HANDLE.invokeExact(s, c, n);
    }

    /**
     * Copies {@code c} (converted to an {@code unsigned char}) into each of the first {@code n} bytes of the specified
     * segment using C's {@code memset}.
     *
     * @param s the segment to fill; at least {@code n} bytes.
     * @param c the value to fill with; converted to an {@code unsigned char}.
     * @param n the number of bytes to fill; may be {@code 0}.
     * @return the value of {@code s}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; or if
     *                                  {@code s} is {@link MemorySegment#NULL}, smaller than {@code n} bytes, or
     *                                  read-only.
     * @throws Throwable                if the invocation fails.
     * @see #memset_explicit(MemorySegment, int, long)
     */
    public static MemorySegment memset(final MemorySegment s, final int c, final long n) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        requireWritable(requireBytes(s, n, "s"), "s");
        return _memset(s, c, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _memset_explicit(final MemorySegment s, final int c, final long n) throws Throwable {
        return (MemorySegment) _F_memset_explicit.HANDLE.invokeExact(s, c, n);
    }

    /**
     * Copies {@code c} (converted to an {@code unsigned char}) into each of the first {@code n} bytes of the specified
     * segment using C's {@code memset_explicit}; meant to make sensitive information stored in the segment
     * inaccessible, as the store is never elided.
     * <p>
     * A C23 function, missing from many C libraries, on which this method throws an {@link UnsatisfiedLinkError}; e.g.
     * macOS, glibc 2.41, and musl do not export it. {@code explicit_bzero} (glibc, musl) and {@code memset_s} (macOS)
     * serve the same purpose there.
     *
     * @param s the segment to fill; at least {@code n} bytes.
     * @param c the value to fill with; converted to an {@code unsigned char}.
     * @param n the number of bytes to fill; may be {@code 0}.
     * @return the value of {@code s}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is negative or greater than {@link _T_size_t#MAX}; or if
     *                                  {@code s} is {@link MemorySegment#NULL}, smaller than {@code n} bytes, or
     *                                  read-only.
     * @throws UnsatisfiedLinkError     if the C library has no {@code memset_explicit}.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment memset_explicit(final MemorySegment s, final int c, final long n) throws Throwable {
        _T_size_t.require_valid_size_t(n);
        requireWritable(requireBytes(s, n, "s"), "s");
        return _memset_explicit(s, c, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strerror(final int errnum) throws Throwable {
        return (MemorySegment) _F_strerror.HANDLE.invokeExact(errnum);
    }

    /**
     * Returns the message of the specified error number using C's {@code strerror}.
     *
     * @param errnum the error number; e.g. a captured {@code errno}.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the message. It must
     *         not be modified, and may be overwritten by a later call.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment strerror(final int errnum) throws Throwable {
        return _strerror(errnum);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _strlen(final MemorySegment s) throws Throwable {
        final long result = (long) _F_strlen.HANDLE.invokeExact(s);
        return result;
    }

    /**
     * Returns the length of the specified string, in bytes, not counting the terminating null character, using C's
     * {@code strlen}.
     *
     * @param s a segment holding a null-terminated string.
     * @return the number of bytes before the terminating null character.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long strlen(final MemorySegment s) throws Throwable {
        return _strlen(requireString(s, "s"));
    }

    /**
     * Returns the length of the specified string, in bytes of its UTF-8 encoding, not counting the terminating null character, using C's {@code strlen}.
     *
     * @param arena an arena for allocating the native copies of the strings.
     * @param s     the string; encoded as UTF-8.
     * @return the number of bytes before the terminating null character.
     * @throws Throwable if the invocation fails.
     */
    public static long strlen(final Arena arena, final String s) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        return _strlen(arena.allocateFrom(s));
    }

    /**
     * Returns the length of the specified string, in bytes of its UTF-8 encoding, not counting the terminating null character, using C's {@code strlen}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s the string; encoded as UTF-8.
     * @return the number of bytes before the terminating null character.
     * @throws Throwable if the invocation fails.
     */
    public static long strlen(final String s) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return strlen(arena, s);
        }
    }

    private Cstring() {
        throw new AssertionError("instantiation is not allowed");
    }
}
