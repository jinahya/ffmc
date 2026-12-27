package com.github.jinahya.ffmc.math.macro;

/**
 * {@code FP_INT_TONEARESTFROMZERO}, from {@code <math.h>}; the rounding direction of {@code round}, for {@code fromfp} and its relatives.
 */
public final class _M_FP_INT_TONEARESTFROMZERO {

    /**
     * Returns the value of {@code FP_INT_TONEARESTFROMZERO}; the rounding direction of {@code round}, for
     * {@code fromfp} and its relatives.
     *
     * @return the value of {@code FP_INT_TONEARESTFROMZERO}; {@code 3} on glibc.
     * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
     *                                       macOS).
     */
    public static int value() {
        return _Values.require("FP_INT_TONEARESTFROMZERO").fpInt("FP_INT_TONEARESTFROMZERO", 3);
    }

    private _M_FP_INT_TONEARESTFROMZERO() {
        throw new AssertionError("instantiation is not allowed");
    }
}
