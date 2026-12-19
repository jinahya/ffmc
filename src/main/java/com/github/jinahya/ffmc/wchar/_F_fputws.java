package com.github.jinahya.ffmc.wchar;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fputws {

    /**
     * {@code int fputws(const wchar_t * restrict s, FILE * restrict stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS);
        HANDLE = Handles.downcall("fputws", descriptor);
    }

    private _F_fputws() {
        throw new AssertionError("instantiation is not allowed");
    }
}
