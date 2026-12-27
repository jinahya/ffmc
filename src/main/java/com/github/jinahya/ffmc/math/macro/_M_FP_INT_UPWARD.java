package com.github.jinahya.ffmc.math.macro;

/**
 * {@code FP_INT_UPWARD}, from {@code <math.h>}; the rounding direction of {@code ceil}, for {@code fromfp} and its relatives.
 */
public final class _M_FP_INT_UPWARD {

    /**
     * Returns the value of {@code FP_INT_UPWARD}; the rounding direction of {@code ceil}, for {@code fromfp} and
     * its relatives.
     *
     * @return the value of {@code FP_INT_UPWARD}; {@code 0} on glibc.
     * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
     *                                       macOS).
     */
    public static int value() {
        return _Values.require("FP_INT_UPWARD").fpInt("FP_INT_UPWARD", 0);
    }

    private _M_FP_INT_UPWARD() {
        throw new AssertionError("instantiation is not allowed");
    }
}
