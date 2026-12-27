package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_acospif {

    /**
     * {@code float acospif(float x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("acospif", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_acospif() {
        throw new AssertionError("instantiation is not allowed");
    }
}
