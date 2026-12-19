package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_ufromfpf {

    /**
     * {@code float ufromfpf(float x, int rnd, unsigned int width);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ufromfpf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, JAVA_INT, JAVA_INT));
    }

    private _F_ufromfpf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
