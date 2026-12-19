package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_strtoul {

    /**
     * {@code unsigned long int strtoul(const char * restrict nptr, char ** restrict endptr, int base);}
     * <p>
     * Of type {@code (MemorySegment,MemorySegment,int)long} regardless of the size of {@code long}; with a 4-byte
     * {@code long}, the result is zero-extended.
     */
    static final MethodHandle HANDLE;

    /**
     * The same as {@link #HANDLE}, capturing {@code errno}; whose first parameter is a segment of
     * {@link Linker.Option#captureStateLayout()}.
     */
    static final MethodHandle HANDLE_CAPTURING_ERRNO;

    static {
        final var descriptor = FunctionDescriptor.of(Handles.C_LONG, ADDRESS, ADDRESS, JAVA_INT);
        HANDLE = Handles.unsignedResult(Handles.downcall("strtoul", descriptor));
        HANDLE_CAPTURING_ERRNO = Handles.unsignedResult(
                Handles.downcall("strtoul", descriptor, Linker.Option.captureCallState("errno")));
    }

    private _F_strtoul() {
        throw new AssertionError("instantiation is not allowed");
    }
}
