package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_ufromfpx {

    /**
     * {@code double ufromfpx(double x, int rnd, unsigned int width);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ufromfpx", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_INT, JAVA_INT));
    }

    private _F_ufromfpx() {
        throw new AssertionError("instantiation is not allowed");
    }
}
