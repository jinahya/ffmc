package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_fgetwc {

    /**
     * {@code wint_t fgetwc(FILE *stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT, ADDRESS);
        HANDLE = Handles.downcall("fgetwc", descriptor);
    }

    private _F_fgetwc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
