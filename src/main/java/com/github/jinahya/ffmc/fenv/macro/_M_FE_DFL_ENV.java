package com.github.jinahya.ffmc.fenv.macro;

import com.github.jinahya.ffmc.Fenv;
import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.MemorySegment;
import com.github.jinahya.ffmc.fenv.type._T_fenv_t;

/**
 * {@code FE_DFL_ENV}, from {@code <fenv.h>}; a pointer to the default floating-point environment.
 */
public final class _M_FE_DFL_ENV {

    /**
     * Returns the value of {@code FE_DFL_ENV}; a pointer to the default floating-point environment, the one
     * installed at program startup, for {@link Fenv#fesetenv(MemorySegment) fesetenv} and
     * {@link Fenv#feupdateenv(MemorySegment) feupdateenv}.
     * <p>
     * On glibc and musl, it is not an object but the special address {@code ((const fenv_t *) -1)}, returned as a
     * zero-length segment which must not be accessed; on macOS, it is {@code &_FE_DFL_ENV}, the address of a
     * global variable of the C library, returned as a read-only segment of {@link _T_fenv_t#layout()}'s size.
     *
     * @return the value of {@code FE_DFL_ENV}.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static MemorySegment value() {
        final var values = _Values.require("FE_DFL_ENV");
        if (values.dflEnvMinusOne) {
            return MemorySegment.ofAddress(-1L);
        }
        return Handles.find(_Values.DARWIN_FE_DFL_ENV)
                .map(s -> s.reinterpret(values.fenvSize).asReadOnly())
                .orElseThrow(() -> new UnsupportedOperationException(
                        "FE_DFL_ENV: " + _Values.DARWIN_FE_DFL_ENV + " not found"));
    }

    private _M_FE_DFL_ENV() {
        throw new AssertionError("instantiation is not allowed");
    }
}
