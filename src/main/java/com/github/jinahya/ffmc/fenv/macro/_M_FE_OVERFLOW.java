package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_OVERFLOW}, from {@code <fenv.h>}; the "overflow" floating-point exception.
 */
public final class _M_FE_OVERFLOW {

    /**
     * Returns the value of {@code FE_OVERFLOW}; the "overflow" floating-point exception.
     *
     * @return the value of {@code FE_OVERFLOW}; {@code 4} on aarch64, {@code 8} on x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_OVERFLOW").feOverflow;
    }

    private _M_FE_OVERFLOW() {
        throw new AssertionError("instantiation is not allowed");
    }
}
