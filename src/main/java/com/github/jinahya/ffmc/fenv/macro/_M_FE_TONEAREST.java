package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_TONEAREST}, from {@code <fenv.h>}; rounding to nearest, ties to even.
 */
public final class _M_FE_TONEAREST {

    /**
     * Returns the value of {@code FE_TONEAREST}; rounding to nearest, ties to even; the default, and the only
     * direction Java's arithmetic is defined for.
     *
     * @return the value of {@code FE_TONEAREST}; {@code 0} on aarch64 and x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_TONEAREST").feTonearest;
    }

    private _M_FE_TONEAREST() {
        throw new AssertionError("instantiation is not allowed");
    }
}
