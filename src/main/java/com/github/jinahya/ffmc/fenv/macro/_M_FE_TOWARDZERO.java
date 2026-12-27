package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_TOWARDZERO}, from {@code <fenv.h>}; rounding toward zero.
 */
public final class _M_FE_TOWARDZERO {

    /**
     * Returns the value of {@code FE_TOWARDZERO}; rounding toward zero.
     *
     * @return the value of {@code FE_TOWARDZERO}; {@code 0xc00000} on aarch64, {@code 0xc00} on x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_TOWARDZERO").feTowardzero;
    }

    private _M_FE_TOWARDZERO() {
        throw new AssertionError("instantiation is not allowed");
    }
}
