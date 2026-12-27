package com.github.jinahya.ffmc.fenv.macro;

import com.github.jinahya.ffmc.Fenv;

import java.lang.foreign.MemorySegment;

/**
 * {@code FE_DFL_MODE}, from {@code <fenv.h>}; a pointer to the default floating-point control modes.
 */
public final class _M_FE_DFL_MODE {

    /**
     * Returns the value of {@code FE_DFL_MODE}; a pointer to the default floating-point control modes, for
     * {@link Fenv#fesetmode(MemorySegment) fesetmode}.
     * <p>
     * On glibc, it is the special address {@code ((const femode_t *) -1)}, returned as a zero-length segment which
     * must not be accessed. musl and macOS define neither {@code FE_DFL_MODE} nor {@code femode_t}.
     *
     * @return the value of {@code FE_DFL_MODE}.
     * @throws UnsupportedOperationException if the value is not known, or not defined, for the current platform.
     */
    public static MemorySegment value() {
        if (!_Values.require("FE_DFL_MODE").dflModeMinusOne) {
            throw new UnsupportedOperationException("FE_DFL_MODE is not defined on this platform");
        }
        return MemorySegment.ofAddress(-1L);
    }

    private _M_FE_DFL_MODE() {
        throw new AssertionError("instantiation is not allowed");
    }
}
