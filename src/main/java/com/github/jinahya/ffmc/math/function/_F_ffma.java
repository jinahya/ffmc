package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_ffma {

    /**
     * {@code float ffma(double x, double y, double z);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ffma", FunctionDescriptor.of(JAVA_FLOAT, JAVA_DOUBLE, JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_ffma() {
        throw new AssertionError("instantiation is not allowed");
    }
}
