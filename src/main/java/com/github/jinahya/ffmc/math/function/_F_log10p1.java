package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_log10p1 {

    /**
     * {@code double log10p1(double x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("log10p1", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_log10p1() {
        throw new AssertionError("instantiation is not allowed");
    }
}
