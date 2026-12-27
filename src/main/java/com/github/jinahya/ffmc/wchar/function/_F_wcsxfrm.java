package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wcsxfrm {

    /**
     * {@code size_t wcsxfrm(wchar_t * restrict s1, const wchar_t * restrict s2, size_t n);}
     * <p>
     * Of type {@code (MemorySegment,MemorySegment,long)long} regardless of the size of {@code size_t}. With a 4-byte
     * {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits, and the result is
     * zero-extended; callers must check the argument first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(Stddef.size_t(), ADDRESS, ADDRESS, Stddef.size_t());
        HANDLE = Handles.unsignedResult(Handles.longParameters(Handles.downcall("wcsxfrm", descriptor), 2));
    }

    private _F_wcsxfrm() {
        throw new AssertionError("instantiation is not allowed");
    }
}
