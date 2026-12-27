package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_ungetwc {

    /**
     * {@code wint_t ungetwc(wint_t c, FILE *stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT, _T_wint_t.LAYOUT, ADDRESS);
        HANDLE = Handles.downcall("ungetwc", descriptor);
    }

    private _F_ungetwc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
