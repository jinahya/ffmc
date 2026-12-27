package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_INVALID}, from {@code <fenv.h>}; the "invalid" floating-point exception.
 */
public final class _M_FE_INVALID {

    /**
     * Returns the value of {@code FE_INVALID}; the "invalid" floating-point exception.
     *
     * @return the value of {@code FE_INVALID}; {@code 1} on aarch64 and x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_INVALID").feInvalid;
    }

    private _M_FE_INVALID() {
        throw new AssertionError("instantiation is not allowed");
    }
}
