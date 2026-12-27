package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_strfromf {

    /**
     * {@code int strfromf(char * restrict s, size_t n, const char * restrict format, float fp);}, of type
     * {@code (MemorySegment,long,MemorySegment,float)int} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers
     * must check it first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall(
                    "strfromf",
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, _T_size_t.LAYOUT, ADDRESS, JAVA_FLOAT)
            ),
            1
    );

    private _F_strfromf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
