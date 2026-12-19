package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_btowc {

    /**
     * {@code wint_t btowc(int c);}
     */
    static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(_T_wint_t.LAYOUT, JAVA_INT);
        HANDLE = Handles.downcall("btowc", descriptor);
    }

    private _F_btowc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
