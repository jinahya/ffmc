package com.github.jinahya.ffmc.math.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.util.Optional;

/**
 * Values of {@code <math.h>}, per C library known; see {@code Libc}.
 * <p>
 * The values were taken by compiling against each library's {@code <math.h>}, with {@code -std=c2x}: glibc 2.41
 * (Debian, aarch64), musl 1.2.6 (Alpine), and macOS 27 (libSystem, arm64). musl and macOS define neither the math
 * rounding direction macros nor the functions taking them.
 */
public enum _Values {

    GLIBC(new int[] {0, 1, 2, 3, 4}),

    MUSL(null),

    DARWIN(null);

    /**
     * The values of the C library of the current platform; empty if not known.
     */
    public static final Optional<_Values> CURRENT = Libc.CURRENT.map(l -> valueOf(l.name()));


    /**
     * Returns the values of the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "FP_INT_UPWARD"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }

    _Values(final int[] fpInt) {
        this.fpInt = fpInt;
    }

    /**
     * Returns one of the math rounding direction macros.
     *
     * @param name  the name of the macro, for the message; e.g. {@code "FP_INT_UPWARD"}.
     * @param index the index of the macro: {@code 0} for {@code FP_INT_UPWARD}, {@code 1} for {@code FP_INT_DOWNWARD},
     *              {@code 2} for {@code FP_INT_TOWARDZERO}, {@code 3} for {@code FP_INT_TONEARESTFROMZERO}, and
     *              {@code 4} for {@code FP_INT_TONEAREST}.
     * @return the value of the macro.
     * @throws UnsupportedOperationException if the macro is not defined by this C library.
     */
    public int fpInt(final String name, final int index) {
        if (fpInt == null) {
            throw new UnsupportedOperationException(name + " is not defined on " + name());
        }
        return fpInt[index];
    }

    /**
     * {@code FP_INT_UPWARD}, {@code FP_INT_DOWNWARD}, {@code FP_INT_TOWARDZERO}, {@code FP_INT_TONEARESTFROMZERO}, and
     * {@code FP_INT_TONEAREST}; {@code null} if not defined.
     */
    private final int[] fpInt;
}
