package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wcsftime {

    /**
     * {@code size_t wcsftime(wchar_t * restrict s, size_t maxsize, const wchar_t * restrict format, const struct tm *
     * restrict timeptr);}
     * <p>
     * Of type {@code (MemorySegment,long,MemorySegment,MemorySegment)long} regardless of the size of {@code size_t}.
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code maxsize} is narrowed to its low 32 bits, and
     * the result is zero-extended; callers must check the argument first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, _T_size_t.LAYOUT, ADDRESS, ADDRESS);
        HANDLE = Handles.unsignedResult(Handles.longParameters(Handles.downcall("wcsftime", descriptor), 1));
    }

    private _F_wcsftime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
