package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_strxfrm {

    /**
     * {@code size_t strxfrm(char * restrict s1, const char * restrict s2, size_t n);}, of type
     * {@code (MemorySegment,MemorySegment,long)long} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits, and the
     * result is zero-extended; callers must check the argument first.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.longParameters(
                    Handles.downcall(
                            "strxfrm",
                            FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, ADDRESS, _T_size_t.LAYOUT)
                    ),
                    2
            )
    );

    private _F_strxfrm() {
        throw new AssertionError("instantiation is not allowed");
    }
}
