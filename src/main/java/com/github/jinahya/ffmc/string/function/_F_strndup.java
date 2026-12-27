package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_strndup {

    /**
     * {@code char *strndup(const char *s, size_t n);}, of type
     * {@code (MemorySegment,long)MemorySegment} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers
     * must check the argument first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall(
                    "strndup",
                    FunctionDescriptor.of(ADDRESS, ADDRESS, _T_size_t.LAYOUT)
            ),
            1
    );

    private _F_strndup() {
        throw new AssertionError("instantiation is not allowed");
    }
}
