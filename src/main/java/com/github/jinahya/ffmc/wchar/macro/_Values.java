package com.github.jinahya.ffmc.wchar.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.util.Optional;

/**
 * Values for {@code <wchar.h>}, per C library known; see {@link Libc}.
 * <p>
 * The values were taken by compiling a C program, printing {@code sizeof} and {@code _Alignof} of {@code mbstate_t}
 * and {@code struct tm}, the size and signedness of {@code wchar_t} and {@code wint_t}, {@code WEOF}, and
 * {@code MB_LEN_MAX}, against each library's headers, on aarch64: glibc 2.41 (Debian; {@code gcc:latest}), musl 1.2.6
 * (Alpine), and macOS (arm64, libSystem).
 * <table>
 *   <caption>Values per C library</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code sizeof(wchar_t)}</td><td>4</td><td>4</td><td>4</td></tr>
 *   <tr><td>{@code sizeof(wint_t)}</td><td>4, unsigned</td><td>4, unsigned</td><td>4, signed</td></tr>
 *   <tr><td>{@code WEOF}</td><td>{@code 0xFFFFFFFFu}</td><td>{@code 0xFFFFFFFFu}</td><td>{@code -1}</td></tr>
 *   <tr><td>{@code sizeof(mbstate_t)}, {@code _Alignof(mbstate_t)}</td><td>8, 4</td><td>8, 4</td>
 *       <td>128, 8</td></tr>
 *   <tr><td>{@code sizeof(struct tm)}, {@code _Alignof(struct tm)}</td><td>56, 8</td><td>56, 8</td><td>56, 8</td></tr>
 *   <tr><td>{@code MB_LEN_MAX}</td><td>16</td><td>4</td><td>6</td></tr>
 * </table>
 * In a UTF-8 locale ({@code C.UTF-8}), {@code mbsrtowcs} converts U+00E9, U+1F600, and U+4E2D to the {@code wchar_t}
 * values {@code 0xE9}, {@code 0x1F600}, and {@code 0x4E2D} on each; i.e. {@code wchar_t} holds UTF-32 code points.
 * glibc and musl define {@code __STDC_ISO_10646__}; macOS does not.
 */
public enum _Values {

    GLIBC(8, 4, 56, 16),

    MUSL(8, 4, 56, 4),

    DARWIN(128, 8, 56, 6);

    /**
     * The values of the C library of the current platform; empty if not known.
     */
    private static final Optional<_Values> CURRENT = Libc.current().map(l -> valueOf(l.name()));

    /**
     * Returns the values of the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "mbstate_t"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }

    _Values(final int mbstateT, final int mbstateTAlignment, final int tm, final int mbLenMax) {
        this.mbstateT = mbstateT;
        this.mbstateTAlignment = mbstateTAlignment;
        this.tm = tm;
        this.mbLenMax = mbLenMax;
    }

    /**
     * {@code sizeof(mbstate_t)}.
     */
    public final int mbstateT;

    /**
     * {@code _Alignof(mbstate_t)}.
     */
    public final int mbstateTAlignment;

    /**
     * {@code sizeof(struct tm)}.
     */
    public final int tm;

    /**
     * {@code MB_LEN_MAX}, from {@code <limits.h>}; the maximum number of bytes in a multibyte character, for any
     * supported locale.
     */
    public final int mbLenMax;
}
