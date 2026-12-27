package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_nan {

    /**
     * {@code double nan(const char *tagp);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("nan", FunctionDescriptor.of(JAVA_DOUBLE, ADDRESS));
    }

    private _F_nan() {
        throw new AssertionError("instantiation is not allowed");
    }
}
