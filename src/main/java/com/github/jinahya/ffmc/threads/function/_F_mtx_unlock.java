package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_mtx_unlock {

    /**
     * {@code int mtx_unlock(mtx_t *mtx);}, of type {@code (MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("mtx_unlock", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_mtx_unlock() {
        throw new AssertionError("instantiation is not allowed");
    }
}
