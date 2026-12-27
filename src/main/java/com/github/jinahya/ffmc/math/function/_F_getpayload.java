package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_getpayload {

    /**
     * {@code double getpayload(const double *x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("getpayload", FunctionDescriptor.of(JAVA_DOUBLE, ADDRESS));
    }

    private _F_getpayload() {
        throw new AssertionError("instantiation is not allowed");
    }
}
