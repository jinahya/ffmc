package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_llrint {

    /**
     * {@code long long int llrint(double x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("llrint", FunctionDescriptor.of(Handles.C_LONG_LONG, JAVA_DOUBLE));
    }

    private _F_llrint() {
        throw new AssertionError("instantiation is not allowed");
    }
}
