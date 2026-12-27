package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fgetpos {

    /**
     * {@code int fgetpos(FILE * restrict stream, fpos_t * restrict pos);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fgetpos", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_fgetpos() {
        throw new AssertionError("instantiation is not allowed");
    }
}
