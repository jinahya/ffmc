package com.github.jinahya.ffmc.math.macro;

/**
 * {@code FP_INT_TOWARDZERO}, from {@code <math.h>}; the rounding direction of {@code trunc}, for {@code fromfp} and its relatives.
 */
public final class _M_FP_INT_TOWARDZERO {

    /**
     * Returns the value of {@code FP_INT_TOWARDZERO}; the rounding direction of {@code trunc}, for {@code fromfp}
     * and its relatives.
     *
     * @return the value of {@code FP_INT_TOWARDZERO}; {@code 2} on glibc.
     * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
     *                                       macOS).
     */
    public static int value() {
        return _Values.require("FP_INT_TOWARDZERO").fpInt("FP_INT_TOWARDZERO", 2);
    }

    private _M_FP_INT_TOWARDZERO() {
        throw new AssertionError("instantiation is not allowed");
    }
}
