package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_llround {

    /**
     * {@code long long int llround(double x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("llround", FunctionDescriptor.of(Handles.C_LONG_LONG, JAVA_DOUBLE));
    }

    private _F_llround() {
        throw new AssertionError("instantiation is not allowed");
    }
}
