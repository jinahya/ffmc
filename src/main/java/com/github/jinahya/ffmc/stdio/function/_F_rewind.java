package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_rewind {

    /**
     * {@code void rewind(FILE *stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("rewind", FunctionDescriptor.ofVoid(ADDRESS));
    }

    private _F_rewind() {
        throw new AssertionError("instantiation is not allowed");
    }
}
