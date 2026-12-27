package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_setvbuf {

    /**
     * {@code int setvbuf(FILE * restrict stream, char * restrict buf, int mode, size_t size);}, of type
     * {@code (MemorySegment,MemorySegment,int,long)int} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code size} is narrowed to its low 32 bits; callers
     * must check the arguments first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("setvbuf", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, _T_size_t.LAYOUT)),
            3
    );

    private _F_setvbuf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
