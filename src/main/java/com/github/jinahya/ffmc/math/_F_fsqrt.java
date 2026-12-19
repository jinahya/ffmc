package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_fsqrt {

    /**
     * {@code float fsqrt(double x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fsqrt", FunctionDescriptor.of(JAVA_FLOAT, JAVA_DOUBLE));
    }

    private _F_fsqrt() {
        throw new AssertionError("instantiation is not allowed");
    }
}
