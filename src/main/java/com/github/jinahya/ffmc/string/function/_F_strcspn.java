package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_strcspn {

    /**
     * {@code size_t strcspn(const char *s1, const char *s2);}, of type
     * {@code (MemorySegment,MemorySegment)long} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the result is zero-extended.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.downcall(
                    "strcspn",
                    FunctionDescriptor.of(_T_size_t.LAYOUT, ADDRESS, ADDRESS)
            )
    );

    private _F_strcspn() {
        throw new AssertionError("instantiation is not allowed");
    }
}
