package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_strerror {

    /**
     * {@code char *strerror(int errnum);}, whose result is readable as a string; see {@link Segments#C_STRING}.
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("strerror", FunctionDescriptor.of(Segments.C_STRING, JAVA_INT));
    }

    private _F_strerror() {
        throw new AssertionError("instantiation is not allowed");
    }
}
