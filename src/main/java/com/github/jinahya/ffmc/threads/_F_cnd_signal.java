package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_cnd_signal {

    /**
     * {@code int cnd_signal(cnd_t *cond);}, of type {@code (MemorySegment)int}.
     */
    static final MethodHandle HANDLE = Handles.downcall("cnd_signal", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_cnd_signal() {
        throw new AssertionError("instantiation is not allowed");
    }
}
