package com.github.jinahya.ffmc.uchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_c32rtomb {

    /**
     * {@code size_t c32rtomb(char * restrict s, char32_t c32, mbstate_t * restrict ps);}, of type
     * {@code (MemorySegment,int,MemorySegment)long} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the result is zero-extended.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.downcall("c32rtomb", FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, JAVA_INT, ADDRESS))
    );

    private _F_c32rtomb() {
        throw new AssertionError("instantiation is not allowed");
    }
}
