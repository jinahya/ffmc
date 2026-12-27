package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_modff {

    /**
     * {@code float modff(float value, float *iptr);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("modff", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, ADDRESS));
    }

    private _F_modff() {
        throw new AssertionError("instantiation is not allowed");
    }
}
