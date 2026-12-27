package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_fmaximum_num {

    /**
     * {@code double fmaximum_num(double x, double y);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fmaximum_num", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_fmaximum_num() {
        throw new AssertionError("instantiation is not allowed");
    }
}
