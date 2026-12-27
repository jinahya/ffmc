package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_setpayloadf {

    /**
     * {@code int setpayloadf(float *res, float pl);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("setpayloadf", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_FLOAT));
    }

    private _F_setpayloadf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
