package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_scalbn {

    /**
     * {@code double scalbn(double x, int n);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("scalbn", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_INT));
    }

    private _F_scalbn() {
        throw new AssertionError("instantiation is not allowed");
    }
}
