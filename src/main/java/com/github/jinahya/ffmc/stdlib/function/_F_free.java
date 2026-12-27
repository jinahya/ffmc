package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_free {

    /**
     * {@code void free(void *ptr);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("free", FunctionDescriptor.ofVoid(ADDRESS));
    }

    private _F_free() {
        throw new AssertionError("instantiation is not allowed");
    }
}
