package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wcspbrk {

    /**
     * {@code wchar_t *wcspbrk(const wchar_t *s1, const wchar_t *s2);} (the external declaration of a generic function
     * of C23)
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS);
        HANDLE = Handles.downcall("wcspbrk", descriptor);
    }

    private _F_wcspbrk() {
        throw new AssertionError("instantiation is not allowed");
    }
}
