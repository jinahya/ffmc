package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_expf {

    /**
     * {@code float expf(float x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("expf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_expf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
