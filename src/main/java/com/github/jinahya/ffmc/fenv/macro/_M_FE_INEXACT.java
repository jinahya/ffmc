package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_INEXACT}, from {@code <fenv.h>}; the "inexact" floating-point exception.
 */
public final class _M_FE_INEXACT {

    /**
     * Returns the value of {@code FE_INEXACT}; the "inexact" floating-point exception.
     *
     * @return the value of {@code FE_INEXACT}; {@code 16} on aarch64, {@code 32} on x86_64.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_INEXACT").feInexact;
    }

    private _M_FE_INEXACT() {
        throw new AssertionError("instantiation is not allowed");
    }
}
