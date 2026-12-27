package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_UNDERFLOW}, from {@code <fenv.h>}; the "underflow" floating-point exception.
 */
public final class _M_FE_UNDERFLOW {

    /**
     * Returns the value of {@code FE_UNDERFLOW}; the "underflow" floating-point exception.
     *
     * @return the value of {@code FE_UNDERFLOW}; {@code 8} on aarch64, {@code 16} on x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_UNDERFLOW").feUnderflow;
    }

    private _M_FE_UNDERFLOW() {
        throw new AssertionError("instantiation is not allowed");
    }
}
