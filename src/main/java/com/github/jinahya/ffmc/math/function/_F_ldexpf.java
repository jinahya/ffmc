package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_ldexpf {

    /**
     * {@code float ldexpf(float x, int p);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ldexpf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, JAVA_INT));
    }

    private _F_ldexpf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
