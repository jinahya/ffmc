package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_rint {

    /**
     * {@code double rint(double x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("rint", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_rint() {
        throw new AssertionError("instantiation is not allowed");
    }
}
