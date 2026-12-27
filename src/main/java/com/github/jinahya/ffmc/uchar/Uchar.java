package com.github.jinahya.ffmc.uchar;

import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.stddef.Stddef;
import com.github.jinahya.ffmc.uchar.function._F_c16rtomb;
import com.github.jinahya.ffmc.uchar.function._F_c32rtomb;
import com.github.jinahya.ffmc.uchar.function._F_c8rtomb;
import com.github.jinahya.ffmc.uchar.function._F_mbrtoc16;
import com.github.jinahya.ffmc.uchar.function._F_mbrtoc32;
import com.github.jinahya.ffmc.uchar.function._F_mbrtoc8;
import com.github.jinahya.ffmc.uchar.macro._Values;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Objects;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.terminated;

/**
 * Functions from {@code <uchar.h>} (C23 §7.30, C11 §7.28); restartable conversions between multibyte characters and
 * UTF-8 ({@code char8_t}, C23), UTF-16 ({@code char16_t}), and UTF-32 ({@code char32_t}).
 * <p>
 * The multibyte encoding is that of the current C locale ({@code LC_CTYPE}), as set with {@code setlocale} of
 * {@code <locale.h>}. Note that the C locale of a JVM process is not the {@code "C"} locale: the Java launcher calls
 * {@code setlocale(LC_ALL, "")}, which takes it from the environment ({@code LC_ALL}, {@code LC_CTYPE},
 * {@code LANG}); e.g. {@code C.UTF-8} or {@code en_US.UTF-8}, in which the conversions are between UTF-8 and UTF-16
 * or UTF-32.
 * <p>
 * Each function takes a conversion state, {@code mbstate_t * ps}: a segment of {@link #mbstate_t()}, which is in the
 * initial conversion state when zero-filled (as {@link java.lang.foreign.Arena#allocate(MemoryLayout)} allocates
 * it); or {@link MemorySegment#NULL} for an internal state of the function, which is not required to avoid data races
 * with other calls of the same function, e.g. from another thread.
 * <p>
 * The functions return a {@code size_t}, as a Java {@code long} of its bit pattern (zero-extended from a 4-byte
 * {@code size_t}), as {@code Stdlib.mbstowcs} does; i.e. the special values {@code (size_t)-1} (an encoding error),
 * {@code (size_t)-2} (an incomplete multibyte character), and {@code (size_t)-3} (a stored character which consumed
 * no input) are {@link Stddef#MAX_SIZE_T}, {@code MAX_SIZE_T - 1}, and {@code MAX_SIZE_T - 2}; {@code -1L},
 * {@code -2L}, and {@code -3L} with an 8-byte {@code size_t}. They are not mapped to small negative numbers, so that
 * the results are those of C, and the same as those of the other {@code size_t} functions.
 * <p>
 * Availability (aarch64): glibc 2.41 has each function ({@code mbrtoc8} and {@code c8rtomb} since 2.36); musl 1.2.6
 * has {@code mbrtoc16}, {@code c16rtomb}, {@code mbrtoc32}, and {@code c32rtomb}; macOS (27) has none, nor
 * {@code <uchar.h>}. A function missing from the running C library throws an {@link UnsatisfiedLinkError}.
 * <p>
 * The values per C library ({@code sizeof(mbstate_t)}, {@code MB_LEN_MAX}) were taken by compiling a C program against
 * each library's headers; see {@link #mbstate_t()} and the {@code c*rtomb} functions.
 */
public final class Uchar {

    // ---------------------------------------------------------------------------------------------------- mbstate_t

    /**
     * Returns the layout of {@code mbstate_t}; an opaque type of a conversion state.
     * <p>
     * Allocate one with this layout, e.g. {@code arena.allocate(Uchar.mbstate_t())}, which zero-fills it; a
     * zero-filled {@code mbstate_t} is in the initial conversion state.
     *
     * @return the layout of {@code mbstate_t}; {@code 8} bytes, aligned to {@code 4}, on glibc and musl; {@code 128}
     *         bytes, aligned to {@code 8}, on macOS.
     * @throws UnsupportedOperationException if {@code mbstate_t} is not known for the current platform; see
     *                                       {@link Libc}.
     */
    public static MemoryLayout mbstate_t() {
        final var values = _Values.require("mbstate_t");
        return MemoryLayout.sequenceLayout(values.mbstateTBytes, ValueLayout.JAVA_BYTE)
                .withByteAlignment(values.mbstateTAlignment)
                .withName("mbstate_t");
    }

    // ------------------------------------------------------------------------------------------------------ checks

    /**
     * Checks that the specified segment is not read-only; as a downcall writes through the address of a read-only
     * segment as well.
     *
     * @param segment the segment to check.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     * @throws IllegalArgumentException if {@code segment} is read-only.
     */
    private static MemorySegment requireWritable(final MemorySegment segment, final String name) {
        if (segment.isReadOnly()) {
            throw new IllegalArgumentException(name + " is read-only");
        }
        return segment;
    }

    /**
     * Checks that the specified segment, C writes to unless {@code NULL}, is {@link MemorySegment#NULL}, or is
     * writable and of at least the specified number of bytes.
     *
     * @param segment the segment to check.
     * @param n       the number of bytes required.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     * @throws IllegalArgumentException if {@code segment} is smaller than {@code n} bytes or read-only.
     */
    private static MemorySegment requireNullOrWritable(final MemorySegment segment, final long n,
                                                       final String name) {
        if (Objects.requireNonNull(segment, () -> name + " is null").equals(MemorySegment.NULL)) {
            return segment;
        }
        return requireWritable(requireBytes(segment, n, name), name);
    }

    /**
     * Checks the specified conversion state; {@link MemorySegment#NULL}, or a writable segment of at least
     * {@code sizeof(mbstate_t)} bytes.
     *
     * @param ps the conversion state.
     * @return the {@code ps}.
     * @throws IllegalArgumentException      if {@code ps} is smaller than {@code mbstate_t} or read-only.
     * @throws UnsupportedOperationException if {@code ps} is not {@link MemorySegment#NULL}, and {@code mbstate_t} is
     *                                       not known for the current platform.
     */
    private static MemorySegment requireState(final MemorySegment ps) {
        if (Objects.requireNonNull(ps, "ps is null").equals(MemorySegment.NULL)) {
            return ps;
        }
        return requireNullOrWritable(ps, _Values.require("mbstate_t").mbstateTBytes, "ps");
    }

    /**
     * Checks the {@code s} of the {@code mbrtoc*} functions, of which C inspects at most {@code n} bytes, and never
     * past a null character, as a null byte completes the null character, and is never part of another multibyte
     * character.
     *
     * @param s the multibyte character; not {@link MemorySegment#NULL}.
     * @param n the maximum number of bytes to inspect.
     * @throws IllegalArgumentException if {@code s} is smaller than {@code n} bytes, and has no null character within
     *                                  its bounds.
     */
    private static void checkMultibyte(final MemorySegment s, final long n) {
        if (s.byteSize() < n && !terminated(s)) {
            throw new IllegalArgumentException(
                    "s has " + s.byteSize() + " byte(s), less than n(" + n + "), and no null character");
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _mbrtoc8(final MemorySegment pc8, final MemorySegment s, final long n,
                                 final MemorySegment ps) throws Throwable {
        final long result = (long) _F_mbrtoc8.HANDLE.invokeExact(pc8, s, n, ps);
        return result;
    }

    /**
     * Converts the multibyte character at the specified pointer to UTF-8 using C's {@code mbrtoc8}; i.e. stores a UTF-8
     * code unit, as {@code char8_t} (an {@code unsigned char}) is.
     * <p>
     * The multibyte encoding is that of the current C locale ({@code LC_CTYPE}). C inspects at most {@code n} bytes of
     * {@code s}, to complete the next multibyte character, including any shift sequences. A multibyte character which
     * needs more than one {@code char8_t} (e.g. a non-ASCII character, as 2 to 4 code units) is stored over successive
     * calls: the first stores the first {@code char8_t}, and returns the number of bytes consumed; each next one stores
     * the next {@code char8_t} without consuming any input, and returns {@code (size_t)-3}.
     * <p>
     * {@code mbrtoc8} is new in C23; it is in glibc since 2.36, and not in musl (1.2.6) or macOS. On a C library
     * without it, an {@link UnsatisfiedLinkError} is thrown; see {@code Handles.available}.
     *
     * @param pc8 a segment of at least 1 byte to store the {@code char8_t} into; or {@link MemorySegment#NULL}. Ignored
     *            if {@code s} is {@link MemorySegment#NULL}.
     * @param s   the multibyte character, of which at most {@code n} bytes are inspected; or {@link
     *            MemorySegment#NULL}, which is equivalent to {@code mbrtoc8(NULL, "", 1, ps)}, to reset the conversion
     *            state.
     * @param n   the maximum number of bytes of {@code s} to inspect; e.g. {@code MB_CUR_MAX}.
     * @param ps  the conversion state, of {@link #mbstate_t()}; or {@link MemorySegment#NULL} for an internal state of
     *            the function, which is not required to avoid data races.
     * @return as a {@code size_t} (see {@link Uchar}): {@code 0} if the next {@code n} or fewer bytes complete the
     *         null character (which is stored); the number of bytes, between {@code 1} and {@code n}, which
     *         complete a valid multibyte character (whose first {@code char8_t} is stored); {@code (size_t)-3} if
     *         the next {@code char8_t} of a previous character was stored, consuming no input; {@code (size_t)-2}
     *         if the {@code n} bytes are an incomplete, but potentially valid, multibyte character (nothing is
     *         stored); or {@code (size_t)-1} on an encoding error (nothing is stored, {@code errno} is
     *         {@code EILSEQ}, and the conversion state is unspecified).
     * @throws IllegalArgumentException      if {@code n} is not a valid {@code size_t}; {@code pc8} is smaller than 1
     *                                       byte or read-only; {@code s} is smaller than {@code n} bytes and has no
     *                                       null character within its bounds; or {@code ps} is smaller than {@code
     *                                       mbstate_t} or read-only.
     * @throws UnsupportedOperationException if {@code ps} is not {@link MemorySegment#NULL}, and {@code mbstate_t}
     *                                       is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long mbrtoc8(final MemorySegment pc8, final MemorySegment s, final long n,
                               final MemorySegment ps) throws Throwable {
        Stddef.requireValidSize_t(n);
        // even with s NULL, C may store a pending code unit of a character converted before
        requireNullOrWritable(Objects.requireNonNull(pc8, "pc8 is null"), 1L, "pc8");
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            checkMultibyte(s, n);
        }
        return _mbrtoc8(pc8, s, n, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _c8rtomb(final MemorySegment s, final byte c8, final MemorySegment ps) throws Throwable {
        final long result = (long) _F_c8rtomb.HANDLE.invokeExact(s, c8, ps);
        return result;
    }

    /**
     * Converts the specified UTF-8 code unit to a multibyte character, stored into the specified array, using C's
     * {@code c8rtomb}.
     * <p>
     * The multibyte encoding is that of the current C locale ({@code LC_CTYPE}). C stores at most {@code MB_CUR_MAX}
     * bytes, including any shift sequences; as {@code MB_CUR_MAX} changes with the locale, possibly from another
     * thread, {@code s} must be at least {@code MB_LEN_MAX} bytes ({@code 16} on glibc, {@code 4} on musl, {@code 6} on
     * macOS), which no locale exceeds. No null character is stored after the multibyte character, unless {@code c8} is
     * the null character. A character which needs more than one {@code char8_t} (a non-ASCII character, as 2 to 4 code
     * units) is given over successive calls: each but the last stores nothing, and returns {@code 0}; the state is kept
     * in {@code ps}.
     * <p>
     * {@code c8rtomb} is new in C23; it is in glibc since 2.36, and not in musl (1.2.6) or macOS. On a C library
     * without it, an {@link UnsatisfiedLinkError} is thrown; see {@code Handles.available}.
     *
     * @param s  the array to store the multibyte character into; at least {@code MB_LEN_MAX} bytes. Or {@link
     *           MemorySegment#NULL}, which is equivalent to {@code c8rtomb(buf, 0, ps)} with an internal buffer, to
     *           reset the conversion state.
     * @param c8 the {@code char8_t}; a UTF-8 code unit.
     * @param ps the conversion state, of {@link #mbstate_t()}; or {@link MemorySegment#NULL} for an internal state of
     *           the function, which is not required to avoid data races.
     * @return as a {@code size_t} (see {@link Uchar}): the number of bytes stored, including any shift sequences;
     *         or {@code (size_t)-1} if {@code c8} is not valid (an encoding error: {@code errno} is
     *         {@code EILSEQ}, and the conversion state is unspecified).
     * @throws IllegalArgumentException      if {@code s} is smaller than {@code MB_LEN_MAX} bytes or read-only, or
     *                                       {@code ps} is smaller than {@code mbstate_t} or read-only.
     * @throws UnsupportedOperationException if {@code MB_LEN_MAX} (with {@code s} not {@link MemorySegment#NULL}) or
     *                                       {@code mbstate_t} (with {@code ps} not {@link MemorySegment#NULL}) is not
     *                                       known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long c8rtomb(final MemorySegment s, final byte c8, final MemorySegment ps) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        if (!s.equals(MemorySegment.NULL)) {
            requireWritable(requireBytes(s, _Values.require("MB_LEN_MAX").mbLenMax, "s"), "s");
        }
        return _c8rtomb(s, c8, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _mbrtoc16(final MemorySegment pc16, final MemorySegment s, final long n,
                                  final MemorySegment ps) throws Throwable {
        final long result = (long) _F_mbrtoc16.HANDLE.invokeExact(pc16, s, n, ps);
        return result;
    }

    /**
     * Converts the multibyte character at the specified pointer to UTF-16 using C's {@code mbrtoc16}; i.e. stores a
     * UTF-16 code unit, as {@code char16_t} (a {@code uint_least16_t}, 2 bytes on each C library known) is.
     * <p>
     * The multibyte encoding is that of the current C locale ({@code LC_CTYPE}). C inspects at most {@code n} bytes of
     * {@code s}, to complete the next multibyte character, including any shift sequences. A multibyte character which
     * needs more than one {@code char16_t} (e.g. a supplementary character, as a surrogate pair) is stored over
     * successive calls: the first stores the first {@code char16_t}, and returns the number of bytes consumed; each
     * next one stores the next {@code char16_t} without consuming any input, and returns {@code (size_t)-3}.
     * <p>
     * {@code mbrtoc16} is in glibc and musl, but not in macOS. On a C library without it, an {@link
     * UnsatisfiedLinkError} is thrown; see {@code Handles.available}.
     *
     * @param pc16 a segment of at least 2 bytes to store the {@code char16_t} into; or {@link MemorySegment#NULL}.
     *             Ignored if {@code s} is {@link MemorySegment#NULL}.
     * @param s    the multibyte character, of which at most {@code n} bytes are inspected; or {@link
     *             MemorySegment#NULL}, which is equivalent to {@code mbrtoc16(NULL, "", 1, ps)}, to reset the
     *             conversion state.
     * @param n    the maximum number of bytes of {@code s} to inspect; e.g. {@code MB_CUR_MAX}.
     * @param ps   the conversion state, of {@link #mbstate_t()}; or {@link MemorySegment#NULL} for an internal state of
     *             the function, which is not required to avoid data races.
     * @return as a {@code size_t} (see {@link Uchar}): {@code 0} if the next {@code n} or fewer bytes complete the
     *         null character (which is stored); the number of bytes, between {@code 1} and {@code n}, which
     *         complete a valid multibyte character (whose first {@code char16_t} is stored); {@code (size_t)-3} if
     *         the next {@code char16_t} of a previous character was stored, consuming no input; {@code (size_t)-2}
     *         if the {@code n} bytes are an incomplete, but potentially valid, multibyte character (nothing is
     *         stored); or {@code (size_t)-1} on an encoding error (nothing is stored, {@code errno} is
     *         {@code EILSEQ}, and the conversion state is unspecified).
     * @throws IllegalArgumentException      if {@code n} is not a valid {@code size_t}; {@code pc16} is smaller than 2
     *                                       bytes or read-only; {@code s} is smaller than {@code n} bytes and has no
     *                                       null character within its bounds; or {@code ps} is smaller than {@code
     *                                       mbstate_t} or read-only.
     * @throws UnsupportedOperationException if {@code ps} is not {@link MemorySegment#NULL}, and {@code mbstate_t}
     *                                       is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long mbrtoc16(final MemorySegment pc16, final MemorySegment s, final long n,
                                final MemorySegment ps) throws Throwable {
        Stddef.requireValidSize_t(n);
        // even with s NULL, C may store a pending code unit of a character converted before
        requireNullOrWritable(Objects.requireNonNull(pc16, "pc16 is null"), 2L, "pc16");
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            checkMultibyte(s, n);
        }
        return _mbrtoc16(pc16, s, n, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _c16rtomb(final MemorySegment s, final char c16, final MemorySegment ps) throws Throwable {
        final long result = (long) _F_c16rtomb.HANDLE.invokeExact(s, c16, ps);
        return result;
    }

    /**
     * Converts the specified UTF-16 code unit to a multibyte character, stored into the specified array, using C's
     * {@code c16rtomb}.
     * <p>
     * The multibyte encoding is that of the current C locale ({@code LC_CTYPE}). C stores at most {@code MB_CUR_MAX}
     * bytes, including any shift sequences; as {@code MB_CUR_MAX} changes with the locale, possibly from another
     * thread, {@code s} must be at least {@code MB_LEN_MAX} bytes ({@code 16} on glibc, {@code 4} on musl, {@code 6} on
     * macOS), which no locale exceeds. No null character is stored after the multibyte character, unless {@code c16} is
     * the null character. A character which needs more than one {@code char16_t} (a supplementary character, as a
     * surrogate pair) is given over successive calls: each but the last stores nothing, and returns {@code 0}; the
     * state is kept in {@code ps}.
     * <p>
     * {@code c16rtomb} is in glibc and musl, but not in macOS. On a C library without it, an {@link
     * UnsatisfiedLinkError} is thrown; see {@code Handles.available}.
     *
     * @param s   the array to store the multibyte character into; at least {@code MB_LEN_MAX} bytes. Or {@link
     *            MemorySegment#NULL}, which is equivalent to {@code c16rtomb(buf, 0, ps)} with an internal buffer, to
     *            reset the conversion state.
     * @param c16 the {@code char16_t}; a UTF-16 code unit.
     * @param ps  the conversion state, of {@link #mbstate_t()}; or {@link MemorySegment#NULL} for an internal state of
     *            the function, which is not required to avoid data races.
     * @return as a {@code size_t} (see {@link Uchar}): the number of bytes stored, including any shift sequences;
     *         or {@code (size_t)-1} if {@code c16} is not valid (an encoding error: {@code errno} is
     *         {@code EILSEQ}, and the conversion state is unspecified).
     * @throws IllegalArgumentException      if {@code s} is smaller than {@code MB_LEN_MAX} bytes or read-only, or
     *                                       {@code ps} is smaller than {@code mbstate_t} or read-only.
     * @throws UnsupportedOperationException if {@code MB_LEN_MAX} (with {@code s} not {@link MemorySegment#NULL}) or
     *                                       {@code mbstate_t} (with {@code ps} not {@link MemorySegment#NULL}) is not
     *                                       known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long c16rtomb(final MemorySegment s, final char c16, final MemorySegment ps) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        if (!s.equals(MemorySegment.NULL)) {
            requireWritable(requireBytes(s, _Values.require("MB_LEN_MAX").mbLenMax, "s"), "s");
        }
        return _c16rtomb(s, c16, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _mbrtoc32(final MemorySegment pc32, final MemorySegment s, final long n,
                                  final MemorySegment ps) throws Throwable {
        final long result = (long) _F_mbrtoc32.HANDLE.invokeExact(pc32, s, n, ps);
        return result;
    }

    /**
     * Converts the multibyte character at the specified pointer to UTF-32 using C's {@code mbrtoc32}; i.e. stores a
     * UTF-32 code unit, i.e. a Unicode code point, as {@code char32_t} (a {@code uint_least32_t}, 4 bytes on each C
     * library known) is.
     * <p>
     * The multibyte encoding is that of the current C locale ({@code LC_CTYPE}). C inspects at most {@code n} bytes of
     * {@code s}, to complete the next multibyte character, including any shift sequences.
     * <p>
     * {@code mbrtoc32} is in glibc and musl, but not in macOS. On a C library without it, an {@link
     * UnsatisfiedLinkError} is thrown; see {@code Handles.available}.
     *
     * @param pc32 a segment of at least 4 bytes to store the {@code char32_t} into; or {@link MemorySegment#NULL}.
     *             Ignored if {@code s} is {@link MemorySegment#NULL}.
     * @param s    the multibyte character, of which at most {@code n} bytes are inspected; or {@link
     *             MemorySegment#NULL}, which is equivalent to {@code mbrtoc32(NULL, "", 1, ps)}, to reset the
     *             conversion state.
     * @param n    the maximum number of bytes of {@code s} to inspect; e.g. {@code MB_CUR_MAX}.
     * @param ps   the conversion state, of {@link #mbstate_t()}; or {@link MemorySegment#NULL} for an internal state of
     *             the function, which is not required to avoid data races.
     * @return as a {@code size_t} (see {@link Uchar}): {@code 0} if the next {@code n} or fewer bytes complete the
     *         null character (which is stored); the number of bytes, between {@code 1} and {@code n}, which
     *         complete a valid multibyte character (whose first {@code char32_t} is stored); {@code (size_t)-3} if
     *         the next {@code char32_t} of a previous character was stored, consuming no input; {@code (size_t)-2}
     *         if the {@code n} bytes are an incomplete, but potentially valid, multibyte character (nothing is
     *         stored); or {@code (size_t)-1} on an encoding error (nothing is stored, {@code errno} is
     *         {@code EILSEQ}, and the conversion state is unspecified).
     * @throws IllegalArgumentException      if {@code n} is not a valid {@code size_t}; {@code pc32} is smaller than 4
     *                                       bytes or read-only; {@code s} is smaller than {@code n} bytes and has no
     *                                       null character within its bounds; or {@code ps} is smaller than {@code
     *                                       mbstate_t} or read-only.
     * @throws UnsupportedOperationException if {@code ps} is not {@link MemorySegment#NULL}, and {@code mbstate_t}
     *                                       is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long mbrtoc32(final MemorySegment pc32, final MemorySegment s, final long n,
                                final MemorySegment ps) throws Throwable {
        Stddef.requireValidSize_t(n);
        Objects.requireNonNull(pc32, "pc32 is null");
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireNullOrWritable(pc32, 4L, "pc32");
            checkMultibyte(s, n);
        }
        return _mbrtoc32(pc32, s, n, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _c32rtomb(final MemorySegment s, final int c32, final MemorySegment ps) throws Throwable {
        final long result = (long) _F_c32rtomb.HANDLE.invokeExact(s, c32, ps);
        return result;
    }

    /**
     * Converts the specified UTF-32 code point to a multibyte character, stored into the specified array, using C's
     * {@code c32rtomb}.
     * <p>
     * The multibyte encoding is that of the current C locale ({@code LC_CTYPE}). C stores at most {@code MB_CUR_MAX}
     * bytes, including any shift sequences; as {@code MB_CUR_MAX} changes with the locale, possibly from another
     * thread, {@code s} must be at least {@code MB_LEN_MAX} bytes ({@code 16} on glibc, {@code 4} on musl, {@code 6} on
     * macOS), which no locale exceeds. No null character is stored after the multibyte character, unless {@code c32} is
     * the null character.
     * <p>
     * {@code c32rtomb} is in glibc and musl, but not in macOS. On a C library without it, an {@link
     * UnsatisfiedLinkError} is thrown; see {@code Handles.available}.
     *
     * @param s   the array to store the multibyte character into; at least {@code MB_LEN_MAX} bytes. Or {@link
     *            MemorySegment#NULL}, which is equivalent to {@code c32rtomb(buf, 0, ps)} with an internal buffer, to
     *            reset the conversion state.
     * @param c32 the {@code char32_t}; a Unicode code point.
     * @param ps  the conversion state, of {@link #mbstate_t()}; or {@link MemorySegment#NULL} for an internal state of
     *            the function, which is not required to avoid data races.
     * @return as a {@code size_t} (see {@link Uchar}): the number of bytes stored, including any shift sequences;
     *         or {@code (size_t)-1} if {@code c32} is not valid (an encoding error: {@code errno} is
     *         {@code EILSEQ}, and the conversion state is unspecified).
     * @throws IllegalArgumentException      if {@code s} is smaller than {@code MB_LEN_MAX} bytes or read-only, or
     *                                       {@code ps} is smaller than {@code mbstate_t} or read-only.
     * @throws UnsupportedOperationException if {@code MB_LEN_MAX} (with {@code s} not {@link MemorySegment#NULL}) or
     *                                       {@code mbstate_t} (with {@code ps} not {@link MemorySegment#NULL}) is not
     *                                       known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long c32rtomb(final MemorySegment s, final int c32, final MemorySegment ps) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        if (!s.equals(MemorySegment.NULL)) {
            requireWritable(requireBytes(s, _Values.require("MB_LEN_MAX").mbLenMax, "s"), "s");
        }
        return _c32rtomb(s, c32, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private Uchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
