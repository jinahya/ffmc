package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_mtx_destroy {

    /**
     * {@code void mtx_destroy(mtx_t *mtx);}, of type {@code (MemorySegment)void}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("mtx_destroy", FunctionDescriptor.ofVoid(ADDRESS));

    private _F_mtx_destroy() {
        throw new AssertionError("instantiation is not allowed");
    }
}
