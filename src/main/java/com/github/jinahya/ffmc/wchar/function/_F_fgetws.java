package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fgetws {

    /**
     * {@code wchar_t *fgetws(wchar_t * restrict s, int n, FILE * restrict stream);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(ADDRESS, ADDRESS, JAVA_INT, ADDRESS);
        HANDLE = Handles.downcall("fgetws", descriptor);
    }

    private _F_fgetws() {
        throw new AssertionError("instantiation is not allowed");
    }
}
