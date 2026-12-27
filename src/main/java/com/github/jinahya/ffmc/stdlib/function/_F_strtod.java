package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_strtod {

    /**
     * {@code double strtod(const char * restrict nptr, char ** restrict endptr);}
     */
    public static final MethodHandle HANDLE;

    /**
     * The same as {@link #HANDLE}, capturing {@code errno}; whose first parameter is a segment of
     * {@link Linker.Option#captureStateLayout()}.
     */
    public static final MethodHandle HANDLE_CAPTURING_ERRNO;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_DOUBLE, ADDRESS, ADDRESS);
        HANDLE = Handles.downcall("strtod", descriptor);
        HANDLE_CAPTURING_ERRNO = Handles.downcall("strtod", descriptor, Linker.Option.captureCallState("errno"));
    }

    private _F_strtod() {
        throw new AssertionError("instantiation is not allowed");
    }
}
