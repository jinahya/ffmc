package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_canonicalize {

    /**
     * {@code int canonicalize(double *cx, const double *x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("canonicalize", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_canonicalize() {
        throw new AssertionError("instantiation is not allowed");
    }
}
