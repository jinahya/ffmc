package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_cnd_wait {

    /**
     * {@code int cnd_wait(cnd_t *cond, mtx_t *mtx);}, of type {@code (MemorySegment,MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("cnd_wait", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    private _F_cnd_wait() {
        throw new AssertionError("instantiation is not allowed");
    }
}
