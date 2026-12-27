package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_strtoll {

    /**
     * {@code long long int strtoll(const char * restrict nptr, char ** restrict endptr, int base);}
     */
    public static final MethodHandle HANDLE;

    /**
     * The same as {@link #HANDLE}, capturing {@code errno}; of type
     * {@code (MemorySegment,MemorySegment,MemorySegment,int)long}, whose first parameter is a segment of
     * {@link Linker.Option#captureStateLayout()}.
     */
    public static final MethodHandle HANDLE_CAPTURING_ERRNO;

    static {
        final var descriptor = FunctionDescriptor.of(Handles.C_LONG_LONG, ADDRESS, ADDRESS, JAVA_INT);
        HANDLE = Handles.downcall("strtoll", descriptor);
        HANDLE_CAPTURING_ERRNO = Handles.downcall("strtoll", descriptor, Linker.Option.captureCallState("errno"));
    }

    private _F_strtoll() {
        throw new AssertionError("instantiation is not allowed");
    }
}
