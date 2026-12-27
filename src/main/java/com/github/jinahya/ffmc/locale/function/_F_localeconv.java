package com.github.jinahya.ffmc.locale.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.locale.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_localeconv {

    /**
     * {@code struct lconv *localeconv(void);}, whose result is sized to the layout of {@code struct lconv} of the C
     * library of the current platform (see {@link _Values#lconv}); zero-length on an unknown C library, whose callers
     * must reject it first.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "localeconv",
            FunctionDescriptor.of(_Values.current().map(v -> ADDRESS.withTargetLayout(v.lconv)).orElse(ADDRESS)));

    private _F_localeconv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
