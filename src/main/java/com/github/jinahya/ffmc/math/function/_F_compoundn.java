package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_compoundn {

    /**
     * {@code double compoundn(double x, long long int n);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("compoundn", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, Handles.C_LONG_LONG));
    }

    private _F_compoundn() {
        throw new AssertionError("instantiation is not allowed");
    }
}
