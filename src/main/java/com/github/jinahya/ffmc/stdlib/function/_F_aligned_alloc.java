package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_aligned_alloc {

    /**
     * {@code void *aligned_alloc(size_t alignment, size_t size);}, of type {@code (long,long)MemorySegment}
     * regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, each {@code long} argument is narrowed to its low 32 bits; callers must check them
     * first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall(
                    "aligned_alloc",
                    // plain ADDRESS, so the result is zero-length
                    FunctionDescriptor.of(ADDRESS, _T_size_t.LAYOUT, _T_size_t.LAYOUT)
            ),
            0, 1
    );

    private _F_aligned_alloc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
