package com.github.jinahya.ffmc.math.macro;

/**
 * {@code FP_INT_DOWNWARD}, from {@code <math.h>}; the rounding direction of {@code floor}, for {@code fromfp} and its relatives.
 */
public final class _M_FP_INT_DOWNWARD {

    /**
     * Returns the value of {@code FP_INT_DOWNWARD}; the rounding direction of {@code floor}, for {@code fromfp} and
     * its relatives.
     *
     * @return the value of {@code FP_INT_DOWNWARD}; {@code 1} on glibc.
     * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
     *                                       macOS).
     */
    public static int value() {
        return _Values.require("FP_INT_DOWNWARD").fpInt("FP_INT_DOWNWARD", 1);
    }

    private _M_FP_INT_DOWNWARD() {
        throw new AssertionError("instantiation is not allowed");
    }
}
