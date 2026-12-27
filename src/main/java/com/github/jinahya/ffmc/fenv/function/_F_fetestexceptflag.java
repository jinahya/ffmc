package com.github.jinahya.ffmc.fenv.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fetestexceptflag {

    /**
     * {@code int fetestexceptflag(const fexcept_t *flagp, int excepts);}
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "fetestexceptflag", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));

    private _F_fetestexceptflag() {
        throw new AssertionError("instantiation is not allowed");
    }
}
