package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_mbsrtowcs {

    /**
     * {@code size_t mbsrtowcs(wchar_t * restrict dst, const char ** restrict src, size_t len, mbstate_t * restrict
     * ps);}
     * <p>
     * Of type {@code (MemorySegment,MemorySegment,long,MemorySegment)long} regardless of the size of {@code size_t}.
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code len} is narrowed to its low 32 bits, and the
     * result is zero-extended; callers must check the argument first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, ADDRESS, _T_size_t.LAYOUT, ADDRESS);
        HANDLE = Handles.unsignedResult(Handles.longParameters(Handles.downcall("mbsrtowcs", descriptor), 2));
    }

    private _F_mbsrtowcs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
