package com.github.jinahya.ffmc.inttypes.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

public final class _F_strtoimax {

    /**
     * {@code intmax_t strtoimax(const char * restrict nptr, char ** restrict endptr, int base);}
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
        HANDLE = Handles.downcall("strtoimax", descriptor);
        HANDLE_CAPTURING_ERRNO = Handles.downcall("strtoimax", descriptor, Linker.Option.captureCallState("errno"));
    }

    private _F_strtoimax() {
        throw new AssertionError("instantiation is not allowed");
    }
}
