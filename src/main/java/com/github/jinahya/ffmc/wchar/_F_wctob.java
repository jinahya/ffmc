package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_wctob {

    /**
     * {@code int wctob(wint_t c);}
     */
    static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, _T_wint_t.LAYOUT);
        HANDLE = Handles.downcall("wctob", descriptor);
    }

    private _F_wctob() {
        throw new AssertionError("instantiation is not allowed");
    }
}
