package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_strftime {

    /**
     * {@code size_t strftime(char * restrict s, size_t maxsize, const char * restrict format,
     * const struct tm * restrict timeptr);}, of type {@code (MemorySegment,long,MemorySegment,MemorySegment)long}
     * regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument for {@code maxsize} is narrowed to its low 32 bits, and
     * the result is zero-extended; callers must check the argument first.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.longParameters(
                    Handles.downcall(
                            "strftime",
                            FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, _T_size_t.LAYOUT, ADDRESS, ADDRESS)
                    ),
                    1
            )
    );

    private _F_strftime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
