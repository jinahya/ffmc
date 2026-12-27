package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_expm1f {

    /**
     * {@code float expm1f(float x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("expm1f", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_expm1f() {
        throw new AssertionError("instantiation is not allowed");
    }
}
