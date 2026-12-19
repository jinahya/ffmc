package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_totalorderf {

    /**
     * {@code int totalorderf(const float *x, const float *y);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("totalorderf", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_totalorderf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
