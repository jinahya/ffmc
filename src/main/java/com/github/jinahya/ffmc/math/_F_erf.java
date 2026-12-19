package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_erf {

    /**
     * {@code double erf(double x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("erf", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_erf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
