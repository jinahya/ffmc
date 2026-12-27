package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_cnd_timedwait {

    /**
     * {@code int cnd_timedwait(cnd_t * restrict cond, mtx_t * restrict mtx, const struct timespec * restrict ts);}, of
     * type {@code (MemorySegment,MemorySegment,MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "cnd_timedwait", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS));

    private _F_cnd_timedwait() {
        throw new AssertionError("instantiation is not allowed");
    }
}
