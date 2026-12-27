package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_pownf {

    /**
     * {@code float pownf(float x, long long int n);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("pownf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, Handles.C_LONG_LONG));
    }

    private _F_pownf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
