package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_nanf {

    /**
     * {@code float nanf(const char *tagp);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("nanf", FunctionDescriptor.of(JAVA_FLOAT, ADDRESS));
    }

    private _F_nanf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
