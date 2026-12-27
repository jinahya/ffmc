package com.github.jinahya.ffmc.wchar.type;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * {@code wchar_t}; an integer type whose range of values can represent distinct codes for all members of the largest
 * extended character set; and its strings, as Java strings.
 */
public final class _T_wchar_t {

    /**
     * The layout of {@code wchar_t}, taken from the native linker's canonical layouts; 4 bytes on glibc, musl, and
     * macOS.
     */
    public static final ValueLayout LAYOUT = Handles.WCHAR_T;

    /**
     * The size of {@code wchar_t}, in bytes.
     */
    public static final long BYTES = LAYOUT.byteSize();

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
        final var segment = arena.allocate(bytes.length + BYTES, BYTES); // zeroed; so terminated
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
        if (s.equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("s is NULL");
        }
        requireWchar4();
        long length = 0L;
        for (final long end = s.byteSize() / BYTES; length < end && s.getAtIndex(ValueLayout.JAVA_INT_UNALIGNED, length) != 0; length++) {
        }
        if (length == s.byteSize() / BYTES) {
            throw new IllegalArgumentException("s has no null wide character within its " + s.byteSize() + " byte(s)");
        }
        // not with a UTF-32 decoder, which would take a leading U+FEFF for a byte order mark
        final var builder = new StringBuilder(Math.toIntExact(length));
        for (long i = 0L; i < length; i++) {
            final int c = s.getAtIndex(ValueLayout.JAVA_INT_UNALIGNED, i);
            final boolean scalar = Character.isValidCodePoint(c) && (c < 0xD800 || c > 0xDFFF);
            builder.appendCodePoint(scalar ? c : 0xFFFD);
        }
        return builder.toString();
    }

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

    /**
     * Checks that {@code wchar_t} is 4 bytes, as the wide strings of this binding assume.
     *
     * @throws UnsupportedOperationException if {@code wchar_t} is not 4 bytes.
     */
    public static void requireWchar4() {
        if (BYTES != Integer.BYTES) {
            throw new UnsupportedOperationException("unsupported size of wchar_t: " + BYTES);
        }
    }

    private _T_wchar_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
