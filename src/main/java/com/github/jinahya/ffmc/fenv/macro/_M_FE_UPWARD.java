package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_UPWARD}, from {@code <fenv.h>}; rounding toward positive infinity.
 */
public final class _M_FE_UPWARD {

    /**
     * Returns the value of {@code FE_UPWARD}; rounding toward positive infinity.
     *
     * @return the value of {@code FE_UPWARD}; {@code 0x400000} on aarch64, {@code 0x800} on x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_UPWARD").feUpward;
    }

    private _M_FE_UPWARD() {
        throw new AssertionError("instantiation is not allowed");
    }
}
