package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wmemcpy {

    /**
     * {@code wchar_t *wmemcpy(wchar_t * restrict s1, const wchar_t * restrict s2, size_t n);}
     * <p>
     * Of type {@code (MemorySegment,MemorySegment,long)MemorySegment} regardless of the size of {@code size_t}. With a
     * 4-byte {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers must check
     * the argument first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, _T_size_t.LAYOUT);
        HANDLE = Handles.longParameters(Handles.downcall("wmemcpy", descriptor), 2);
    }

    private _F_wmemcpy() {
        throw new AssertionError("instantiation is not allowed");
    }
}
