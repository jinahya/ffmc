package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_tss_create {

    /**
     * {@code int tss_create(tss_t *key, tss_dtor_t dtor);}, of type {@code (MemorySegment,MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "tss_create", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    private _F_tss_create() {
        throw new AssertionError("instantiation is not allowed");
    }
}
