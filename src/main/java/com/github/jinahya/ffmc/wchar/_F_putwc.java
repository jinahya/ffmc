package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_putwc {

    /**
     * {@code wint_t putwc(wchar_t c, FILE *stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT, Handles.WCHAR_T, ADDRESS);
        HANDLE = Handles.downcall("putwc", descriptor);
    }

    private _F_putwc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
