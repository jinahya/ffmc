package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_remquo {

    /**
     * {@code double remquo(double x, double y, int *quo);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("remquo", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_DOUBLE, ADDRESS));
    }

    private _F_remquo() {
        throw new AssertionError("instantiation is not allowed");
    }
}
