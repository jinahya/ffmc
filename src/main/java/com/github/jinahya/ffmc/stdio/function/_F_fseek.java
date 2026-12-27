package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fseek {

    /**
     * {@code int fseek(FILE *stream, long int offset, int whence);}, of type {@code (MemorySegment,long,int)int}
     * regardless of the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, the {@code long} argument for {@code offset} is narrowed to its low 32 bits; callers
     * must check the arguments first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("fseek", FunctionDescriptor.of(JAVA_INT, ADDRESS, Handles.C_LONG, JAVA_INT)),
            1
    );

    private _F_fseek() {
        throw new AssertionError("instantiation is not allowed");
    }
}
