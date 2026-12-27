package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_getenv {

    /**
     * {@code char *getenv(const char *name);}, whose result is readable as a string; see {@link Segments#C_STRING}.
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("getenv", FunctionDescriptor.of(Segments.C_STRING, ADDRESS));
    }

    private _F_getenv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
