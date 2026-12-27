package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_fsub {

    /**
     * {@code float fsub(double x, double y);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fsub", FunctionDescriptor.of(JAVA_FLOAT, JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_fsub() {
        throw new AssertionError("instantiation is not allowed");
    }
}
