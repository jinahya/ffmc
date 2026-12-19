package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_ilogb {

    /**
     * {@code int ilogb(double x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ilogb", FunctionDescriptor.of(JAVA_INT, JAVA_DOUBLE));
    }

    private _F_ilogb() {
        throw new AssertionError("instantiation is not allowed");
    }
}
