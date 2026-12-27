package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Variadic;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_printf {

    /**
     * {@code int printf(const char * restrict format, ...);}
     */
    public static final Variadic FUNCTION = new Variadic("printf", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_printf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
