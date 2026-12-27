package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fwide {

    /**
     * {@code int fwide(FILE *stream, int mode);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT);
        HANDLE = Handles.downcall("fwide", descriptor);
    }

    private _F_fwide() {
        throw new AssertionError("instantiation is not allowed");
    }
}
