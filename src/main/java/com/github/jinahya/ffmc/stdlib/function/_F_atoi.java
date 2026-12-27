package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_atoi {

    /**
     * {@code int atoi(const char *nptr);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("atoi", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_atoi() {
        throw new AssertionError("instantiation is not allowed");
    }
}
