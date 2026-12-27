package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_fmaf {

    /**
     * {@code float fmaf(float x, float y, float z);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fmaf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_fmaf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
