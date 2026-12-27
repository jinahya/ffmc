package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_atof {

    /**
     * {@code double atof(const char *nptr);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("atof", FunctionDescriptor.of(JAVA_DOUBLE, ADDRESS));

    private _F_atof() {
        throw new AssertionError("instantiation is not allowed");
    }
}
