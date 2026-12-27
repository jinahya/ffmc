package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_ilogbf {

    /**
     * {@code int ilogbf(float x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ilogbf", FunctionDescriptor.of(JAVA_INT, JAVA_FLOAT));
    }

    private _F_ilogbf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
