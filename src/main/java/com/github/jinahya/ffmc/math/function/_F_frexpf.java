package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_frexpf {

    /**
     * {@code float frexpf(float value, int *p);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("frexpf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, ADDRESS));
    }

    private _F_frexpf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
