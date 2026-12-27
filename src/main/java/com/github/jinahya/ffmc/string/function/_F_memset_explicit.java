package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_memset_explicit {

    /**
     * {@code void *memset_explicit(void *s, int c, size_t n);}, of type
     * {@code (MemorySegment,int,long)MemorySegment} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers
     * must check the argument first.
     * <p>
     * A C23 function; missing from many C libraries (e.g. macOS, glibc 2.41, musl), in which case the handle
     * throws an {@link UnsatisfiedLinkError}.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall(
                    "memset_explicit",
                    FunctionDescriptor.of(ADDRESS, ADDRESS, JAVA_INT, _T_size_t.LAYOUT)
            ),
            2
    );

    private _F_memset_explicit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
