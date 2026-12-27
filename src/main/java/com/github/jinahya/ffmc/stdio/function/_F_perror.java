package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_perror {

    /**
     * {@code void perror(const char *s);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("perror", FunctionDescriptor.ofVoid(ADDRESS));
    }

    private _F_perror() {
        throw new AssertionError("instantiation is not allowed");
    }
}
