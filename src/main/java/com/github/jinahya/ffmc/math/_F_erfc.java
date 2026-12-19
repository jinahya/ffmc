package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_erfc {

    /**
     * {@code double erfc(double x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("erfc", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE));
    }

    private _F_erfc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
