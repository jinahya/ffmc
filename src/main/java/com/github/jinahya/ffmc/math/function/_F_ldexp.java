package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_ldexp {

    /**
     * {@code double ldexp(double x, int p);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ldexp", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_INT));
    }

    private _F_ldexp() {
        throw new AssertionError("instantiation is not allowed");
    }
}
