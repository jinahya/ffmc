package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_tss_set {

    /**
     * {@code int tss_set(tss_t key, void *val);}, of type {@code (int,MemorySegment)int}.
     * <p>
     * {@code tss_t} is passed as a 4-byte integer: {@code unsigned int} on glibc and musl; see {@link _Values}.
     */
    static final MethodHandle HANDLE = Handles.downcall("tss_set", FunctionDescriptor.of(JAVA_INT, JAVA_INT, ADDRESS));

    private _F_tss_set() {
        throw new AssertionError("instantiation is not allowed");
    }
}
