package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_thrd_create {

    /**
     * {@code int thrd_create(thrd_t *thr, thrd_start_t func, void *arg);}, of type
     * {@code (MemorySegment,MemorySegment,MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "thrd_create", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS));

    private _F_thrd_create() {
        throw new AssertionError("instantiation is not allowed");
    }
}
