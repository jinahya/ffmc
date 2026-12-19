package com.github.jinahya.ffmc.stdio;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fflush {

    /**
     * {@code int fflush(FILE *stream);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fflush", FunctionDescriptor.of(JAVA_INT, ADDRESS));
    }

    private _F_fflush() {
        throw new AssertionError("instantiation is not allowed");
    }
}
