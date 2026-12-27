package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_fwrite {

    /**
     * {@code size_t fwrite(const void * restrict ptr, size_t size, size_t nmemb, FILE * restrict stream);}, of type
     * {@code (MemorySegment,long,long,MemorySegment)long} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} arguments for {@code size} and {@code nmemb} are narrowed to their
     * low 32 bits, and the result is zero-extended; callers must check the arguments first.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.longParameters(
                    Handles.downcall(
                            "fwrite",
                            FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, _T_size_t.LAYOUT, _T_size_t.LAYOUT, ADDRESS)
                    ),
                    1, 2
            )
    );

    private _F_fwrite() {
        throw new AssertionError("instantiation is not allowed");
    }
}
