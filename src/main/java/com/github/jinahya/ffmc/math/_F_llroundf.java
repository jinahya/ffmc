package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_llroundf {

    /**
     * {@code long long int llroundf(float x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("llroundf", FunctionDescriptor.of(Handles.C_LONG_LONG, JAVA_FLOAT));
    }

    private _F_llroundf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
