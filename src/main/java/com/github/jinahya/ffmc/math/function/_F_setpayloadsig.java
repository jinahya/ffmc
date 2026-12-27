package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_setpayloadsig {

    /**
     * {@code int setpayloadsig(double *res, double pl);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("setpayloadsig", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_DOUBLE));
    }

    private _F_setpayloadsig() {
        throw new AssertionError("instantiation is not allowed");
    }
}
