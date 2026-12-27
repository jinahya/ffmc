package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wmemchr {

    /**
     * {@code wchar_t *wmemchr(const wchar_t *s, wchar_t c, size_t n);} (the external declaration of a generic function
     * of C23)
     * <p>
     * Of type {@code (MemorySegment,int,long)MemorySegment} regardless of the size of {@code size_t}. With a 4-byte
     * {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers must check the
     * argument first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(ADDRESS, ADDRESS, Handles.WCHAR_T, _T_size_t.LAYOUT);
        HANDLE = Handles.longParameters(Handles.downcall("wmemchr", descriptor), 2);
    }

    private _F_wmemchr() {
        throw new AssertionError("instantiation is not allowed");
    }
}
