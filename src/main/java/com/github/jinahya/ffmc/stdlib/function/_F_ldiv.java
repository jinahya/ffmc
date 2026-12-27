package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stdlib.type._T_ldiv_t;

public final class _F_ldiv {

    /**
     * {@code ldiv_t ldiv(long int numer, long int denom);}, of type {@code (SegmentAllocator,long,long)MemorySegment}
     * regardless of the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, each {@code long} argument is narrowed to its low 32 bits; callers must check them
     * first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("ldiv", FunctionDescriptor.of(_T_ldiv_t.LAYOUT, Handles.C_LONG, Handles.C_LONG)),
            1, 2
    );

    private _F_ldiv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
