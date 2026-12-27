package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Variadic;

import java.lang.foreign.FunctionDescriptor;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_swprintf {

    /**
     * {@code int swprintf(wchar_t * restrict s, size_t n, const wchar_t * restrict format, ...);}
     */
    public static final Variadic FUNCTION =
            new Variadic("swprintf", FunctionDescriptor.of(JAVA_INT, ADDRESS, _T_size_t.LAYOUT, ADDRESS));

    private _F_swprintf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
