package com.github.jinahya.ffmc.stdio;

import com.github.jinahya.ffmc.internal.Variadic;
import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_snprintf {

    /**
     * {@code int snprintf(char * restrict s, size_t n, const char * restrict format, ...);}
     */
    static final Variadic FUNCTION =
            new Variadic("snprintf", FunctionDescriptor.of(JAVA_INT, ADDRESS, Stddef.size_t(), ADDRESS));

    private _F_snprintf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
