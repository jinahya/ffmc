package com.github.jinahya.ffmc.uchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_mbrtoc16 {

    /**
     * {@code size_t mbrtoc16(char16_t * restrict pc16, const char * restrict s, size_t n, mbstate_t * restrict ps);},
     * of type {@code (MemorySegment,MemorySegment,long,MemorySegment)long} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code n} is narrowed to its low 32 bits, and the
     * result is zero-extended; callers must check the argument first.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.longParameters(
                    Handles.downcall(
                            "mbrtoc16",
                            FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, ADDRESS, _T_size_t.LAYOUT, ADDRESS)
                    ),
                    2
            )
    );

    private _F_mbrtoc16() {
        throw new AssertionError("instantiation is not allowed");
    }
}
