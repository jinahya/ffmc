package com.github.jinahya.ffmc.fenv.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fesetmode {

    /**
     * {@code int fesetmode(const femode_t *modep);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("fesetmode", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_fesetmode() {
        throw new AssertionError("instantiation is not allowed");
    }
}
