package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_fmin {

    /**
     * {@code double fmin(double x, double y);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fmin", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_fmin() {
        throw new AssertionError("instantiation is not allowed");
    }
}
