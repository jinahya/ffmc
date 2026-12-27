package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wcrtomb {

    /**
     * {@code size_t wcrtomb(char * restrict s, wchar_t wc, mbstate_t * restrict ps);}
     * <p>
     * Of type {@code (MemorySegment,int,MemorySegment)long} regardless of the size of {@code size_t}. With a 4-byte
     * {@code size_t}, the result is zero-extended.
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, Handles.WCHAR_T, ADDRESS);
        HANDLE = Handles.unsignedResult(Handles.downcall("wcrtomb", descriptor));
    }

    private _F_wcrtomb() {
        throw new AssertionError("instantiation is not allowed");
    }
}
