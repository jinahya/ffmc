package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_cnd_destroy {

    /**
     * {@code void cnd_destroy(cnd_t *cond);}, of type {@code (MemorySegment)void}.
     */
    static final MethodHandle HANDLE = Handles.downcall("cnd_destroy", FunctionDescriptor.ofVoid(ADDRESS));

    private _F_cnd_destroy() {
        throw new AssertionError("instantiation is not allowed");
    }
}
