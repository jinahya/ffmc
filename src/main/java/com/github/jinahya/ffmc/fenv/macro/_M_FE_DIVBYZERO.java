package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_DIVBYZERO}, from {@code <fenv.h>}; the "divide-by-zero" floating-point exception.
 */
public final class _M_FE_DIVBYZERO {

    /**
     * Returns the value of {@code FE_DIVBYZERO}; the "divide-by-zero" floating-point exception.
     *
     * @return the value of {@code FE_DIVBYZERO}; {@code 2} on aarch64, {@code 4} on x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_DIVBYZERO").feDivbyzero;
    }

    private _M_FE_DIVBYZERO() {
        throw new AssertionError("instantiation is not allowed");
    }
}
