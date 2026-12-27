package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_ferror {

    /**
     * {@code int ferror(FILE *stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("ferror", FunctionDescriptor.of(JAVA_INT, ADDRESS));
    }

    private _F_ferror() {
        throw new AssertionError("instantiation is not allowed");
    }
}
