package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

public final class _F_getwchar {

    /**
     * {@code wint_t getwchar(void);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT);
        HANDLE = Handles.downcall("getwchar", descriptor);
    }

    private _F_getwchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
