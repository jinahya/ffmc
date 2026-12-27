package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_fopen {

    /**
     * {@code FILE *fopen(const char * restrict filename, const char * restrict mode);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fopen", FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));
    }

    private _F_fopen() {
        throw new AssertionError("instantiation is not allowed");
    }
}
