package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_wctob {

    /**
     * {@code int wctob(wint_t c);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, _T_wint_t.LAYOUT);
        HANDLE = Handles.downcall("wctob", descriptor);
    }

    private _F_wctob() {
        throw new AssertionError("instantiation is not allowed");
    }
}
