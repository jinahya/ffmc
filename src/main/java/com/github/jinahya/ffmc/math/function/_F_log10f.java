package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_log10f {

    /**
     * {@code float log10f(float x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("log10f", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_log10f() {
        throw new AssertionError("instantiation is not allowed");
    }
}
