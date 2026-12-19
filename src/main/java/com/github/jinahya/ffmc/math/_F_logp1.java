package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_logp1 {

    /**
     * {@code double logp1(double x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("logp1", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_logp1() {
        throw new AssertionError("instantiation is not allowed");
    }
}
