package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_freopen {

    /**
     * {@code FILE *freopen(const char * restrict filename, const char * restrict mode, FILE * restrict stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("freopen", FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, ADDRESS));
    }

    private _F_freopen() {
        throw new AssertionError("instantiation is not allowed");
    }
}
