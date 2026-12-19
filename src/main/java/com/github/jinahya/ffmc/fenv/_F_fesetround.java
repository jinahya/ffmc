package com.github.jinahya.ffmc.fenv;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fesetround {

    /**
     * {@code int fesetround(int rnd);}
     */
    static final MethodHandle HANDLE = Handles.downcall("fesetround", FunctionDescriptor.of(JAVA_INT, JAVA_INT));

    private _F_fesetround() {
        throw new AssertionError("instantiation is not allowed");
    }
}
