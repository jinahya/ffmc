package com.github.jinahya.ffmc.uchar.macro;

import com.github.jinahya.ffmc.internal.Libc;

/**
 * Values for {@code <uchar.h>}, per C library known; see {@link Libc}.
 * <p>
 * The values were taken by compiling a C program, printing {@code sizeof(mbstate_t)}, {@code _Alignof(mbstate_t)},
 * and {@code MB_LEN_MAX}, against each library's headers, on aarch64: glibc 2.41 (Debian; {@code gcc:latest}), musl
 * 1.2.6 (Alpine), and macOS 27 (arm64, libSystem; with {@code <wchar.h>}, as macOS has no {@code <uchar.h>}).
 * <table>
 *   <caption>Values per C library</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code sizeof(mbstate_t)}</td><td>8</td><td>8</td><td>128</td></tr>
 *   <tr><td>{@code _Alignof(mbstate_t)}</td><td>4</td><td>4</td><td>8</td></tr>
 *   <tr><td>{@code MB_LEN_MAX}</td><td>16</td><td>4</td><td>6</td></tr>
 * </table>
 */
public enum _Values {

    GLIBC(8, 4, 16),

    MUSL(8, 4, 4),

    DARWIN(128, 8, 6);

    /**
     * Returns the values of the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "mbstate_t"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return valueOf(Libc.require(what).name());
    }

    _Values(final long mbstateTBytes, final long mbstateTAlignment, final int mbLenMax) {
        this.mbstateTBytes = mbstateTBytes;
        this.mbstateTAlignment = mbstateTAlignment;
        this.mbLenMax = mbLenMax;
    }

    /**
     * {@code sizeof(mbstate_t)}.
     */
    public final long mbstateTBytes;

    /**
     * {@code _Alignof(mbstate_t)}.
     */
    public final long mbstateTAlignment;

    /**
     * {@code MB_LEN_MAX}, from {@code <limits.h>}; the maximum number of bytes in a multibyte character, for any
     * supported locale.
     */
    public final int mbLenMax;
}
