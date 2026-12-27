package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Variadic;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_wprintf {

    /**
     * {@code int wprintf(const wchar_t * restrict format, ...);}
     */
    public static final Variadic FUNCTION = new Variadic("wprintf", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_wprintf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
