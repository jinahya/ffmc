package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_bsearch {

    /**
     * {@code void *bsearch(const void *key, const void *base, size_t nmemb, size_t size,
     * int (*compar)(const void *, const void *));}, the concrete type of the generic function {@code bsearch}; of type
     * {@code (MemorySegment,MemorySegment,long,long,MemorySegment)MemorySegment} regardless of the size of
     * {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, each {@code long} argument is narrowed to its low 32 bits; callers must check them
     * first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall(
                    "bsearch",
                    FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, Stddef.size_t(), Stddef.size_t(), ADDRESS)
            ),
            2, 3
    );

    private _F_bsearch() {
        throw new AssertionError("instantiation is not allowed");
    }
}
