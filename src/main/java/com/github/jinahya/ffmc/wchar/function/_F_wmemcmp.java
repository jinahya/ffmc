package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_wmemcmp {

    /**
     * {@code int wmemcmp(const wchar_t *s1, const wchar_t *s2, size_t n);}
     * <p>
     * Of type {@code (MemorySegment,MemorySegment,long)int} regardless of the size of {@code size_t}. With a 4-byte
     * {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers must check the
     * argument first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, _T_size_t.LAYOUT);
        HANDLE = Handles.longParameters(Handles.downcall("wmemcmp", descriptor), 2);
    }

    private _F_wmemcmp() {
        throw new AssertionError("instantiation is not allowed");
    }
}
