package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_DOWNWARD}, from {@code <fenv.h>}; rounding toward negative infinity.
 */
public final class _M_FE_DOWNWARD {

    /**
     * Returns the value of {@code FE_DOWNWARD}; rounding toward negative infinity.
     *
     * @return the value of {@code FE_DOWNWARD}; {@code 0x800000} on aarch64, {@code 0x400} on x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_DOWNWARD").feDownward;
    }

    private _M_FE_DOWNWARD() {
        throw new AssertionError("instantiation is not allowed");
    }
}
