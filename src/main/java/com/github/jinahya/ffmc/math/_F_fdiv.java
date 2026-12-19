package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_fdiv {

    /**
     * {@code float fdiv(double x, double y);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fdiv", FunctionDescriptor.of(JAVA_FLOAT, JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_fdiv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
