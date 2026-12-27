package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_canonicalizef {

    /**
     * {@code int canonicalizef(float *cx, const float *x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("canonicalizef", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_canonicalizef() {
        throw new AssertionError("instantiation is not allowed");
    }
}
