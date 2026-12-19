package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_tss_get {

    /**
     * {@code void *tss_get(tss_t key);}, of type {@code (int)MemorySegment}.
     * <p>
     * {@code tss_t} is passed as a 4-byte integer: {@code unsigned int} on glibc and musl; see {@link _Values}.
     */
    static final MethodHandle HANDLE = Handles.downcall("tss_get", FunctionDescriptor.of(ADDRESS, JAVA_INT));

    private _F_tss_get() {
        throw new AssertionError("instantiation is not allowed");
    }
}
