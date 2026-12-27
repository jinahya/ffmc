package com.github.jinahya.ffmc.stdlib.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.util.Optional;

/**
 * Values for {@code <stdlib.h>}, per C library known; see {@link Libc}.
 * <p>
 * The values were taken by compiling a C program, printing {@code RAND_MAX}, {@code MB_LEN_MAX}, and {@code sizeof} and
 * {@code offsetof} of the members of {@code div_t}, {@code ldiv_t}, and {@code lldiv_t}, against each library's
 * headers, on aarch64: glibc 2.41 (Debian; {@code gcc:latest}), musl 1.2.6 (Alpine), and macOS (arm64, libSystem).
 * <table>
 *   <caption>Values per C library</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code RAND_MAX}</td><td>2147483647</td><td>2147483647</td><td>2147483647</td></tr>
 *   <tr><td>{@code MB_LEN_MAX}</td><td>16</td><td>4</td><td>6</td></tr>
 *   <tr><td>{@code MB_CUR_MAX} expands to</td><td>{@code __ctype_get_mb_cur_max()}</td>
 *       <td>{@code __ctype_get_mb_cur_max()}</td><td>{@code ___mb_cur_max()}</td></tr>
 *   <tr><td>{@code div_t}, {@code ldiv_t}, {@code lldiv_t}</td>
 *       <td colspan="3">{@code quot} first, then {@code rem}; no padding</td></tr>
 * </table>
 */
public enum _Values {

    GLIBC(2147483647, 16, "__ctype_get_mb_cur_max", true, true),

    MUSL(2147483647, 4, "__ctype_get_mb_cur_max", true, true),

    DARWIN(2147483647, 6, "___mb_cur_max", false, true);

    /**
     * The values of the C library of the current platform; empty if not known.
     */
    private static final Optional<_Values> CURRENT = Libc.current().map(l -> valueOf(l.name()));

    /**
     * Returns the values of the C library of the current platform.
     *
     * @return the values of the C library of the current platform; empty if not known.
     */
    public static Optional<_Values> current() {
        return CURRENT;
    }

    /**
     * Returns the values of the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "MB_LEN_MAX"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }

    _Values(final int randMax, final int mbLenMax, final String mbCurMax, final boolean mbCurMaxSize_t,
            final boolean quotFirst) {
        this.randMax = randMax;
        this.mbLenMax = mbLenMax;
        this.mbCurMax = mbCurMax;
        this.mbCurMaxSize_t = mbCurMaxSize_t;
        this.quotFirst = quotFirst;
    }

    /**
     * {@code RAND_MAX}; the maximum value returned by {@code rand}.
     */
    public final int randMax;

    /**
     * {@code MB_LEN_MAX}, from {@code <limits.h>}; the maximum number of bytes in a multibyte character, for any
     * supported locale.
     */
    public final int mbLenMax;

    /**
     * The name of the function {@code MB_CUR_MAX} expands to a call of.
     */
    public final String mbCurMax;

    /**
     * Whether the function {@link #mbCurMax} returns {@code size_t}; {@code int} otherwise.
     */
    public final boolean mbCurMaxSize_t;

    /**
     * Whether {@code quot} precedes {@code rem} in {@code div_t}, {@code ldiv_t}, and {@code lldiv_t}; C allows either
     * order.
     */
    public final boolean quotFirst;
}
