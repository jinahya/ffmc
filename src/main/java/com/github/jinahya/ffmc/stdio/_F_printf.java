package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_printf {

    /**
     * {@code int printf(const char * restrict format, ...);}
     */
    static final _Variadic FUNCTION = new _Variadic("printf", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_printf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
