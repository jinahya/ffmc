package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_wcstof {

    /**
     * {@code float wcstof(const wchar_t * restrict nptr, wchar_t ** restrict endptr);}
     */
    public static final MethodHandle HANDLE;

    /**
     * The same as {@link #HANDLE}, capturing {@code errno}; whose first parameter is a segment of
     * {@link Linker.Option#captureStateLayout()}.
     */
    public static final MethodHandle HANDLE_CAPTURING_ERRNO;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_FLOAT, ADDRESS, ADDRESS);
        HANDLE = Handles.downcall("wcstof", descriptor);
        HANDLE_CAPTURING_ERRNO = Handles.downcall("wcstof", descriptor, Linker.Option.captureCallState("errno"));
    }

    private _F_wcstof() {
        throw new AssertionError("instantiation is not allowed");
    }
}
