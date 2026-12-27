package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fputs {

    /**
     * {@code int fputs(const char * restrict s, FILE * restrict stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fputs", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_fputs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
