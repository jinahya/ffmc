package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_strfromd {

    /**
     * {@code int strfromd(char * restrict s, size_t n, const char * restrict format, double fp);}, of type
     * {@code (MemorySegment,long,MemorySegment,double)int} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers
     * must check it first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall(
                    "strfromd",
                    FunctionDescriptor.of(JAVA_INT, ADDRESS, _T_size_t.LAYOUT, ADDRESS, JAVA_DOUBLE)
            ),
            1
    );

    private _F_strfromd() {
        throw new AssertionError("instantiation is not allowed");
    }
}
