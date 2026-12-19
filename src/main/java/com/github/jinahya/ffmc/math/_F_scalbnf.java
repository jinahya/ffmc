package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_scalbnf {

    /**
     * {@code float scalbnf(float x, int n);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("scalbnf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, JAVA_INT));
    }

    private _F_scalbnf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
