package com.github.jinahya.ffmc.stdio;

import com.github.jinahya.ffmc.internal.Variadic;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_sscanf {

    /**
     * {@code int sscanf(const char * restrict s, const char * restrict format, ...);}
     */
    static final Variadic FUNCTION = new Variadic("sscanf", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    private _F_sscanf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
