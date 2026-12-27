package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_mtx_timedlock {

    /**
     * {@code int mtx_timedlock(mtx_t * restrict mtx, const struct timespec * restrict ts);}, of type
     * {@code (MemorySegment,MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "mtx_timedlock", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    private _F_mtx_timedlock() {
        throw new AssertionError("instantiation is not allowed");
    }
}
