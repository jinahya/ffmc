package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_getwc {

    /**
     * {@code wint_t getwc(FILE *stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT, ADDRESS);
        HANDLE = Handles.downcall("getwc", descriptor);
    }

    private _F_getwc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
