package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_fputwc {

    /**
     * {@code wint_t fputwc(wchar_t c, FILE *stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT, Handles.WCHAR_T, ADDRESS);
        HANDLE = Handles.downcall("fputwc", descriptor);
    }

    private _F_fputwc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
