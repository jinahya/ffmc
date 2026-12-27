package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_memalignment {

    /**
     * {@code size_t memalignment(const void *p);}, of type {@code (MemorySegment)long} regardless of the size of
     * {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the result is zero-extended.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.downcall("memalignment", FunctionDescriptor.of(Stddef.size_t(), ADDRESS))
    );

    private _F_memalignment() {
        throw new AssertionError("instantiation is not allowed");
    }
}
