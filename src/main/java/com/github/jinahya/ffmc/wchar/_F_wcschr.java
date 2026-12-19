package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_wcschr {

    /**
     * {@code wchar_t *wcschr(const wchar_t *s, wchar_t c);} (the external declaration of a generic function of C23)
     */
    static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(ADDRESS, ADDRESS, Handles.WCHAR_T);
        HANDLE = Handles.downcall("wcschr", descriptor);
    }

    private _F_wcschr() {
        throw new AssertionError("instantiation is not allowed");
    }
}
