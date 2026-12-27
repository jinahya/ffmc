package com.github.jinahya.ffmc.inttypes.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

public final class _F_wcstoumax {

    /**
     * {@code uintmax_t wcstoumax(const wchar_t *restrict nptr, wchar_t **restrict endptr, int base);}
     */
    public static final MethodHandle HANDLE;

    /**
     * The same as {@link #HANDLE}, capturing {@code errno}; of type
     * {@code (MemorySegment,MemorySegment,MemorySegment,int)long}, whose first parameter is a segment of
     * {@link Linker.Option#captureStateLayout()}.
     */
    public static final MethodHandle HANDLE_CAPTURING_ERRNO;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_LONG, ADDRESS, ADDRESS, JAVA_INT);
        HANDLE = Handles.downcall("wcstoumax", descriptor);
        HANDLE_CAPTURING_ERRNO = Handles.downcall("wcstoumax", descriptor, Linker.Option.captureCallState("errno"));
    }

    private _F_wcstoumax() {
        throw new AssertionError("instantiation is not allowed");
    }
}
