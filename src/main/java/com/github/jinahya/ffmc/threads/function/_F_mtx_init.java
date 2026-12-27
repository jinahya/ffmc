package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_mtx_init {

    /**
     * {@code int mtx_init(mtx_t *mtx, int type);}, of type {@code (MemorySegment,int)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("mtx_init", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));

    private _F_mtx_init() {
        throw new AssertionError("instantiation is not allowed");
    }
}
