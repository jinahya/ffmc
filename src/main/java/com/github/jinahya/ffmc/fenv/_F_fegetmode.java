package com.github.jinahya.ffmc.fenv;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fegetmode {

    /**
     * {@code int fegetmode(femode_t *modep);}
     */
    static final MethodHandle HANDLE = Handles.downcall("fegetmode", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_fegetmode() {
        throw new AssertionError("instantiation is not allowed");
    }
}
