package com.github.jinahya.ffmc.locale.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_setlocale {

    /**
     * {@code char *setlocale(int category, const char *locale);}, whose result is readable as a string; see
     * {@link Segments#C_STRING}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "setlocale", FunctionDescriptor.of(Segments.C_STRING, JAVA_INT, ADDRESS));

    private _F_setlocale() {
        throw new AssertionError("instantiation is not allowed");
    }
}
