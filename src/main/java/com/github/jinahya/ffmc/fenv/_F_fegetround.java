package com.github.jinahya.ffmc.fenv;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fegetround {

    /**
     * {@code int fegetround(void);}
     */
    static final MethodHandle HANDLE = Handles.downcall("fegetround", FunctionDescriptor.of(JAVA_INT));

    private _F_fegetround() {
        throw new AssertionError("instantiation is not allowed");
    }
}
