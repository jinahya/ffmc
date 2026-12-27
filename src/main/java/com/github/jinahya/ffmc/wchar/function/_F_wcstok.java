package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wcstok {

    /**
     * {@code wchar_t *wcstok(wchar_t * restrict s1, const wchar_t * restrict s2, wchar_t ** restrict ptr);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, ADDRESS);
        HANDLE = Handles.downcall("wcstok", descriptor);
    }

    private _F_wcstok() {
        throw new AssertionError("instantiation is not allowed");
    }
}
