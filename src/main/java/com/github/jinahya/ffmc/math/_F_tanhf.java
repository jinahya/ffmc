package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_tanhf {

    /**
     * {@code float tanhf(float x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("tanhf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_tanhf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
