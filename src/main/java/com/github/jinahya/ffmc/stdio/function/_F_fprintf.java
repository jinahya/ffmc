package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Variadic;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fprintf {

    /**
     * {@code int fprintf(FILE * restrict stream, const char * restrict format, ...);}
     */
    public static final Variadic FUNCTION = new Variadic("fprintf", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    private _F_fprintf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
