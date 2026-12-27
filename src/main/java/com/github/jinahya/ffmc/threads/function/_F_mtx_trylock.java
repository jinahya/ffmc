package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_mtx_trylock {

    /**
     * {@code int mtx_trylock(mtx_t *mtx);}, of type {@code (MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("mtx_trylock", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_mtx_trylock() {
        throw new AssertionError("instantiation is not allowed");
    }
}
