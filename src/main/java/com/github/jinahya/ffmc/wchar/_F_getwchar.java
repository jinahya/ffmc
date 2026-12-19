package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

final class _F_getwchar {

    /**
     * {@code wint_t getwchar(void);}
     */
    static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT);
        HANDLE = Handles.downcall("getwchar", descriptor);
    }

    private _F_getwchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
