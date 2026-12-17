package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_scanf {

    /**
     * {@code int scanf(const char * restrict format, ...);}
     */
    static final _Variadic FUNCTION = new _Variadic("scanf", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_scanf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
