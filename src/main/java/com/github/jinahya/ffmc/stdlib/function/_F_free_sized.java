package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_free_sized {

    /**
     * {@code void free_sized(void *ptr, size_t size);}, of type {@code (MemorySegment,long)void} regardless of the
     * size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument is narrowed to its low 32 bits; callers must check it
     * first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("free_sized", FunctionDescriptor.ofVoid(ADDRESS, Stddef.size_t())),
            1
    );

    private _F_free_sized() {
        throw new AssertionError("instantiation is not allowed");
    }
}
