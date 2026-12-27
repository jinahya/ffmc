package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

public final class _F_putwchar {

    /**
     * {@code wint_t putwchar(wchar_t c);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT, Handles.WCHAR_T);
        HANDLE = Handles.downcall("putwchar", descriptor);
    }

    private _F_putwchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
