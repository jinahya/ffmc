package com.github.jinahya.ffmc.math.macro;

/**
 * {@code FP_INT_TONEAREST}, from {@code <math.h>}; the rounding direction of {@code roundeven}, for {@code fromfp} and its relatives.
 */
public final class _M_FP_INT_TONEAREST {

    /**
     * Returns the value of {@code FP_INT_TONEAREST}; the rounding direction of {@code roundeven}, for
     * {@code fromfp} and its relatives.
     *
     * @return the value of {@code FP_INT_TONEAREST}; {@code 4} on glibc.
     * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
     *                                       macOS).
     */
    public static int value() {
        return _Values.require("FP_INT_TONEAREST").fpInt("FP_INT_TONEAREST", 4);
    }

    private _M_FP_INT_TONEAREST() {
        throw new AssertionError("instantiation is not allowed");
    }
}
