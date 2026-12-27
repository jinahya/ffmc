package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Segments;
import com.github.jinahya.ffmc.stddef.Stddef;
import com.github.jinahya.ffmc.wchar.function._F_btowc;
import com.github.jinahya.ffmc.wchar.function._F_fgetwc;
import com.github.jinahya.ffmc.wchar.function._F_fgetws;
import com.github.jinahya.ffmc.wchar.function._F_fputwc;
import com.github.jinahya.ffmc.wchar.function._F_fputws;
import com.github.jinahya.ffmc.wchar.function._F_fwide;
import com.github.jinahya.ffmc.wchar.function._F_fwprintf;
import com.github.jinahya.ffmc.wchar.function._F_fwscanf;
import com.github.jinahya.ffmc.wchar.function._F_getwc;
import com.github.jinahya.ffmc.wchar.function._F_getwchar;
import com.github.jinahya.ffmc.wchar.function._F_mbrlen;
import com.github.jinahya.ffmc.wchar.function._F_mbrtowc;
import com.github.jinahya.ffmc.wchar.function._F_mbsinit;
import com.github.jinahya.ffmc.wchar.function._F_mbsrtowcs;
import com.github.jinahya.ffmc.wchar.function._F_putwc;
import com.github.jinahya.ffmc.wchar.function._F_putwchar;
import com.github.jinahya.ffmc.wchar.function._F_swprintf;
import com.github.jinahya.ffmc.wchar.function._F_swscanf;
import com.github.jinahya.ffmc.wchar.function._F_ungetwc;
import com.github.jinahya.ffmc.wchar.function._F_wcrtomb;
import com.github.jinahya.ffmc.wchar.function._F_wcscat;
import com.github.jinahya.ffmc.wchar.function._F_wcschr;
import com.github.jinahya.ffmc.wchar.function._F_wcscmp;
import com.github.jinahya.ffmc.wchar.function._F_wcscoll;
import com.github.jinahya.ffmc.wchar.function._F_wcscpy;
import com.github.jinahya.ffmc.wchar.function._F_wcscspn;
import com.github.jinahya.ffmc.wchar.function._F_wcsftime;
import com.github.jinahya.ffmc.wchar.function._F_wcslen;
import com.github.jinahya.ffmc.wchar.function._F_wcsncat;
import com.github.jinahya.ffmc.wchar.function._F_wcsncmp;
import com.github.jinahya.ffmc.wchar.function._F_wcsncpy;
import com.github.jinahya.ffmc.wchar.function._F_wcspbrk;
import com.github.jinahya.ffmc.wchar.function._F_wcsrchr;
import com.github.jinahya.ffmc.wchar.function._F_wcsrtombs;
import com.github.jinahya.ffmc.wchar.function._F_wcsspn;
import com.github.jinahya.ffmc.wchar.function._F_wcsstr;
import com.github.jinahya.ffmc.wchar.function._F_wcstod;
import com.github.jinahya.ffmc.wchar.function._F_wcstof;
import com.github.jinahya.ffmc.wchar.function._F_wcstok;
import com.github.jinahya.ffmc.wchar.function._F_wcstol;
import com.github.jinahya.ffmc.wchar.function._F_wcstoll;
import com.github.jinahya.ffmc.wchar.function._F_wcstoul;
import com.github.jinahya.ffmc.wchar.function._F_wcstoull;
import com.github.jinahya.ffmc.wchar.function._F_wcsxfrm;
import com.github.jinahya.ffmc.wchar.function._F_wctob;
import com.github.jinahya.ffmc.wchar.function._F_wmemchr;
import com.github.jinahya.ffmc.wchar.function._F_wmemcmp;
import com.github.jinahya.ffmc.wchar.function._F_wmemcpy;
import com.github.jinahya.ffmc.wchar.function._F_wmemmove;
import com.github.jinahya.ffmc.wchar.function._F_wmemset;
import com.github.jinahya.ffmc.wchar.function._F_wprintf;
import com.github.jinahya.ffmc.wchar.function._F_wscanf;
import com.github.jinahya.ffmc.wchar.macro._Values;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;
import org.jspecify.annotations.Nullable;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireScanfArgs;
import static com.github.jinahya.ffmc.internal.Segments.requireNonNULL;

/**
 * Functions from {@code <wchar.h>}.
 * <p>
 * A wide string is an array of {@code wchar_t} ({@link Handles#WCHAR_T}; 4 bytes on glibc, musl, and macOS) terminated
 * by a null wide character; {@link #allocateFrom(Arena, String)} makes one of a Java {@link String}, and
 * {@link #getString(MemorySegment)} reads one. Counts such as {@code n} of {@code wcsncpy} are in wide characters, not
 * bytes.
 * <p>
 * As {@link com.github.jinahya.ffmc.string.Cstring Cstring} does, the functions check what C reads and writes against
 * the bounds of the segments, and throw an {@link IllegalArgumentException} instead of reading or writing past them: a
 * wide string must have its null wide character within its segment, and an array must be large enough for what C reads
 * or writes. A pointer received from C is a zero-length segment; give it its size with
 * {@link MemorySegment#reinterpret(long)} first. A segment C writes to must not be
 * {@linkplain MemorySegment#isReadOnly() read-only}. Where C leaves copying between overlapping objects undefined
 * ({@code wcscpy}, {@code wcsncpy}, {@code wmemcpy}, {@code wcscat}, {@code wcsncat}, {@code wcsxfrm},
 * {@code wcsftime}, {@code wcstok}), the bytes C accesses in each argument must not overlap; use
 * {@link #wmemmove(MemorySegment, MemorySegment, long) wmemmove} for overlapping copies.
 * <p>
 * A function returning a pointer into an argument (e.g. {@code s1} of {@code wcscpy}, or the located wide character
 * of {@code wcschr}) returns C's result as given: a zero-length segment, or {@link MemorySegment#NULL}. The index of a
 * located wide character in the searched segment {@code s} is
 * {@code (result.address() - s.address()) / Handles.WCHAR_T.byteSize()}.
 * <p>
 * The conversions between multibyte and wide characters, the wide stream functions, and {@code wcscoll},
 * {@code wcsxfrm}, and {@code wcsftime} depend on the current C locale; the JVM calls {@code setlocale(LC_ALL, "")} at
 * startup, which selects the locale of the environment (e.g. {@code LANG}).
 * <p>
 * Not bound are the functions taking a {@code va_list} ({@code vfwprintf}, {@code vfwscanf}, {@code vswprintf},
 * {@code vswscanf}, {@code vwprintf}, {@code vwscanf}), {@code wcstold} ({@code long double}), the decimal
 * {@code wcstod32}, {@code wcstod64}, and {@code wcstod128}, and the optional Annex K functions.
 *
 * @see Macro
 */
public final class Wchar {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <wchar.h>}.
     * <p>
     * Not included are {@code NULL} ({@link MemorySegment#NULL}), {@code __STDC_VERSION_WCHAR_H__}, and
     * {@code WCHAR_MIN}, {@code WCHAR_MAX}, and {@code WCHAR_WIDTH} (of {@code <stdint.h>}; whether {@code wchar_t} is
     * signed depends on the architecture, e.g. unsigned on aarch64 Linux, and signed on x86_64 Linux and on macOS).
     */
    public static final class Macro {

        /**
         * Returns the value of {@code WEOF}, as a Java {@code int}; a {@code wint_t} value that does not correspond to
         * any member of the extended character set, returned by several functions to indicate end-of-file, or an
         * error.
         *
         * @return the value of {@code WEOF}; {@code -1}, which is the bits of {@code 0xFFFFFFFFu} on glibc and musl,
         *         and of {@code -1} on macOS.
         */
        public static int WEOF() {
            return -1;
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // ----------------------------------------------------------------------------------------------------------- types

    /**
     * Returns the layout of {@code wint_t}; 4 bytes on glibc, musl, and macOS. It is signed on macOS, and unsigned on
     * glibc and musl; a Java {@code int} holds its bits either way.
     *
     * @return the layout of {@code wint_t}.
     */
    public static ValueLayout.OfInt wint_t() {
        return _T_wint_t.LAYOUT;
    }

    /**
     * Returns the layout of {@code mbstate_t}; the conversion state of the restartable conversion functions.
     * <p>
     * {@code mbstate_t} is opaque; a zero-valued one describes the initial conversion state. Allocate one with this
     * layout, e.g. {@code arena.allocate(Wchar.mbstate_t())}, which zeroes it. The size and alignment were measured per
     * C library; see the class description of {@code _Values} in the sources.
     *
     * @return the layout of {@code mbstate_t}; {@code 8} bytes aligned to {@code 4} on glibc and musl, {@code 128}
     *         bytes aligned to {@code 8} on macOS.
     * @throws UnsupportedOperationException if the size is not known for the current platform.
     */
    public static MemoryLayout mbstate_t() {
        final var values = _Values.require("mbstate_t");
        return MemoryLayout.sequenceLayout(values.mbstateT, ValueLayout.JAVA_BYTE)
                .withByteAlignment(values.mbstateTAlignment)
                .withName("mbstate_t");
    }

    // -------------------------------------------------------------------------------------------------- wide strings

    /**
     * The size of {@code wchar_t}, in bytes.
     */
    private static final long WCHAR_BYTES = Handles.WCHAR_T.byteSize();

    /**
     * The layout to read a 4-byte {@code wchar_t} at any address.
     */
    private static final ValueLayout.OfInt WCHAR = ValueLayout.JAVA_INT_UNALIGNED;

    /**
     * Returns the charset of a 4-byte {@code wchar_t} holding UTF-32 code points, in the native byte order.
     *
     * @return the charset of the wide strings.
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     */
    private static Charset charset() {
        requireWchar4();
        return ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
               ? StandardCharsets.UTF_32LE
               : StandardCharsets.UTF_32BE;
    }

    private static void requireWchar4() {
        if (WCHAR_BYTES != Integer.BYTES) {
            throw new UnsupportedOperationException("unsupported size of wchar_t: " + WCHAR_BYTES);
        }
    }

    /**
     * Allocates a wide string of the specified string, terminated by a null wide character.
     * <p>
     * The string is encoded as UTF-32, in the native byte order; which assumes that {@code wchar_t} values are Unicode
     * code points, as they are on glibc, musl, and macOS in UTF-8 locales (and on glibc and musl in any locale, as they
     * define {@code __STDC_ISO_10646__}). An unpaired surrogate is replaced with {@code '?'}. The segment is aligned
     * to {@code wchar_t}.
     *
     * @param arena the arena to allocate with.
     * @param s     the string.
     * @return a segment of {@code (s.codePointCount + 1) * sizeof(wchar_t)} bytes holding the wide string.
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     */
    public static MemorySegment allocateFrom(final Arena arena, final String s) {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        final byte[] bytes = Segments.requireNoNul(s).getBytes(charset());
        final var segment = arena.allocate(bytes.length + WCHAR_BYTES, WCHAR_BYTES); // zeroed; so terminated
        MemorySegment.copy(bytes, 0, segment, ValueLayout.JAVA_BYTE, 0L, bytes.length);
        return segment;
    }

    /**
     * Reads the wide string in the specified segment, up to its null wide character, as a Java string.
     * <p>
     * The wide characters are decoded as UTF-32, in the native byte order; see {@link #allocateFrom(Arena, String)}.
     * A value which is not a Unicode code point is replaced with {@code U+FFFD}.
     *
     * @param s a segment holding a wide string.
     * @return the string.
     * @throws IllegalArgumentException      if {@code s} is {@link MemorySegment#NULL}, or has no null wide character
     *                                       within its bounds.
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     */
    public static String getString(final MemorySegment s) {
        final long length = length(s, "s");
        // not with a UTF-32 decoder, which would take a leading U+FEFF for a byte order mark
        final var builder = new StringBuilder(Math.toIntExact(length));
        for (long i = 0L; i < length; i++) {
            final int c = s.getAtIndex(ValueLayout.JAVA_INT_UNALIGNED, i);
            final boolean scalar = Character.isValidCodePoint(c) && (c < 0xD800 || c > 0xDFFF);
            builder.appendCodePoint(scalar ? c : 0xFFFD);
        }
        return builder.toString();
    }

    // ---------------------------------------------------------------------------------------------------------- checks

    /**
     * Returns the index of the first occurrence of the specified wide character in the first {@code limit} wide
     * characters of the specified segment, or in all of it if smaller.
     *
     * @param s     the segment to search.
     * @param limit the maximum number of wide characters to search.
     * @param c     the wide character to find.
     * @return the index, in wide characters, of the first {@code c}; {@code -1L} if not found.
     */
    private static long indexOf(final MemorySegment s, final long limit, final int c) {
        requireWchar4();
        final long end = Math.min(limit, s.byteSize() / WCHAR_BYTES);
        for (long i = 0L; i < end; i++) {
            if (s.get(WCHAR, i * WCHAR_BYTES) == c) {
                return i;
            }
        }
        return -1L;
    }

    /**
     * Checks that the specified segment holds a wide string, and returns its length.
     *
     * @param s    the segment to check.
     * @param name the name of the parameter, for messages.
     * @return the number of wide characters before the first null wide character of {@code s}.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null wide character
     *                                  within its bounds.
     */
    private static long length(final MemorySegment s, final String name) {
        final long length = indexOf(requireNonNULL(s, name), Long.MAX_VALUE, 0);
        if (length < 0L) {
            throw new IllegalArgumentException(
                    name + " has no null wide character within its " + s.byteSize() + " byte(s)");
        }
        return length;
    }

    /**
     * Checks that the specified segment holds a wide string.
     *
     * @param s    the segment to check.
     * @param name the name of the parameter, for messages.
     * @return the {@code s}.
     */
    private static MemorySegment requireWideString(final MemorySegment s, final String name) {
        length(s, name);
        return s;
    }

    /**
     * Returns the number of bytes of the specified number of wide characters.
     *
     * @param n    the number of wide characters; a valid {@code size_t}.
     * @param name the name of the parameter, for messages.
     * @return {@code n * sizeof(wchar_t)}.
     * @throws IllegalArgumentException if the product overflows.
     */
    private static long bytes(final long n, final String name) {
        try {
            return Math.multiplyExact(n, WCHAR_BYTES);
        } catch (final ArithmeticException ae) {
            throw new IllegalArgumentException(name + "(" + n + ") * sizeof(wchar_t) overflows", ae);
        }
    }

    /**
     * Checks the specified number of wide characters is a valid {@code size_t}, and returns its number of bytes.
     *
     * @param n    the number of wide characters.
     * @param name the name of the parameter, for messages.
     * @return {@code n * sizeof(wchar_t)}.
     */
    private static long validBytes(final long n, final String name) {
        Stddef.requireValidSize_t(n);
        return bytes(n, name);
    }

    /**
     * Checks that the specified segment holds an array of which C reads not more than {@code n} wide characters, up to
     * and including the first null wide character. Returns the number of wide characters before the first null wide
     * character, or {@code n}.
     *
     * @param s    the segment to check.
     * @param n    the maximum number of wide characters C reads; already checked.
     * @param name the name of the parameter, for messages.
     * @return the number of wide characters before the first null wide character within the first {@code n}; or
     *         {@code n}.
     */
    private static long wcsnlen(final MemorySegment s, final long n, final String name) {
        final long index = indexOf(requireNonNULL(s, name), n, 0);
        if (index >= 0L) {
            return index;
        }
        requireBytes(s, bytes(n, name), name);
        return n;
    }

    /**
     * Checks that the specified segment holds a byte array of which C reads not more than {@code n} bytes, up to and
     * including the first null byte; which no multibyte character contains.
     *
     * @param s    the segment to check.
     * @param n    the maximum number of bytes C reads; already checked.
     * @param name the name of the parameter, for messages.
     * @return the {@code s}.
     */
    private static MemorySegment requireMultibyte(final MemorySegment s, final long n, final String name) {
        final long end = Math.min(n, requireNonNULL(s, name).byteSize());
        for (long i = 0L; i < end; i++) {
            if (s.get(ValueLayout.JAVA_BYTE, i) == 0) {
                return s;
            }
        }
        return requireBytes(s, n, name);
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
     * Checks that the specified segment, to which C writes, has at least {@code n} bytes and is not read-only.
     *
     * @param s    the segment to check.
     * @param n    the number of bytes required.
     * @param name the name of the parameter, for messages.
     * @return the {@code s}.
     */
    private static MemorySegment requireWritableBytes(final MemorySegment s, final long n, final String name) {
        return requireWritable(requireBytes(s, n, name), name);
    }

    /**
     * Checks that the first {@code n1} bytes of {@code s1} and the first {@code n2} bytes of {@code s2} do not
     * overlap.
     *
     * @param s1    the first segment.
     * @param n1    the number of bytes accessed in {@code s1}.
     * @param name1 the name of {@code s1}, for messages.
     * @param s2    the second segment.
     * @param n2    the number of bytes accessed in {@code s2}.
     * @param name2 the name of {@code s2}, for messages.
     * @throws IllegalArgumentException if the bytes overlap.
     */
    private static void requireDisjoint(final MemorySegment s1, final long n1, final String name1,
                                        final MemorySegment s2, final long n2, final String name2) {
        if (n1 <= 0L || n2 <= 0L || !s1.isNative() || !s2.isNative()) {
            return; // nothing accessed; or a heap segment, which the linker rejects anyway
        }
        final long a1 = s1.address();
        final long a2 = s2.address();
        if (a1 < a2 + n2 && a2 < a1 + n1) {
            throw new IllegalArgumentException(
                    name1 + "(" + n1 + " byte(s) at 0x" + Long.toHexString(a1) + ") and " + name2 + "(" + n2
                    + " byte(s) at 0x" + Long.toHexString(a2) + ") overlap");
        }
    }

    private static void requireDisjoint(final MemorySegment s1, final long n1, final MemorySegment s2,
                                        final long n2) {
        requireDisjoint(s1, n1, "s1", s2, n2, "s2");
    }

    /**
     * Checks a {@code FILE *}.
     *
     * @param stream the stream.
     * @return the {@code stream}.
     */
    private static MemorySegment requireStream(final MemorySegment stream) {
        return requireNonNULL(stream, "stream");
    }

    /**
     * Checks an {@code mbstate_t *}, to which C writes; {@link MemorySegment#NULL} for the function's internal state.
     *
     * @param ps the segment to check.
     * @return the {@code ps}.
     */
    private static MemorySegment requireState(final MemorySegment ps) {
        if (Objects.requireNonNull(ps, "ps is null").equals(MemorySegment.NULL)) {
            return ps;
        }
        return requireWritableBytes(ps, mbstate_t().byteSize(), "ps");
    }

    /**
     * Checks a pointer to a pointer, such as {@code endptr}, to which C writes; {@link MemorySegment#NULL} allowed if
     * {@code nullable}.
     *
     * @param p        the segment to check.
     * @param name     the name of the parameter, for messages.
     * @param nullable whether {@code p} may be {@link MemorySegment#NULL}.
     * @return the {@code p}.
     */
    private static MemorySegment requirePointer(final MemorySegment p, final String name, final boolean nullable) {
        if (nullable && Objects.requireNonNull(p, () -> name + " is null").equals(MemorySegment.NULL)) {
            return p;
        }
        return requireWritableBytes(p, ValueLayout.ADDRESS.byteSize(), name);
    }

    /**
     * Checks a segment of {@link Linker.Option#captureStateLayout()}, to capture {@code errno} into.
     *
     * @param state the segment to check.
     * @return the {@code state}.
     */
    private static MemorySegment requireCaptureState(final MemorySegment state) {
        return requireWritableBytes(state, Linker.Option.captureStateLayout().byteSize(), "state");
    }

    // --------------------------------------------------------------- 7.31.2 formatted wide character input/output

    private static int _fwprintf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return (int) _F_fwprintf.FUNCTION.invoke(List.of(stream, format), args);
    }

    /**
     * Writes output, under control of the specified wide format, to the specified stream using C's {@code fwprintf}.
     * <p>
     * See {@link #wprintf(Arena, String, Object...) wprintf} for how {@code args} are passed.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format a segment holding the wide format.
     * @param args   the arguments for {@code format}.
     * @return the number of wide characters written, or a negative value on an output or encoding error.
     * @throws IllegalArgumentException if {@code stream} or {@code format} is {@link MemorySegment#NULL},
     *                                  {@code format} has no null wide character within its bounds, or an argument is
     *                                  of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int fwprintf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return _fwprintf(requireStream(stream), requireWideString(format, "format"), Objects.requireNonNull(args));
    }

    /**
     * Writes output, under control of the specified format, to the specified stream using C's {@code fwprintf}.
     * <p>
     * See {@link #wprintf(Arena, String, Object...) wprintf} for how {@code args} are passed. A stream has an
     * orientation; once wide-oriented (e.g. by this function), byte output functions such as {@code fprintf} fail on
     * it, and vice versa.
     *
     * @param arena  an arena for allocating the native copy of {@code format}.
     * @param stream a {@code FILE *}.
     * @param format the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param args   the arguments for {@code format}.
     * @return the number of wide characters written, or a negative value on an output or encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int fwprintf(final Arena arena, final MemorySegment stream, final String format,
                               final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(stream, "stream is null");
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(args, "args is null");
        return _fwprintf(stream, allocateFrom(arena, format), args);
    }

    /**
     * Writes output, under control of the specified format, to the specified stream using C's {@code fwprintf}.
     * <p>
     * The format is copied into a temporary arena, freed before this method returns. See
     * {@link #fwprintf(Arena, MemorySegment, String, Object...)}.
     *
     * @param stream a {@code FILE *}.
     * @param format the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param args   the arguments for {@code format}.
     * @return the number of wide characters written, or a negative value on an output or encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int fwprintf(final MemorySegment stream, final String format, final Object... args)
            throws Throwable {
        Objects.requireNonNull(stream, "stream is null");
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(args, "args is null");
        try (var arena = Arena.ofConfined()) {
            return fwprintf(arena, stream, format, args);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fwscanf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return (int) _F_fwscanf.FUNCTION.invoke(List.of(stream, format), args);
    }

    /**
     * Reads input from the specified stream, under control of the specified wide format, using C's {@code fwscanf}.
     * <p>
     * See {@link #wscanf(Arena, String, Object...) wscanf} for how {@code args} are passed.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format a segment holding the wide format.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code stream} or {@code format} is {@link MemorySegment#NULL},
     *                                  {@code format} has no null wide character within its bounds, or an argument is
     *                                  read-only or of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int fwscanf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return _fwscanf(requireStream(stream), requireWideString(format, "format"), requireScanfArgs(args));
    }

    /**
     * Reads input from the specified stream, under control of the specified wide format, using C's {@code fwscanf}.
     * <p>
     * See {@link #wscanf(Arena, String, Object...) wscanf} for how {@code args} are passed.
     *
     * @param arena  an arena for allocating the native copy of {@code format}.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format the format; see {@link #allocateFrom(Arena, String)}.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}, or an argument is read-only or
     *                                  of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int fwscanf(final Arena arena, final MemorySegment stream, final String format,
                              final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        requireStream(stream);
        Objects.requireNonNull(format, "format is null");
        return _fwscanf(stream, allocateFrom(arena, format), requireScanfArgs(args));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _swprintf(final MemorySegment s, final long n, final MemorySegment format,
                                 final Object... args)
            throws Throwable {
        // the fixed size_t argument must be of the carrier of size_t, as invokeWithArguments does not narrow
        final Object n_ = Stddef.size_t().carrier() == long.class ? (Object) n : (Object) (int) n;
        return (int) _F_swprintf.FUNCTION.invoke(List.of(s, n_, format), args);
    }

    private static void checkSwprintf(final MemorySegment s, final long n) {
        requireWritableBytes(s, validBytes(n, "n"), "s");
    }

    /**
     * Writes output, under control of the specified wide format, into the specified array of not more than {@code n}
     * wide characters, including a terminating null wide character, which is always added (unless {@code n} is zero),
     * using C's {@code swprintf}.
     *
     * @param s      the array to write into; at least {@code n} wide characters.
     * @param n      the maximum number of wide characters to write, including the terminating null wide character.
     * @param format a segment holding the wide format.
     * @param args   the arguments for {@code format}.
     * @return the number of wide characters written, not counting the terminating null wide character; or a negative
     *         value on an encoding error, or if {@code n} or more wide characters were requested to be written.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; if {@code s} is
     *                                  {@link MemorySegment#NULL}, smaller than {@code n} wide characters, or
     *                                  read-only; if {@code format} is {@link MemorySegment#NULL} or has no null wide
     *                                  character within its bounds; or if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int swprintf(final MemorySegment s, final long n, final MemorySegment format, final Object... args)
            throws Throwable {
        checkSwprintf(s, n);
        return _swprintf(s, n, requireWideString(format, "format"), Objects.requireNonNull(args));
    }

    /**
     * Formats the specified arguments, under control of the specified format, into a string of fewer than {@code n}
     * wide characters using C's {@code swprintf}.
     * <p>
     * An array of {@code n} wide characters is allocated in {@code arena} and passed as {@code s}. See
     * {@link #wprintf(Arena, String, Object...) wprintf} for how {@code args} are passed. Unlike {@code snprintf},
     * {@code swprintf} does not count the output that does not fit, so the needed size cannot be queried; the caller
     * gives {@code n}, as in C.
     *
     * @param arena  an arena for allocating the array, and the native copy of {@code format}.
     * @param n      the maximum number of wide characters to write, including the terminating null wide character.
     * @param format the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param args   the arguments for {@code format}.
     * @return the formatted string, decoded as described in {@link #getString(MemorySegment)}; or {@code null} if C's
     *         {@code swprintf} returns a negative value: on an encoding error, or if {@code n} or more wide characters
     *         were requested to be written.
     * @throws IllegalArgumentException if {@code n} is negative, or an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String swprintf(final Arena arena, final long n, final String format,
                                            final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(args, "args is null");
        final var s = arena.allocate(Handles.WCHAR_T, n);
        final int result = _swprintf(s, n, allocateFrom(arena, format), args);
        return result < 0 ? null : getString(s);
    }

    /**
     * Formats the specified arguments, under control of the specified format, into a string of fewer than {@code n}
     * wide characters using C's {@code swprintf}.
     * <p>
     * The array and the format are allocated in a temporary arena, freed before this method returns. See
     * {@link #swprintf(Arena, long, String, Object...)}.
     *
     * @param n      the maximum number of wide characters to write, including the terminating null wide character.
     * @param format the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param args   the arguments for {@code format}.
     * @return the formatted string; or {@code null} if C's {@code swprintf} returns a negative value.
     * @throws IllegalArgumentException if {@code n} is negative, or an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String swprintf(final long n, final String format, final Object... args)
            throws Throwable {
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(args, "args is null");
        try (var arena = Arena.ofConfined()) {
            return swprintf(arena, n, format, args);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _swscanf(final MemorySegment s, final MemorySegment format, final Object... args)
            throws Throwable {
        return (int) _F_swscanf.FUNCTION.invoke(List.of(s, format), args);
    }

    /**
     * Reads input from the specified wide string, under control of the specified wide format, using C's
     * {@code swscanf}; reaching the end of {@code s} is equivalent to end-of-file.
     * <p>
     * See {@link #wscanf(Arena, String, Object...) wscanf} for how {@code args} are passed.
     *
     * @param s      a segment holding the wide input.
     * @param format a segment holding the wide format.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code s} or {@code format} is {@link MemorySegment#NULL}, or has no null
     *                                  wide character within its bounds, or an argument is read-only or of an
     *                                  unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int swscanf(final MemorySegment s, final MemorySegment format, final Object... args) throws Throwable {
        return _swscanf(requireWideString(s, "s"), requireWideString(format, "format"), requireScanfArgs(args));
    }

    /**
     * Reads input from the specified string, under control of the specified format, using C's {@code swscanf}.
     * <p>
     * See {@link #wscanf(Arena, String, Object...) wscanf} for how {@code args} are passed.
     *
     * @param arena  an arena for allocating the native copies of {@code s} and {@code format}.
     * @param s      the input; see {@link #allocateFrom(Arena, String)}.
     * @param format the format; see {@link #allocateFrom(Arena, String)}.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if an argument is read-only or of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int swscanf(final Arena arena, final String s, final String format, final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        Objects.requireNonNull(format, "format is null");
        return _swscanf(allocateFrom(arena, s), allocateFrom(arena, format), requireScanfArgs(args));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _wprintf(final MemorySegment format, final Object... args) throws Throwable {
        return (int) _F_wprintf.FUNCTION.invoke(List.of(format), args);
    }

    /**
     * Writes output, under control of the specified wide format, to {@code stdout} using C's {@code wprintf}.
     *
     * @param format a segment holding the wide format.
     * @param args   the arguments for {@code format}.
     * @return the number of wide characters written, or a negative value on an output or encoding error.
     * @throws IllegalArgumentException if {@code format} is {@link MemorySegment#NULL}, or has no null wide character
     *                                  within its bounds, or an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     * @see #wprintf(Arena, String, Object...)
     */
    static int wprintf(final MemorySegment format, final Object... args) throws Throwable {
        return _wprintf(requireWideString(format, "format"), Objects.requireNonNull(args));
    }

    /**
     * Writes output, under control of the specified format, to {@code stdout} using C's {@code wprintf}.
     * <p>
     * Each argument is passed as C's default argument promotions would pass it (see
     * {@link com.github.jinahya.ffmc.stdio.Stdio#printf(Arena, String, Object...) Stdio.printf}):
     * {@link Integer}, {@link Short}, {@link Byte}, and {@link Character} as an {@code int} (e.g. for {@code %d}, or
     * for {@code %lc}, whose argument is a {@code wint_t}); {@link Long} as an 8-byte integer; {@link Double} and
     * {@link Float} as a {@code double}; and {@link MemorySegment} as a pointer: for {@code %ls}, a wide string (see
     * {@link #allocateFrom(Arena, String)}), and for {@code %s}, a multibyte string. {@link String} arguments are not
     * accepted, as {@code %s} and {@code %ls} take different representations. As in C, arguments that do not match the
     * conversion specifications of {@code format} are undefined behaviour, and may crash the JVM.
     * <p>
     * This makes C's {@code stdout} wide-oriented if it has no orientation yet, after which byte output functions on
     * it, such as {@code printf} and {@code puts}, fail; and it fails if {@code stdout} is already byte-oriented.
     *
     * @param arena  an arena for allocating the native copy of {@code format}.
     * @param format the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param args   the arguments for {@code format}.
     * @return the number of wide characters written, or a negative value on an output or encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int wprintf(final Arena arena, final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(args, "args is null");
        return _wprintf(allocateFrom(arena, format), args);
    }

    /**
     * Writes output, under control of the specified format, to {@code stdout} using C's {@code wprintf}.
     * <p>
     * The format is copied into a temporary arena, freed before this method returns. See
     * {@link #wprintf(Arena, String, Object...)}.
     *
     * @param format the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param args   the arguments for {@code format}.
     * @return the number of wide characters written, or a negative value on an output or encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int wprintf(final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(args, "args is null");
        try (var arena = Arena.ofConfined()) {
            return wprintf(arena, format, args);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _wscanf(final MemorySegment format, final Object... args) throws Throwable {
        return (int) _F_wscanf.FUNCTION.invoke(List.of(format), args);
    }

    /**
     * Reads input from {@code stdin}, under control of the specified wide format, using C's {@code wscanf}.
     *
     * @param format a segment holding the wide format.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code format} is {@link MemorySegment#NULL}, or has no null wide character
     *                                  within its bounds, or an argument is read-only or of an unsupported type.
     * @throws Throwable                if the invocation fails.
     * @see #wscanf(Arena, String, Object...)
     */
    static int wscanf(final MemorySegment format, final Object... args) throws Throwable {
        return _wscanf(requireWideString(format, "format"), requireScanfArgs(args));
    }

    /**
     * Reads input from {@code stdin}, under control of the specified wide format, using C's {@code wscanf}.
     * <p>
     * Each argument is a nonempty writable native {@link MemorySegment} pointing to where a converted input item is stored;
     * e.g. {@code arena.allocate(ValueLayout.JAVA_INT)} for {@code %d}. As in C, a pointer to an object too small for
     * its conversion, such as a {@code %ls} without a maximum field width, is undefined behaviour, and may crash the
     * JVM.
     *
     * @param arena  an arena for allocating the native copy of {@code format}.
     * @param format the format; see {@link #allocateFrom(Arena, String)}.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if an argument is read-only or of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int wscanf(final Arena arena, final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        return _wscanf(allocateFrom(arena, format), requireScanfArgs(args));
    }

    // ------------------------------------------------------------------------- 7.31.3 wide character input/output

    private static int _fgetwc(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fgetwc.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Reads the next wide character from the specified stream using C's {@code fgetwc}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the wide character read; or {@link Macro#WEOF() WEOF} on end-of-file, a read error, or an encoding error
     *         (with {@code errno} set to {@code EILSEQ}).
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fgetwc(final MemorySegment stream) throws Throwable {
        return _fgetwc(requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _fgetws(final MemorySegment s, final int n, final MemorySegment stream)
            throws Throwable {
        return (MemorySegment) _F_fgetws.HANDLE.invokeExact(s, n, stream);
    }

    /**
     * Reads at most {@code n - 1} wide characters, up to and including a new-line wide character, from the specified
     * stream into the specified array using C's {@code fgetws}; a null wide character is written after them.
     *
     * @param s      the array to read into; at least {@code n} wide characters.
     * @param n      the size of the array, in wide characters; at least {@code 1}.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return a zero-length segment whose address is {@code s}'s on success; or {@link MemorySegment#NULL} if
     *         end-of-file was met before any wide character was read, or a read or encoding error occurred.
     * @throws IllegalArgumentException if {@code n} is less than {@code 1}; if {@code s} is
     *                                  {@link MemorySegment#NULL}, smaller than {@code n} wide characters, or
     *                                  read-only; or if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment fgetws(final MemorySegment s, final int n, final MemorySegment stream)
            throws Throwable {
        if (n < 1) {
            throw new IllegalArgumentException("n(" + n + ") < 1");
        }
        requireWritableBytes(s, bytes(n, "n"), "s");
        return _fgetws(s, n, requireStream(stream));
    }

    /**
     * Reads at most {@code n - 1} wide characters, up to and including a new-line wide character, from the specified
     * stream using C's {@code fgetws}, and returns them as a string.
     * <p>
     * An array of {@code n} wide characters is allocated in {@code arena} and passed as {@code s}.
     *
     * @param arena  an arena for allocating the array.
     * @param n      the size of the array, in wide characters.
     * @param stream a {@code FILE *}.
     * @return the wide characters read, decoded as described in {@link #getString(MemorySegment)}; or {@code null} if
     *         C's {@code fgetws} returns {@code NULL}: end-of-file was met before any wide character was read, or a
     *         read or encoding error occurred.
     * @throws IllegalArgumentException if {@code n} is negative.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String fgetws(final Arena arena, final int n, final MemorySegment stream)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(stream, "stream is null");
        final var s = arena.allocate(Handles.WCHAR_T, n);
        return Optional.of(_fgetws(s, n, stream))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> getString(s))
                .orElse(null);
    }

    /**
     * Reads at most {@code n - 1} wide characters, up to and including a new-line wide character, from the specified
     * stream using C's {@code fgetws}, and returns them as a string.
     * <p>
     * The array is allocated in a temporary arena, freed before this method returns. See
     * {@link #fgetws(Arena, int, MemorySegment)}.
     *
     * @param n      the size of the array, in wide characters.
     * @param stream a {@code FILE *}.
     * @return the wide characters read; or {@code null} if C's {@code fgetws} returns {@code NULL}.
     * @throws IllegalArgumentException if {@code n} is negative.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String fgetws(final int n, final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(stream, "stream is null");
        try (var arena = Arena.ofConfined()) {
            return fgetws(arena, n, stream);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fputwc(final int c, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fputwc.HANDLE.invokeExact(c, stream);
        return result;
    }

    /**
     * Writes the specified wide character to the specified stream using C's {@code fputwc}.
     *
     * @param c      the wide character.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the wide character written; or {@link Macro#WEOF() WEOF} on a write error, or an encoding error (with
     *         {@code errno} set to {@code EILSEQ}).
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fputwc(final int c, final MemorySegment stream) throws Throwable {
        return _fputwc(c, requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fputws(final MemorySegment s, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fputws.HANDLE.invokeExact(s, stream);
        return result;
    }

    /**
     * Writes the specified wide string, without its terminating null wide character, to the specified stream using
     * C's {@code fputws}.
     *
     * @param s      a segment holding a wide string.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return a non-negative value on success; or {@code EOF} on a write or encoding error.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL} or has no null wide character within
     *                                  its bounds, or {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    static int fputws(final MemorySegment s, final MemorySegment stream) throws Throwable {
        return _fputws(requireWideString(s, "s"), requireStream(stream));
    }

    /**
     * Writes the specified string to the specified stream using C's {@code fputws}.
     *
     * @param arena  an arena for allocating the native copy of {@code s}.
     * @param s      the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param stream a {@code FILE *}.
     * @return a non-negative value on success; or {@code EOF} on a write or encoding error.
     * @throws Throwable if the invocation fails.
     */
    public static int fputws(final Arena arena, final String s, final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        Objects.requireNonNull(stream, "stream is null");
        return _fputws(allocateFrom(arena, s), stream);
    }

    /**
     * Writes the specified string to the specified stream using C's {@code fputws}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns.
     *
     * @param s      the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param stream a {@code FILE *}.
     * @return a non-negative value on success; or {@code EOF} on a write or encoding error.
     * @throws Throwable if the invocation fails.
     */
    public static int fputws(final String s, final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        Objects.requireNonNull(stream, "stream is null");
        try (var arena = Arena.ofConfined()) {
            return fputws(arena, s, stream);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fwide(final MemorySegment stream, final int mode) throws Throwable {
        final int result = (int) _F_fwide.HANDLE.invokeExact(stream, mode);
        return result;
    }

    /**
     * Determines, and possibly sets, the orientation of the specified stream using C's {@code fwide}.
     * <p>
     * With a positive {@code mode}, it first attempts to make the stream wide-oriented; with a negative one,
     * byte-oriented; with zero, it does not alter the orientation. Once determined, the orientation is not changed.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param mode   the orientation to attempt.
     * @return a value greater than zero if, after the call, the stream is wide-oriented; less than zero if
     *         byte-oriented; or zero if it has no orientation.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fwide(final MemorySegment stream, final int mode) throws Throwable {
        return _fwide(requireStream(stream), mode);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _getwc(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_getwc.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Reads the next wide character from the specified stream using C's {@code getwc}; the same as
     * {@link #fgetwc(MemorySegment) fgetwc}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the wide character read; or {@link Macro#WEOF() WEOF}.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int getwc(final MemorySegment stream) throws Throwable {
        return _getwc(requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _getwchar() throws Throwable {
        final int result = (int) _F_getwchar.HANDLE.invokeExact();
        return result;
    }

    /**
     * Reads the next wide character from {@code stdin} using C's {@code getwchar}; it blocks until input is available.
     * C's {@code stdin} and {@link System#in} have separate buffers.
     *
     * @return the wide character read; or {@link Macro#WEOF() WEOF}.
     * @throws Throwable if the invocation fails.
     */
    public static int getwchar() throws Throwable {
        return _getwchar();
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _putwc(final int c, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_putwc.HANDLE.invokeExact(c, stream);
        return result;
    }

    /**
     * Writes the specified wide character to the specified stream using C's {@code putwc}; the same as
     * {@link #fputwc(int, MemorySegment) fputwc}.
     *
     * @param c      the wide character.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the wide character written; or {@link Macro#WEOF() WEOF}.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int putwc(final int c, final MemorySegment stream) throws Throwable {
        return _putwc(c, requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _putwchar(final int c) throws Throwable {
        final int result = (int) _F_putwchar.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Writes the specified wide character to {@code stdout} using C's {@code putwchar}.
     * <p>
     * This makes C's {@code stdout} wide-oriented if it has no orientation yet; see
     * {@link #wprintf(Arena, String, Object...) wprintf}.
     *
     * @param c the wide character.
     * @return the wide character written; or {@link Macro#WEOF() WEOF}.
     * @throws Throwable if the invocation fails.
     */
    public static int putwchar(final int c) throws Throwable {
        return _putwchar(c);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _ungetwc(final int c, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_ungetwc.HANDLE.invokeExact(c, stream);
        return result;
    }

    /**
     * Pushes the specified wide character back onto the specified stream using C's {@code ungetwc}; it is returned by
     * the next read. Only one wide character of pushback is guaranteed.
     *
     * @param c      the wide character; with {@link Macro#WEOF() WEOF}, the operation fails.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the wide character pushed back; or {@link Macro#WEOF() WEOF} if the operation fails.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int ungetwc(final int c, final MemorySegment stream) throws Throwable {
        return _ungetwc(c, requireStream(stream));
    }

    // ----------------------------------------------------------------------- 7.31.4.1 wide string numeric conversion

    private static void checkWcsto(final MemorySegment nptr, final MemorySegment endptr) {
        requireWideString(nptr, "nptr");
        requirePointer(endptr, "endptr", true);
    }

    private static double _wcstod(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        final double result = (double) _F_wcstod.HANDLE.invokeExact(nptr, endptr);
        return result;
    }

    private static double _wcstod(final MemorySegment nptr, final MemorySegment endptr, final MemorySegment state)
            throws Throwable {
        final double result = (double) _F_wcstod.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code double} using C's {@code wcstod}.
     * <p>
     * See {@link com.github.jinahya.ffmc.stdlib.Stdlib#strtod(MemorySegment, MemorySegment) Stdlib.strtod} for the
     * accepted forms. On overflow, {@code ±HUGE_VAL} is returned, with {@code errno} set to {@code ERANGE}; use
     * {@link #wcstod(MemorySegment, MemorySegment, MemorySegment)} to capture it.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static double wcstod(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstod(nptr, endptr);
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code double} using C's {@code wcstod}, and
     * captures {@code errno} into the specified segment.
     * <p>
     * See {@link com.github.jinahya.ffmc.stdlib.Stdlib#strtod(MemorySegment, MemorySegment, MemorySegment)
     * Stdlib.strtod} for reading the captured {@code errno}, and when it is meaningful.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL}, smaller than the capture state
     *                                  layout, or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static double wcstod(final MemorySegment nptr, final MemorySegment endptr, final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstod(nptr, endptr, requireCaptureState(state));
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code wcstod}.
     * <p>
     * {@code endptr} is passed as {@code NULL}. See {@link #wcstod(MemorySegment, MemorySegment)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static double wcstod(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _wcstod(allocateFrom(arena, nptr), MemorySegment.NULL);
    }

    /**
     * Converts the initial portion of the specified string to a {@code double} using C's {@code wcstod}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns; {@code endptr} is passed as
     * {@code NULL}.
     *
     * @param nptr the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the converted value; or {@code 0.0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static double wcstod(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return wcstod(arena, nptr);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static float _wcstof(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        final float result = (float) _F_wcstof.HANDLE.invokeExact(nptr, endptr);
        return result;
    }

    private static float _wcstof(final MemorySegment nptr, final MemorySegment endptr, final MemorySegment state)
            throws Throwable {
        final float result = (float) _F_wcstof.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code float} using C's {@code wcstof}.
     * <p>
     * See {@link #wcstod(MemorySegment, MemorySegment) wcstod}. On overflow, {@code ±HUGE_VALF} is returned, with
     * {@code errno} set to {@code ERANGE}.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @return the converted value; or {@code 0.0f} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static float wcstof(final MemorySegment nptr, final MemorySegment endptr) throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstof(nptr, endptr);
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code float} using C's {@code wcstof}, and
     * captures {@code errno} into the specified segment.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0.0f} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL}, smaller than the capture state
     *                                  layout, or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static float wcstof(final MemorySegment nptr, final MemorySegment endptr, final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstof(nptr, endptr, requireCaptureState(state));
    }

    /**
     * Converts the initial portion of the specified string to a {@code float} using C's {@code wcstof}.
     * <p>
     * {@code endptr} is passed as {@code NULL}. See {@link #wcstof(MemorySegment, MemorySegment)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the converted value; or {@code 0.0f} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static float wcstof(final Arena arena, final String nptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _wcstof(allocateFrom(arena, nptr), MemorySegment.NULL);
    }

    /**
     * Converts the initial portion of the specified string to a {@code float} using C's {@code wcstof}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns; {@code endptr} is passed as
     * {@code NULL}.
     *
     * @param nptr the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the converted value; or {@code 0.0f} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static float wcstof(final String nptr) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return wcstof(arena, nptr);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcstol(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_wcstol.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _wcstol(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_wcstol.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code long int} using C's {@code wcstol}.
     * <p>
     * Out-of-range values are clamped to {@code LONG_MIN} or {@code LONG_MAX}, with {@code errno} set to
     * {@code ERANGE}; use {@link #wcstol(MemorySegment, MemorySegment, int, MemorySegment)} to capture it.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the converted value, sign-extended with a 4-byte {@code long}; or {@code 0} if no conversion could be
     *         performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstol(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstol(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code long int} using C's {@code wcstol}, and
     * captures {@code errno} into the specified segment.
     * <p>
     * See {@link com.github.jinahya.ffmc.stdlib.Stdlib#strtoll(MemorySegment, MemorySegment, int, MemorySegment)
     * Stdlib.strtoll} for reading the captured {@code errno}; it is meaningful only when the result is
     * {@code LONG_MIN} or {@code LONG_MAX}.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, or {@code 2} to {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL}, smaller than the capture state
     *                                  layout, or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstol(final MemorySegment nptr, final MemorySegment endptr, final int base,
                              final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstol(nptr, endptr, base, requireCaptureState(state));
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code wcstol}.
     * <p>
     * {@code endptr} is passed as {@code NULL}. See {@link #wcstol(MemorySegment, MemorySegment, int)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *              {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstol(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _wcstol(allocateFrom(arena, nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long int} using C's {@code wcstol}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns; {@code endptr} is passed as
     * {@code NULL}.
     *
     * @param nptr the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *             {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstol(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return wcstol(arena, nptr, base);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcstoll(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_wcstoll.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _wcstoll(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_wcstoll.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code long long int} using C's
     * {@code wcstoll}.
     * <p>
     * Out-of-range values are clamped to {@link Long#MIN_VALUE} or {@link Long#MAX_VALUE}, with {@code errno} set to
     * {@code ERANGE}; use {@link #wcstoll(MemorySegment, MemorySegment, int, MemorySegment)} to capture it.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, or {@code 2} to {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoll(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoll(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code long long int} using C's
     * {@code wcstoll}, and captures {@code errno} into the specified segment.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, or {@code 2} to {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL}, smaller than the capture state
     *                                  layout, or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoll(final MemorySegment nptr, final MemorySegment endptr, final int base,
                               final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoll(nptr, endptr, base, requireCaptureState(state));
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long int} using C's {@code wcstoll}.
     * <p>
     * {@code endptr} is passed as {@code NULL}. See {@link #wcstoll(MemorySegment, MemorySegment, int)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *              {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstoll(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _wcstoll(allocateFrom(arena, nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code long long int} using C's {@code wcstoll}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns; {@code endptr} is passed as
     * {@code NULL}.
     *
     * @param nptr the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *             {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstoll(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return wcstoll(arena, nptr, base);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcstoul(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_wcstoul.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _wcstoul(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_wcstoul.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to an {@code unsigned long int} using C's
     * {@code wcstoul}.
     * <p>
     * The result is returned as the bits of the {@code unsigned long}, zero-extended with a 4-byte {@code long}; read
     * it with {@link Long#toUnsignedString(long)}. A minus sign negates the value in the unsigned type. Out-of-range
     * values are clamped to {@code ULONG_MAX}, with {@code errno} set to {@code ERANGE}.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, or {@code 2} to {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoul(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoul(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified wide string to an {@code unsigned long int} using C's
     * {@code wcstoul}, and captures {@code errno} into the specified segment.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, or {@code 2} to {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL}, smaller than the capture state
     *                                  layout, or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoul(final MemorySegment nptr, final MemorySegment endptr, final int base,
                               final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoul(nptr, endptr, base, requireCaptureState(state));
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long int} using C's {@code wcstoul}.
     * <p>
     * {@code endptr} is passed as {@code NULL}. See {@link #wcstoul(MemorySegment, MemorySegment, int)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *              {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstoul(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _wcstoul(allocateFrom(arena, nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long int} using C's {@code wcstoul}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns; {@code endptr} is passed as
     * {@code NULL}.
     *
     * @param nptr the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *             {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstoul(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return wcstoul(arena, nptr, base);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcstoull(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_wcstoull.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _wcstoull(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                  final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_wcstoull.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to an {@code unsigned long long int} using C's
     * {@code wcstoull}.
     * <p>
     * The result is returned as the bits of the {@code unsigned long long}; read it with
     * {@link Long#toUnsignedString(long)}. Out-of-range values are clamped to {@code ULLONG_MAX} ({@code -1L}), with
     * {@code errno} set to {@code ERANGE}.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, or {@code 2} to {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoull(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoull(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified wide string to an {@code unsigned long long int} using C's
     * {@code wcstoull}, and captures {@code errno} into the specified segment.
     *
     * @param nptr   a segment holding the wide string.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, or {@code 2} to {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL}, smaller than the capture state
     *                                  layout, or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoull(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoull(nptr, endptr, base, requireCaptureState(state));
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long long int} using C's
     * {@code wcstoull}.
     * <p>
     * {@code endptr} is passed as {@code NULL}. See {@link #wcstoull(MemorySegment, MemorySegment, int)}.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *              {@code 36}.
     * @return the converted value, as an unsigned {@code long}; or {@code 0} if no
     *         conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstoull(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _wcstoull(allocateFrom(arena, nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code unsigned long long int} using C's
     * {@code wcstoull}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns; {@code endptr} is passed as
     * {@code NULL}.
     *
     * @param nptr the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *             {@code 36}.
     * @return the converted value, as an unsigned {@code long}; or {@code 0} if no
     *         conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long wcstoull(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return wcstoull(arena, nptr, base);
        }
    }

    // ---------------------------------------------------------------------------------- 7.31.4.2 wide string copying

    private static MemorySegment _wcscpy(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_wcscpy.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Copies the wide string in {@code s2}, including its terminating null wide character, into {@code s1} using C's
     * {@code wcscpy}.
     *
     * @param s1 the destination; at least {@code wcslen(s2) + 1} wide characters.
     * @param s2 a segment holding a wide string; not overlapping the wide characters written in {@code s1}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}; if {@code s2} has no
     *                                  null wide character within its bounds; if {@code s1} is smaller than
     *                                  {@code wcslen(s2) + 1} wide characters, or read-only; or if the wide characters
     *                                  copied of {@code s1} and {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcscpy(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        requireNonNULL(s1, "s1");
        final long count = (length(s2, "s2") + 1L) * WCHAR_BYTES;
        requireWritableBytes(s1, count, "s1");
        requireDisjoint(s1, count, s2, count);
        return _wcscpy(s1, s2);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wcsncpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_wcsncpy.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Copies not more than {@code n} wide characters, up to and including the first null wide character, from
     * {@code s2} into {@code s1} using C's {@code wcsncpy}; if the wide string in {@code s2} is shorter than
     * {@code n}, null wide characters are appended until {@code n} wide characters in all have been written.
     * <p>
     * If {@code s2} has no null wide character within its first {@code n} wide characters, the result in {@code s1}
     * is not null-terminated.
     *
     * @param s1 the destination; at least {@code n} wide characters.
     * @param s2 the source; with a null wide character within its first {@code n} wide characters, or of at least
     *           {@code n} wide characters.
     * @param n  the number of wide characters to write in {@code s1}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; if {@code s1} or {@code s2} is
     *                                  {@link MemorySegment#NULL}; if {@code s1} is smaller than {@code n} wide
     *                                  characters, or read-only; if {@code s2} has neither a null wide character
     *                                  within its first {@code n} wide characters nor at least {@code n}; or if the
     *                                  wide characters written in {@code s1} and read in {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcsncpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        final long bytes = validBytes(n, "n");
        requireWritableBytes(s1, bytes, "s1");
        final long length = wcsnlen(s2, n, "s2");
        requireDisjoint(s1, bytes, s2, (length < n ? length + 1L : n) * WCHAR_BYTES);
        return _wcsncpy(s1, s2, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wmemcpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_wmemcpy.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Copies the specified number of wide characters from {@code s2} into {@code s1} using C's {@code wmemcpy}.
     *
     * @param s1 the destination; at least {@code n} wide characters.
     * @param s2 the source; at least {@code n} wide characters, not overlapping those of {@code s1}.
     * @param n  the number of wide characters to copy; may be {@code 0}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; if {@code s1} or {@code s2} is
     *                                  {@link MemorySegment#NULL}, or smaller than {@code n} wide characters; if
     *                                  {@code s1} is read-only; or if the {@code n} wide characters of {@code s1} and
     *                                  {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     * @see #wmemmove(MemorySegment, MemorySegment, long)
     */
    public static MemorySegment wmemcpy(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        final long bytes = validBytes(n, "n");
        requireWritableBytes(s1, bytes, "s1");
        requireBytes(s2, bytes, "s2");
        requireDisjoint(s1, bytes, s2, bytes);
        return _wmemcpy(s1, s2, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wmemmove(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_wmemmove.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Copies the specified number of wide characters from {@code s2} into {@code s1} using C's {@code wmemmove}; as
     * if through a temporary array, so {@code s1} and {@code s2} may overlap.
     *
     * @param s1 the destination; at least {@code n} wide characters.
     * @param s2 the source; at least {@code n} wide characters.
     * @param n  the number of wide characters to copy; may be {@code 0}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; if {@code s1} or {@code s2} is
     *                                  {@link MemorySegment#NULL}, or smaller than {@code n} wide characters; or if
     *                                  {@code s1} is read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wmemmove(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        final long bytes = validBytes(n, "n");
        requireWritableBytes(s1, bytes, "s1");
        requireBytes(s2, bytes, "s2");
        return _wmemmove(s1, s2, n);
    }

    // ---------------------------------------------------------------------------- 7.31.4.3 wide string concatenation

    private static MemorySegment _wcscat(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_wcscat.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Appends a copy of the wide string in {@code s2}, including its terminating null wide character, to the end of
     * the wide string in {@code s1} using C's {@code wcscat}.
     *
     * @param s1 a segment holding a wide string; at least {@code wcslen(s1) + wcslen(s2) + 1} wide characters.
     * @param s2 a segment holding a wide string; not overlapping {@code s1}.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null wide
     *                                  character within its bounds; if {@code s1} is smaller than
     *                                  {@code wcslen(s1) + wcslen(s2) + 1} wide characters, or read-only; or if those
     *                                  of {@code s1} and the wide string of {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcscat(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final long length1 = length(s1, "s1");
        final long length2 = length(s2, "s2");
        final long count = (length1 + length2 + 1L) * WCHAR_BYTES;
        requireWritableBytes(s1, count, "s1");
        requireDisjoint(s1, count, s2, (length2 + 1L) * WCHAR_BYTES);
        return _wcscat(s1, s2);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wcsncat(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        return (MemorySegment) _F_wcsncat.HANDLE.invokeExact(s1, s2, n);
    }

    /**
     * Appends not more than {@code n} wide characters, up to the first null wide character, from {@code s2} to the
     * end of the wide string in {@code s1}, followed by a null wide character, using C's {@code wcsncat}.
     *
     * @param s1 a segment holding a wide string; large enough for the result, which is at most
     *           {@code wcslen(s1) + n + 1} wide characters.
     * @param s2 a segment with a null wide character within its first {@code n} wide characters, or of at least
     *           {@code n} wide characters.
     * @param n  the maximum number of wide characters to append.
     * @return the value of {@code s1}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; if {@code s1} or {@code s2} is
     *                                  {@link MemorySegment#NULL}; if {@code s1} has no null wide character within
     *                                  its bounds; if {@code s2} has neither a null wide character within its first
     *                                  {@code n} wide characters nor at least {@code n}; if {@code s1} is smaller than
     *                                  the result, or read-only; or if the result in {@code s1} and the wide
     *                                  characters read in {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcsncat(final MemorySegment s1, final MemorySegment s2, final long n)
            throws Throwable {
        validBytes(n, "n");
        final long length1 = length(s1, "s1");
        final long length2 = wcsnlen(s2, n, "s2");
        final long count = (length1 + length2 + 1L) * WCHAR_BYTES;
        requireWritableBytes(s1, count, "s1");
        requireDisjoint(s1, count, s2, (length2 < n ? length2 + 1L : n) * WCHAR_BYTES);
        return _wcsncat(s1, s2, n);
    }

    // ------------------------------------------------------------------------------- 7.31.4.4 wide string comparison

    private static int _wcscmp(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final int result = (int) _F_wcscmp.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Compares the specified wide strings, as values of {@code wchar_t}, using C's {@code wcscmp}.
     *
     * @param s1 a segment holding a wide string.
     * @param s2 a segment holding a wide string.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null wide
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int wcscmp(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _wcscmp(requireWideString(s1, "s1"), requireWideString(s2, "s2"));
    }

    /**
     * Compares the specified strings, as wide strings of values of {@code wchar_t}, using C's {@code wcscmp}.
     *
     * @param arena an arena for allocating the native copies of {@code s1} and {@code s2}.
     * @param s1    the first string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2    the second string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int wcscmp(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _wcscmp(allocateFrom(arena, s1), allocateFrom(arena, s2));
    }

    /**
     * Compares the specified strings, as wide strings of values of {@code wchar_t}, using C's {@code wcscmp}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the first string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2 the second string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int wcscmp(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcscmp(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _wcscoll(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final int result = (int) _F_wcscoll.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Compares the specified wide strings, both interpreted as appropriate to the {@code LC_COLLATE} category of the
     * current C locale, using C's {@code wcscoll}.
     *
     * @param s1 a segment holding a wide string.
     * @param s2 a segment holding a wide string.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2} in the current locale; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null wide
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int wcscoll(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _wcscoll(requireWideString(s1, "s1"), requireWideString(s2, "s2"));
    }

    /**
     * Compares the specified strings, both interpreted as appropriate to the
     * {@code LC_COLLATE} category of the current C locale, using C's {@code wcscoll}.
     *
     * @param arena an arena for allocating the native copies of {@code s1} and {@code s2}.
     * @param s1    the first string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2    the second string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2} in the current locale; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int wcscoll(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _wcscoll(allocateFrom(arena, s1), allocateFrom(arena, s2));
    }

    /**
     * Compares the specified strings, both interpreted as appropriate to the
     * {@code LC_COLLATE} category of the current C locale, using C's {@code wcscoll}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the first string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2 the second string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2} in the current locale; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int wcscoll(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcscoll(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _wcsncmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final int result = (int) _F_wcsncmp.HANDLE.invokeExact(s1, s2, n);
        return result;
    }

    /**
     * Compares not more than {@code n} wide characters, up to the first null wide character, of {@code s1} and
     * {@code s2} using C's {@code wcsncmp}.
     *
     * @param s1 a segment with a null wide character within its first {@code n} wide characters, or of at least
     *           {@code n} wide characters.
     * @param s2 a segment with a null wide character within its first {@code n} wide characters, or of at least
     *           {@code n} wide characters.
     * @param n  the maximum number of wide characters to compare; {@code 0} compares nothing and returns zero.
     * @return an integer greater than, equal to, or less than zero; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; or if {@code s1} or {@code s2} is
     *                                  {@link MemorySegment#NULL}, or has neither a null wide character within its
     *                                  first {@code n} wide characters nor at least {@code n}.
     * @throws Throwable                if the invocation fails.
     */
    public static int wcsncmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        validBytes(n, "n");
        wcsnlen(s1, n, "s1");
        wcsnlen(s2, n, "s2");
        return _wcsncmp(s1, s2, n);
    }

    /**
     * Compares not more than {@code n} wide characters, up to the first null wide character, of the
     * specified strings using C's {@code wcsncmp}.
     *
     * @param arena an arena for allocating the native copies of {@code s1} and {@code s2}.
     * @param s1    the first string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2    the second string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param n     the maximum number of wide characters to compare.
     * @return an integer greater than, equal to, or less than zero; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int wcsncmp(final Arena arena, final String s1, final String s2, final long n) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _wcsncmp(allocateFrom(arena, s1), allocateFrom(arena, s2), n);
    }

    /**
     * Compares not more than {@code n} wide characters, up to the first null wide character, of the
     * specified strings using C's {@code wcsncmp}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the first string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2 the second string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param n  the maximum number of wide characters to compare.
     * @return an integer greater than, equal to, or less than zero; only the sign is meaningful.
     * @throws Throwable if the invocation fails.
     */
    public static int wcsncmp(final String s1, final String s2, final long n) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcsncmp(arena, s1, s2, n);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcsxfrm(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final long result = (long) _F_wcsxfrm.HANDLE.invokeExact(s1, s2, n);
        return result;
    }

    /**
     * Transforms the wide string in {@code s2}, and places the result, of not more than {@code n} wide characters
     * including its terminating null wide character, into {@code s1} using C's {@code wcsxfrm}; {@code wcscmp} of
     * two transformed wide strings orders them as {@code wcscoll} orders the original ones.
     * <p>
     * {@code 1 + wcsxfrm(MemorySegment.NULL, s2, 0)} is the length of the array needed to hold the transformation.
     *
     * @param s1 the destination; at least {@code n} wide characters; may be {@link MemorySegment#NULL} if {@code n}
     *           is {@code 0}.
     * @param s2 a segment holding a wide string; not overlapping the first {@code n} wide characters of {@code s1}.
     * @param n  the maximum number of wide characters to place into {@code s1}.
     * @return the length of the transformed wide string, not including its terminating null wide character. If it is
     *         {@code n} or more, the contents of {@code s1} are indeterminate.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; if {@code s1} is
     *                                  {@link MemorySegment#NULL} while {@code n} is not {@code 0}; if {@code s1} is
     *                                  smaller than {@code n} wide characters, or read-only; if {@code s2} is
     *                                  {@link MemorySegment#NULL}, or has no null wide character within its bounds; or
     *                                  if the first {@code n} wide characters of {@code s1} and the wide string of
     *                                  {@code s2} overlap.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcsxfrm(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final long bytes = validBytes(n, "n");
        Objects.requireNonNull(s1, "s1 is null");
        if (n != 0L || !s1.equals(MemorySegment.NULL)) {
            requireWritableBytes(s1, bytes, "s1");
        }
        final long length = length(s2, "s2");
        requireDisjoint(s1, bytes, s2, (length + 1L) * WCHAR_BYTES);
        return _wcsxfrm(s1, s2, n);
    }

    /**
     * Transforms the specified string using C's {@code wcsxfrm}, and returns the transformation as a string;
     * {@code wcscmp} of two transformed wide strings orders them as {@code wcscoll} orders the original ones.
     * <p>
     * C's {@code wcsxfrm} is called first with {@code NULL} and {@code 0} for the length of the transformation, then
     * with an array of that length plus one, allocated in {@code arena}. The transformation is decoded as described
     * in {@link #getString(MemorySegment)}; a C library may put values that are not Unicode scalar values into it,
     * which are replaced with {@code U+FFFD}, so comparing the results of this method is not guaranteed to order the
     * original strings as {@code wcscoll} does.
     *
     * @param arena an arena for allocating the array, and the native copy of {@code s2}.
     * @param s2    the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the transformation.
     * @throws Throwable if the invocation fails.
     */
    public static String wcsxfrm(final Arena arena, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s2, "s2 is null");
        final var string = allocateFrom(arena, s2);
        final long n = _wcsxfrm(MemorySegment.NULL, string, 0L) + 1L;
        final var s1 = arena.allocate(Handles.WCHAR_T, n);
        _wcsxfrm(s1, string, n);
        return getString(s1);
    }

    /**
     * Transforms the specified string using C's {@code wcsxfrm}, and returns the transformation as a string.
     * <p>
     * The string and the array are allocated in a temporary arena, freed before this method returns. See
     * {@link #wcsxfrm(Arena, String)}.
     *
     * @param s2 the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the transformation.
     * @throws Throwable if the invocation fails.
     */
    public static String wcsxfrm(final String s2) throws Throwable {
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcsxfrm(arena, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _wmemcmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final int result = (int) _F_wmemcmp.HANDLE.invokeExact(s1, s2, n);
        return result;
    }

    /**
     * Compares the first {@code n} wide characters of {@code s1} and {@code s2} using C's {@code wmemcmp}.
     *
     * @param s1 a segment of at least {@code n} wide characters.
     * @param s2 a segment of at least {@code n} wide characters.
     * @param n  the number of wide characters to compare; {@code 0} compares nothing and returns zero.
     * @return an integer greater than, equal to, or less than zero; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; or if {@code s1} or {@code s2} is
     *                                  {@link MemorySegment#NULL}, or smaller than {@code n} wide characters.
     * @throws Throwable                if the invocation fails.
     */
    public static int wmemcmp(final MemorySegment s1, final MemorySegment s2, final long n) throws Throwable {
        final long bytes = validBytes(n, "n");
        requireBytes(s1, bytes, "s1");
        requireBytes(s2, bytes, "s2");
        return _wmemcmp(s1, s2, n);
    }

    // ----------------------------------------------------------------------------------- 7.31.4.5 wide string search

    private static MemorySegment _wcschr(final MemorySegment s, final int c) throws Throwable {
        return (MemorySegment) _F_wcschr.HANDLE.invokeExact(s, c);
    }

    /**
     * Locates the first occurrence of {@code c} in the wide string in the specified segment using C's
     * {@code wcschr}; the terminating null wide character is part of the wide string, so {@code c} of {@code 0}
     * locates it.
     * <p>
     * A generic function in C23; this binds its external declaration.
     *
     * @param s a segment holding a wide string.
     * @param c the wide character to locate.
     * @return a zero-length segment at the located wide character; or {@link MemorySegment#NULL} if not found.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null wide character
     *                                  within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcschr(final MemorySegment s, final int c) throws Throwable {
        return _wcschr(requireWideString(s, "s"), c);
    }

    /**
     * Locates the first occurrence of the specified wide character in the specified string using C's
     * {@code wcschr}, and returns the rest of the string from it.
     *
     * @param arena an arena for allocating the native copy of {@code s}.
     * @param s     the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param c     the wide character to locate; {@code 0} locates the terminating null wide character.
     * @return the part of {@code s} from the located wide character to its end (the empty string for a located
     *         terminating null wide character); or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcschr(final Arena arena, final String s, final int c) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        final var string = allocateFrom(arena, s);
        return Optional.of(_wcschr(string, c))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> getString(string.asSlice(v.address() - string.address())))
                .orElse(null);
    }

    /**
     * Locates the first occurrence of the specified wide character in the specified string using C's
     * {@code wcschr}, and returns the rest of the string from it.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns.
     *
     * @param s the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param c the wide character to locate; {@code 0} locates the terminating null wide character.
     * @return the part of {@code s} from the located wide character to its end; or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcschr(final String s, final int c) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return wcschr(arena, s, c);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcscspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final long result = (long) _F_wcscspn.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Returns the length of the maximum initial segment of the wide string in {@code s1} which consists entirely of
     * wide characters not from the wide string in {@code s2}, using C's {@code wcscspn}.
     *
     * @param s1 a segment holding a wide string to scan.
     * @param s2 a segment holding a wide string of the wide characters to stop at.
     * @return the length of the initial segment, in wide characters.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null wide
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcscspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _wcscspn(requireWideString(s1, "s1"), requireWideString(s2, "s2"));
    }

    /**
     * Computes the length of the maximum initial segment of {@code s1} which consists entirely
     * of wide characters not from {@code s2} using C's {@code wcscspn}.
     *
     * @param arena an arena for allocating the native copies of {@code s1} and {@code s2}.
     * @param s1    the string to span; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2    the set of wide characters; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the length of the segment, in wide characters.
     * @throws Throwable if the invocation fails.
     */
    public static long wcscspn(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _wcscspn(allocateFrom(arena, s1), allocateFrom(arena, s2));
    }

    /**
     * Computes the length of the maximum initial segment of {@code s1} which consists entirely
     * of wide characters not from {@code s2} using C's {@code wcscspn}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to span; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2 the set of wide characters; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the length of the segment, in wide characters.
     * @throws Throwable if the invocation fails.
     */
    public static long wcscspn(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcscspn(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wcspbrk(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_wcspbrk.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Locates the first occurrence in the wide string in {@code s1} of any wide character from the wide string in
     * {@code s2} using C's {@code wcspbrk}.
     * <p>
     * A generic function in C23; this binds its external declaration.
     *
     * @param s1 a segment holding a wide string to search.
     * @param s2 a segment holding a wide string of the wide characters to locate.
     * @return a zero-length segment at the located wide character; or {@link MemorySegment#NULL} if no wide character
     *         from {@code s2} occurs in {@code s1}.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null wide
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcspbrk(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _wcspbrk(requireWideString(s1, "s1"), requireWideString(s2, "s2"));
    }

    /**
     * Locates the first occurrence in {@code s1} of any wide character of {@code s2} using C's {@code wcspbrk},
     * and returns the rest of {@code s1} from it.
     *
     * @param arena an arena for allocating the native copies of {@code s1} and {@code s2}.
     * @param s1    the string to search; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2    the wide characters to locate; encoded as a wide string, see
     *              {@link #allocateFrom(Arena, String)}.
     * @return the part of {@code s1} from the located wide character to its end; or {@code null} if no wide
     *         character of {@code s2} occurs in {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcspbrk(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        final var string = allocateFrom(arena, s1);
        return Optional.of(_wcspbrk(string, allocateFrom(arena, s2)))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> getString(string.asSlice(v.address() - string.address())))
                .orElse(null);
    }

    /**
     * Locates the first occurrence in {@code s1} of any wide character of {@code s2} using C's {@code wcspbrk},
     * and returns the rest of {@code s1} from it.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to search; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2 the wide characters to locate; encoded as a wide string, see
     *           {@link #allocateFrom(Arena, String)}.
     * @return the part of {@code s1} from the located wide character to its end; or {@code null} if no wide
     *         character of {@code s2} occurs in {@code s1}.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcspbrk(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcspbrk(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wcsrchr(final MemorySegment s, final int c) throws Throwable {
        return (MemorySegment) _F_wcsrchr.HANDLE.invokeExact(s, c);
    }

    /**
     * Locates the last occurrence of {@code c} in the wide string in the specified segment using C's
     * {@code wcsrchr}; the terminating null wide character is part of the wide string.
     * <p>
     * A generic function in C23; this binds its external declaration.
     *
     * @param s a segment holding a wide string.
     * @param c the wide character to locate.
     * @return a zero-length segment at the located wide character; or {@link MemorySegment#NULL} if not found.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null wide character
     *                                  within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcsrchr(final MemorySegment s, final int c) throws Throwable {
        return _wcsrchr(requireWideString(s, "s"), c);
    }

    /**
     * Locates the last occurrence of the specified wide character in the specified string using C's
     * {@code wcsrchr}, and returns the rest of the string from it.
     *
     * @param arena an arena for allocating the native copy of {@code s}.
     * @param s     the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param c     the wide character to locate; {@code 0} locates the terminating null wide character.
     * @return the part of {@code s} from the located wide character to its end (the empty string for a located
     *         terminating null wide character); or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcsrchr(final Arena arena, final String s, final int c) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        final var string = allocateFrom(arena, s);
        return Optional.of(_wcsrchr(string, c))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> getString(string.asSlice(v.address() - string.address())))
                .orElse(null);
    }

    /**
     * Locates the last occurrence of the specified wide character in the specified string using C's
     * {@code wcsrchr}, and returns the rest of the string from it.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns.
     *
     * @param s the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param c the wide character to locate; {@code 0} locates the terminating null wide character.
     * @return the part of {@code s} from the located wide character to its end; or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcsrchr(final String s, final int c) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return wcsrchr(arena, s, c);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcsspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final long result = (long) _F_wcsspn.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Returns the length of the maximum initial segment of the wide string in {@code s1} which consists entirely of
     * wide characters from the wide string in {@code s2}, using C's {@code wcsspn}.
     *
     * @param s1 a segment holding a wide string to scan.
     * @param s2 a segment holding a wide string of the wide characters to accept.
     * @return the length of the initial segment, in wide characters.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null wide
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcsspn(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _wcsspn(requireWideString(s1, "s1"), requireWideString(s2, "s2"));
    }

    /**
     * Computes the length of the maximum initial segment of {@code s1} which consists entirely
     * of wide characters from {@code s2} using C's {@code wcsspn}.
     *
     * @param arena an arena for allocating the native copies of {@code s1} and {@code s2}.
     * @param s1    the string to span; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2    the set of wide characters; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the length of the segment, in wide characters.
     * @throws Throwable if the invocation fails.
     */
    public static long wcsspn(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        return _wcsspn(allocateFrom(arena, s1), allocateFrom(arena, s2));
    }

    /**
     * Computes the length of the maximum initial segment of {@code s1} which consists entirely
     * of wide characters from {@code s2} using C's {@code wcsspn}.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to span; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2 the set of wide characters; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the length of the segment, in wide characters.
     * @throws Throwable if the invocation fails.
     */
    public static long wcsspn(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcsspn(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wcsstr(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return (MemorySegment) _F_wcsstr.HANDLE.invokeExact(s1, s2);
    }

    /**
     * Locates the first occurrence in the wide string in {@code s1} of the sequence of wide characters, excluding the
     * terminating null wide character, of the wide string in {@code s2} using C's {@code wcsstr}.
     * <p>
     * A generic function in C23; this binds its external declaration.
     *
     * @param s1 a segment holding a wide string to search.
     * @param s2 a segment holding a wide string to locate.
     * @return a zero-length segment at the located wide string; or {@link MemorySegment#NULL} if not found. If
     *         {@code s2} is an empty wide string, the value of {@code s1}.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null wide
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcsstr(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _wcsstr(requireWideString(s1, "s1"), requireWideString(s2, "s2"));
    }

    /**
     * Locates the first occurrence in {@code s1} of the sequence of wide characters of {@code s2} using C's
     * {@code wcsstr}, and returns the rest of {@code s1} from it.
     *
     * @param arena an arena for allocating the native copies of {@code s1} and {@code s2}.
     * @param s1    the string to search; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2    the sequence to locate; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the part of {@code s1} from the located sequence to its end ({@code s1} itself if {@code s2}
     *         is empty); or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcsstr(final Arena arena, final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        final var string = allocateFrom(arena, s1);
        return Optional.of(_wcsstr(string, allocateFrom(arena, s2)))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> getString(string.asSlice(v.address() - string.address())))
                .orElse(null);
    }

    /**
     * Locates the first occurrence in {@code s1} of the sequence of wide characters of {@code s2} using C's
     * {@code wcsstr}, and returns the rest of {@code s1} from it.
     * <p>
     * The strings are copied into a temporary arena, freed before this method returns.
     *
     * @param s1 the string to search; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param s2 the sequence to locate; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the part of {@code s1} from the located sequence to its end ({@code s1} itself if {@code s2}
     *         is empty); or {@code null} if not found.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String wcsstr(final String s1, final String s2) throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        Objects.requireNonNull(s2, "s2 is null");
        try (var arena = Arena.ofConfined()) {
            return wcsstr(arena, s1, s2);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wcstok(final MemorySegment s1, final MemorySegment s2, final MemorySegment ptr)
            throws Throwable {
        return (MemorySegment) _F_wcstok.HANDLE.invokeExact(s1, s2, ptr);
    }

    /**
     * Breaks the wide string in {@code s1} into a sequence of tokens, each delimited by a wide character from the wide
     * string in {@code s2}, using C's {@code wcstok}.
     * <p>
     * The first call of a sequence takes a non-{@code NULL} {@code s1}, and stores an initial value into the pointer
     * {@code ptr} points to; each subsequent call takes {@link MemorySegment#NULL} for {@code s1}, and the same
     * {@code ptr}, unmodified, and continues from where the previous call stopped. Each call overwrites the delimiter
     * ending its token, in {@code s1}, with a null wide character. Unlike {@code strtok}, the state is the caller's,
     * so sequences may interleave, and run in different threads.
     * <p>
     * A subsequent call cannot be checked: the segment of the first call must stay alive, and its wide string
     * unchanged but for {@code wcstok}'s own writes, until the sequence is no longer continued.
     *
     * @param s1  a segment holding a wide string to break into tokens, starting a sequence; or
     *            {@link MemorySegment#NULL} to continue the sequence of {@code ptr}.
     * @param s2  a segment holding a wide string of the delimiters; not overlapping the wide string of {@code s1}.
     * @param ptr a {@code wchar_t **} where {@code wcstok} keeps its state between calls.
     * @return a zero-length segment at the first wide character of the token; or {@link MemorySegment#NULL} if there
     *         is no token.
     * @throws IllegalArgumentException if {@code s1} has no null wide character within its bounds, or is read-only;
     *                                  if {@code s2} is {@link MemorySegment#NULL}, or has no null wide character
     *                                  within its bounds; if the wide strings of {@code s1} and {@code s2} overlap; or
     *                                  if {@code ptr} is {@link MemorySegment#NULL}, smaller than a pointer, or
     *                                  read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wcstok(final MemorySegment s1, final MemorySegment s2, final MemorySegment ptr)
            throws Throwable {
        Objects.requireNonNull(s1, "s1 is null");
        final long length2 = length(s2, "s2");
        requirePointer(ptr, "ptr", false);
        if (!s1.equals(MemorySegment.NULL)) {
            final long length1 = length(s1, "s1");
            requireWritable(s1, "s1");
            requireDisjoint(s1, (length1 + 1L) * WCHAR_BYTES, s2, (length2 + 1L) * WCHAR_BYTES);
        }
        return _wcstok(s1, s2, ptr);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wmemchr(final MemorySegment s, final int c, final long n) throws Throwable {
        return (MemorySegment) _F_wmemchr.HANDLE.invokeExact(s, c, n);
    }

    /**
     * Locates the first occurrence of {@code c} in the first {@code n} wide characters of the specified segment using
     * C's {@code wmemchr}.
     * <p>
     * A generic function in C23; this binds its external declaration. C reads the wide characters sequentially and
     * stops at the first match; so {@code s} needs only the wide characters up to the match, or {@code n} if there is
     * none.
     *
     * @param s a segment holding {@code c} within its first {@code n} wide characters, or of at least {@code n} wide
     *          characters.
     * @param c the wide character to locate.
     * @param n the number of wide characters to search.
     * @return a zero-length segment at the located wide character; or {@link MemorySegment#NULL} if not found.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; or if {@code s} is
     *                                  {@link MemorySegment#NULL}, or has neither {@code c} within its first {@code n}
     *                                  wide characters nor at least {@code n}.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wmemchr(final MemorySegment s, final int c, final long n) throws Throwable {
        final long bytes = validBytes(n, "n");
        if (indexOf(requireNonNULL(s, "s"), n, c) < 0L) {
            requireBytes(s, bytes, "s");
        }
        return _wmemchr(s, c, n);
    }

    // ------------------------------------------------------------------------------------ 7.31.4.6 miscellaneous

    private static long _wcslen(final MemorySegment s) throws Throwable {
        final long result = (long) _F_wcslen.HANDLE.invokeExact(s);
        return result;
    }

    /**
     * Returns the length of the specified wide string, in wide characters, not counting the terminating null wide
     * character, using C's {@code wcslen}.
     *
     * @param s a segment holding a wide string.
     * @return the number of wide characters before the terminating null wide character.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null wide character
     *                                  within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcslen(final MemorySegment s) throws Throwable {
        return _wcslen(requireWideString(s, "s"));
    }

    /**
     * Computes the length of the specified string, as a wide string, using C's {@code wcslen}.
     *
     * @param arena an arena for allocating the native copy of {@code s}.
     * @param s     the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the number of wide characters that precede the terminating null wide character.
     * @throws Throwable if the invocation fails.
     */
    public static long wcslen(final Arena arena, final String s) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        return _wcslen(allocateFrom(arena, s));
    }

    /**
     * Computes the length of the specified string, as a wide string, using C's {@code wcslen}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns.
     *
     * @param s the string; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @return the number of wide characters that precede the terminating null wide character.
     * @throws Throwable if the invocation fails.
     */
    public static long wcslen(final String s) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return wcslen(arena, s);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _wmemset(final MemorySegment s, final int c, final long n) throws Throwable {
        return (MemorySegment) _F_wmemset.HANDLE.invokeExact(s, c, n);
    }

    /**
     * Copies {@code c} into each of the first {@code n} wide characters of the specified segment using C's
     * {@code wmemset}.
     *
     * @param s the segment to fill; at least {@code n} wide characters.
     * @param c the wide character to fill with.
     * @param n the number of wide characters to fill; may be {@code 0}.
     * @return the value of {@code s}, as a zero-length segment.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}; or if {@code s} is
     *                                  {@link MemorySegment#NULL}, smaller than {@code n} wide characters, or
     *                                  read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment wmemset(final MemorySegment s, final int c, final long n) throws Throwable {
        requireWritableBytes(s, validBytes(n, "n"), "s");
        return _wmemset(s, c, n);
    }

    // ------------------------------------------------------------------------ 7.31.5 wide character time conversion

    private static long _wcsftime(final MemorySegment s, final long maxsize, final MemorySegment format,
                                  final MemorySegment timeptr)
            throws Throwable {
        final long result = (long) _F_wcsftime.HANDLE.invokeExact(s, maxsize, format, timeptr);
        return result;
    }

    private static void checkWcsftime(final MemorySegment s, final long maxsize, final MemorySegment timeptr) {
        requireWritableBytes(s, validBytes(maxsize, "maxsize"), "s");
        requireBytes(timeptr, _Values.require("struct tm").tm, "timeptr");
    }

    /**
     * Places wide characters into the specified array, under control of the specified wide format, from the specified
     * broken-down time, using C's {@code wcsftime}; the wide-character equivalent of {@code strftime}.
     *
     * @param s       the array to place into; at least {@code maxsize} wide characters.
     * @param maxsize the maximum number of wide characters to place, including the terminating null wide character.
     * @param format  a segment holding the wide format; not overlapping the first {@code maxsize} wide characters of
     *                {@code s}.
     * @param timeptr a {@code const struct tm *}; at least {@code sizeof(struct tm)} bytes ({@code 56} on glibc,
     *                musl, and macOS). Its members are not checked.
     * @return the number of wide characters placed, not including the terminating null wide character; or zero if
     *         they, with the null wide character, are more than {@code maxsize}, in which case the contents of
     *         {@code s} are indeterminate.
     * @throws IllegalArgumentException      if {@code maxsize} is not a valid {@code size_t}; if {@code s} is
     *                                       {@link MemorySegment#NULL}, smaller than {@code maxsize} wide characters,
     *                                       or read-only; if {@code format} is {@link MemorySegment#NULL}, has no null
     *                                       wide character within its bounds, or overlaps {@code s}; or if
     *                                       {@code timeptr} is {@link MemorySegment#NULL} or smaller than a
     *                                       {@code struct tm}.
     * @throws UnsupportedOperationException if {@code sizeof(struct tm)} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long wcsftime(final MemorySegment s, final long maxsize, final MemorySegment format,
                                final MemorySegment timeptr)
            throws Throwable {
        checkWcsftime(s, maxsize, timeptr);
        final long length = length(format, "format");
        requireDisjoint(s, maxsize * WCHAR_BYTES, "s", format, (length + 1L) * WCHAR_BYTES, "format");
        return _wcsftime(s, maxsize, format, timeptr);
    }

    /**
     * Formats the specified broken-down time, under control of the specified format, into a string of fewer than
     * {@code maxsize} wide characters using C's {@code wcsftime}.
     * <p>
     * An array of {@code maxsize} wide characters is allocated in {@code arena} and passed as {@code s}. C's
     * {@code wcsftime} returns zero both when the result does not fit and when the result is empty; this method
     * returns {@code null} in both cases.
     *
     * @param arena   an arena for allocating the array, and the native copy of {@code format}.
     * @param maxsize the maximum number of wide characters to place, including the terminating null wide character.
     * @param format  the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param timeptr a {@code const struct tm *}.
     * @return the formatted string, decoded as described in {@link #getString(MemorySegment)}; or {@code null} if C's
     *         {@code wcsftime} returns zero.
     * @throws IllegalArgumentException if {@code maxsize} is negative.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String wcsftime(final Arena arena, final long maxsize, final String format,
                                            final MemorySegment timeptr)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(timeptr, "timeptr is null");
        final var s = arena.allocate(Handles.WCHAR_T, maxsize);
        final long result = _wcsftime(s, maxsize, allocateFrom(arena, format), timeptr);
        return result == 0L ? null : getString(s);
    }

    /**
     * Formats the specified broken-down time, under control of the specified format, into a string of fewer than
     * {@code maxsize} wide characters using C's {@code wcsftime}.
     * <p>
     * The array and the format are allocated in a temporary arena, freed before this method returns. See
     * {@link #wcsftime(Arena, long, String, MemorySegment)}.
     *
     * @param maxsize the maximum number of wide characters to place, including the terminating null wide character.
     * @param format  the format; encoded as a wide string, see {@link #allocateFrom(Arena, String)}.
     * @param timeptr a {@code const struct tm *}.
     * @return the formatted string; or {@code null} if C's {@code wcsftime} returns zero.
     * @throws IllegalArgumentException if {@code maxsize} is negative.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String wcsftime(final long maxsize, final String format, final MemorySegment timeptr)
            throws Throwable {
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(timeptr, "timeptr is null");
        try (var arena = Arena.ofConfined()) {
            return wcsftime(arena, maxsize, format, timeptr);
        }
    }

    // ---------------------------------------------------------- 7.31.6.1 single-byte/wide character conversion

    private static int _btowc(final int c) throws Throwable {
        final int result = (int) _F_btowc.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Converts the specified single-byte character, in the initial shift state, to a wide character using C's
     * {@code btowc}.
     *
     * @param c the character; {@code EOF}, or converted to an {@code unsigned char}.
     * @return the wide character; or {@link Macro#WEOF() WEOF} if {@code c} is {@code EOF}, or does not constitute a
     *         valid single-byte character in the initial shift state.
     * @throws Throwable if the invocation fails.
     */
    public static int btowc(final int c) throws Throwable {
        return _btowc(c);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _wctob(final int c) throws Throwable {
        final int result = (int) _F_wctob.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Converts the specified wide character to its single-byte representation in the initial shift state, if any,
     * using C's {@code wctob}.
     *
     * @param c the wide character; a {@code wint_t}.
     * @return the single-byte representation, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}
     *         if {@code c} does not correspond to a multibyte character of length one in the initial shift state.
     * @throws Throwable if the invocation fails.
     */
    public static int wctob(final int c) throws Throwable {
        return _wctob(c);
    }

    // ------------------------------------------------------------------------------ 7.31.6.2 conversion state

    private static int _mbsinit(final MemorySegment ps) throws Throwable {
        final int result = (int) _F_mbsinit.HANDLE.invokeExact(ps);
        return result;
    }

    /**
     * Determines whether the specified {@code mbstate_t} describes an initial conversion state using C's
     * {@code mbsinit}.
     *
     * @param ps an {@code mbstate_t} of at least {@link #mbstate_t() mbstate_t()}{@code .byteSize()} bytes; or
     *           {@link MemorySegment#NULL}.
     * @return nonzero if {@code ps} is {@link MemorySegment#NULL} or describes an initial conversion state; zero
     *         otherwise.
     * @throws IllegalArgumentException      if {@code ps} is smaller than an {@code mbstate_t}.
     * @throws UnsupportedOperationException if the size of {@code mbstate_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int mbsinit(final MemorySegment ps) throws Throwable {
        if (!Objects.requireNonNull(ps, "ps is null").equals(MemorySegment.NULL)) {
            requireBytes(ps, mbstate_t().byteSize(), "ps");
        }
        return _mbsinit(ps);
    }

    // ---------------------------------------------------- 7.31.6.3 restartable multibyte/wide character conversion

    private static long _mbrlen(final MemorySegment s, final long n, final MemorySegment ps) throws Throwable {
        final long result = (long) _F_mbrlen.HANDLE.invokeExact(s, n, ps);
        return result;
    }

    /**
     * Determines the number of bytes completing the next multibyte character in the specified array using C's
     * {@code mbrlen}; the same as {@code mbrtowc(NULL, s, n, ps)}, but with its own internal state for a {@code ps} of
     * {@link MemorySegment#NULL}.
     *
     * @param s  a segment with a null byte within its first {@code n} bytes, or of at least {@code n} bytes; or
     *           {@link MemorySegment#NULL}, as if {@code ""} with {@code n} of {@code 1}, to reset the state.
     * @param n  the maximum number of bytes to inspect; e.g.
     *           {@link com.github.jinahya.ffmc.stdlib.Stdlib.Macro#MB_CUR_MAX() MB_CUR_MAX}.
     * @param ps an {@code mbstate_t}; or {@link MemorySegment#NULL} for the internal state of {@code mbrlen}.
     * @return a value between {@code 0} and {@code n}, inclusive; {@code -2L} ({@code (size_t)-2}, with an 8-byte
     *         {@code size_t}) if the {@code n} bytes are an incomplete multibyte character; or {@code -1L}
     *         ({@code (size_t)-1}) on an encoding error. With a 4-byte {@code size_t}, these are {@code 0xFFFFFFFEL}
     *         and {@code 0xFFFFFFFFL}.
     * @throws IllegalArgumentException      if {@code n} is not a valid {@code size_t}; if {@code s} has neither a
     *                                       null byte within its first {@code n} bytes nor at least {@code n}; or if
     *                                       {@code ps} is smaller than an {@code mbstate_t}, or read-only.
     * @throws UnsupportedOperationException if the size of {@code mbstate_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long mbrlen(final MemorySegment s, final long n, final MemorySegment ps) throws Throwable {
        Stddef.requireValidSize_t(n);
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireMultibyte(s, n, "s");
        }
        return _mbrlen(s, n, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _mbrtowc(final MemorySegment pwc, final MemorySegment s, final long n, final MemorySegment ps)
            throws Throwable {
        final long result = (long) _F_mbrtowc.HANDLE.invokeExact(pwc, s, n, ps);
        return result;
    }

    /**
     * Converts the next multibyte character in the specified array to a wide character using C's {@code mbrtowc}.
     * <p>
     * C inspects at most {@code n} bytes of {@code s}, and never past a null byte, which is part of no other multibyte
     * character.
     *
     * @param pwc the {@code wchar_t} to store the wide character into; or {@link MemorySegment#NULL} not to store it.
     *            Ignored if {@code s} is {@link MemorySegment#NULL}.
     * @param s   a segment with a null byte within its first {@code n} bytes, or of at least {@code n} bytes; or
     *            {@link MemorySegment#NULL}, as if {@code mbrtowc(NULL, "", 1, ps)}, to reset the state.
     * @param n   the maximum number of bytes to inspect; ignored if {@code s} is {@link MemorySegment#NULL}.
     * @param ps  an {@code mbstate_t}; or {@link MemorySegment#NULL} for the internal state of {@code mbrtowc}.
     * @return {@code 0} if the null wide character was converted; between {@code 1} and {@code n}, the number of bytes
     *         converted; {@code (size_t)-2} if the {@code n} bytes are an incomplete multibyte character (nothing
     *         stored); or {@code (size_t)-1} on an encoding error, with {@code errno} set to {@code EILSEQ}. See
     *         {@link #mbrlen(MemorySegment, long, MemorySegment) mbrlen} for these values in Java.
     * @throws IllegalArgumentException      if {@code n} is not a valid {@code size_t}; if {@code s} has neither a
     *                                       null byte within its first {@code n} bytes nor at least {@code n}; if
     *                                       {@code pwc} is smaller than a {@code wchar_t}, or read-only; or if
     *                                       {@code ps} is smaller than an {@code mbstate_t}, or read-only.
     * @throws UnsupportedOperationException if the size of {@code mbstate_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long mbrtowc(final MemorySegment pwc, final MemorySegment s, final long n, final MemorySegment ps)
            throws Throwable {
        Stddef.requireValidSize_t(n);
        Objects.requireNonNull(pwc, "pwc is null");
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireMultibyte(s, n, "s");
            if (!pwc.equals(MemorySegment.NULL)) {
                requireWritableBytes(pwc, WCHAR_BYTES, "pwc");
            }
        }
        return _mbrtowc(pwc, s, n, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcrtomb(final MemorySegment s, final int wc, final MemorySegment ps) throws Throwable {
        final long result = (long) _F_wcrtomb.HANDLE.invokeExact(s, wc, ps);
        return result;
    }

    /**
     * Converts the specified wide character to a multibyte character, stored into the specified array, using C's
     * {@code wcrtomb}.
     * <p>
     * C stores at most {@code MB_CUR_MAX} bytes; as {@code MB_CUR_MAX} changes with the locale, {@code s} must be at
     * least {@code MB_LEN_MAX} bytes ({@code 16} on glibc, {@code 4} on musl, {@code 6} on macOS), which no locale
     * exceeds.
     *
     * @param s  the array to store into; at least {@code MB_LEN_MAX} bytes. Or {@link MemorySegment#NULL}, as if
     *           {@code wcrtomb(buf, L'\0', ps)} with an internal buffer, to reset the state.
     * @param wc the wide character; ignored if {@code s} is {@link MemorySegment#NULL}.
     * @param ps an {@code mbstate_t}; or {@link MemorySegment#NULL} for the internal state of {@code wcrtomb}.
     * @return the number of bytes stored, including any shift sequences; or {@code (size_t)-1} if {@code wc} is not a
     *         valid wide character, with {@code errno} set to {@code EILSEQ}. See
     *         {@link #mbrlen(MemorySegment, long, MemorySegment) mbrlen} for this value in Java.
     * @throws IllegalArgumentException      if {@code s} is smaller than {@code MB_LEN_MAX} bytes, or read-only; or if
     *                                       {@code ps} is smaller than an {@code mbstate_t}, or read-only.
     * @throws UnsupportedOperationException if {@code MB_LEN_MAX}, or the size of {@code mbstate_t}, is not known for
     *                                       the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long wcrtomb(final MemorySegment s, final int wc, final MemorySegment ps) throws Throwable {
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(s, _Values.require("MB_LEN_MAX").mbLenMax, "s");
        }
        return _wcrtomb(s, wc, requireState(ps));
    }

    // -------------------------------------------------------- 7.31.6.4 restartable multibyte/wide string conversion

    /**
     * Checks the {@code src} of {@code mbsrtowcs} and {@code wcsrtombs}.
     *
     * @param src      the pointer to the source pointer.
     * @param writable whether C writes to {@code src}; i.e. {@code dst} is not {@code NULL}.
     */
    private static void checkSrc(final MemorySegment src, final boolean writable) {
        requireBytes(src, ValueLayout.ADDRESS.byteSize(), "src");
        if (writable) {
            requireWritable(src, "src");
        }
        if (src.get(ValueLayout.ADDRESS.withByteAlignment(1L), 0L).equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("*src is NULL");
        }
    }

    private static long _mbsrtowcs(final MemorySegment dst, final MemorySegment src, final long len,
                                   final MemorySegment ps)
            throws Throwable {
        final long result = (long) _F_mbsrtowcs.HANDLE.invokeExact(dst, src, len, ps);
        return result;
    }

    /**
     * Converts the multibyte string indirectly pointed to by {@code src} to a wide string using C's
     * {@code mbsrtowcs}.
     * <p>
     * Conversion continues up to and including the terminating null character, which is also stored; it stops
     * earlier on an invalid multibyte character, or (if {@code dst} is not {@code NULL}) when {@code len} wide
     * characters have been stored. If {@code dst} is not {@code NULL}, {@code *src} is set to {@code NULL} (if the null
     * character was reached), or to just past the last multibyte character converted.
     * <p>
     * The multibyte string {@code *src} points to is not checked; it must be null-terminated, and alive.
     *
     * @param dst the array to store the wide characters into, of at least {@code len} wide characters; or
     *            {@link MemorySegment#NULL} to only count them, in which case {@code len} is ignored.
     * @param src a {@code const char **}, holding a non-{@code NULL} pointer to the multibyte string.
     * @param len the maximum number of wide characters to store into {@code dst}.
     * @param ps  an {@code mbstate_t}; or {@link MemorySegment#NULL} for the internal state of {@code mbsrtowcs}.
     * @return the number of multibyte characters converted, not including the terminating null character; or
     *         {@code (size_t)-1} on an encoding error, with {@code errno} set to {@code EILSEQ}.
     * @throws IllegalArgumentException      if {@code len} is not a valid {@code size_t}; if {@code dst} is smaller
     *                                       than {@code len} wide characters, or read-only; if {@code src} is
     *                                       {@link MemorySegment#NULL}, smaller than a pointer, read-only (with a
     *                                       {@code dst}), or holds {@code NULL}; or if {@code ps} is smaller than an
     *                                       {@code mbstate_t}, or read-only.
     * @throws UnsupportedOperationException if the size of {@code mbstate_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long mbsrtowcs(final MemorySegment dst, final MemorySegment src, final long len,
                                 final MemorySegment ps)
            throws Throwable {
        final long bytes = validBytes(len, "len");
        final boolean store = !Objects.requireNonNull(dst, "dst is null").equals(MemorySegment.NULL);
        if (store) {
            requireWritableBytes(dst, bytes, "dst");
        }
        checkSrc(src, store);
        return _mbsrtowcs(dst, src, len, requireState(ps));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wcsrtombs(final MemorySegment dst, final MemorySegment src, final long len,
                                   final MemorySegment ps)
            throws Throwable {
        final long result = (long) _F_wcsrtombs.HANDLE.invokeExact(dst, src, len, ps);
        return result;
    }

    /**
     * Converts the wide string indirectly pointed to by {@code src} to a multibyte string using C's
     * {@code wcsrtombs}.
     * <p>
     * Conversion continues up to and including the terminating null wide character, which is also stored; it stops
     * earlier on a wide character which is not a valid multibyte character, or (if {@code dst} is not {@code NULL})
     * when the next multibyte character would exceed {@code len} bytes. If {@code dst} is not {@code NULL},
     * {@code *src} is set to {@code NULL} (if the null wide character was reached), or to just past the last wide
     * character converted.
     * <p>
     * The wide string {@code *src} points to is not checked; it must be null-terminated, and alive.
     *
     * @param dst the array to store the multibyte characters into, of at least {@code len} bytes; or
     *            {@link MemorySegment#NULL} to only count them, in which case {@code len} is ignored.
     * @param src a {@code const wchar_t **}, holding a non-{@code NULL} pointer to the wide string.
     * @param len the maximum number of bytes to store into {@code dst}.
     * @param ps  an {@code mbstate_t}; or {@link MemorySegment#NULL} for the internal state of {@code wcsrtombs}.
     * @return the number of bytes of the multibyte string, not including the terminating null character; or
     *         {@code (size_t)-1} on an encoding error, with {@code errno} set to {@code EILSEQ}.
     * @throws IllegalArgumentException      if {@code len} is not a valid {@code size_t}; if {@code dst} is smaller
     *                                       than {@code len} bytes, or read-only; if {@code src} is
     *                                       {@link MemorySegment#NULL}, smaller than a pointer, read-only (with a
     *                                       {@code dst}), or holds {@code NULL}; or if {@code ps} is smaller than an
     *                                       {@code mbstate_t}, or read-only.
     * @throws UnsupportedOperationException if the size of {@code mbstate_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long wcsrtombs(final MemorySegment dst, final MemorySegment src, final long len,
                                 final MemorySegment ps)
            throws Throwable {
        Stddef.requireValidSize_t(len);
        final boolean store = !Objects.requireNonNull(dst, "dst is null").equals(MemorySegment.NULL);
        if (store) {
            requireWritableBytes(dst, len, "dst");
        }
        checkSrc(src, store);
        return _wcsrtombs(dst, src, len, requireState(ps));
    }

    private Wchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
