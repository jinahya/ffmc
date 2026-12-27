package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_llrintf {

    /**
     * {@code long long int llrintf(float x);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("llrintf", FunctionDescriptor.of(Handles.C_LONG_LONG, JAVA_FLOAT));
    }

    private _F_llrintf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
