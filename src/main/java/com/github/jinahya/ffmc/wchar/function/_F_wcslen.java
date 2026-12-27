package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wcslen {

    /**
     * {@code size_t wcslen(const wchar_t *s);}
     * <p>
     * Of type {@code (MemorySegment)long} regardless of the size of {@code size_t}. With a 4-byte {@code size_t}, the
     * result is zero-extended.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS);
        HANDLE = Handles.unsignedResult(Handles.downcall("wcslen", descriptor));
    }

    private _F_wcslen() {
        throw new AssertionError("instantiation is not allowed");
    }
}
