package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stdlib.type._T_lldiv_t;

public final class _F_lldiv {

    /**
     * {@code lldiv_t lldiv(long long int numer, long long int denom);}, of type
     * {@code (SegmentAllocator,long,long)MemorySegment}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "lldiv", FunctionDescriptor.of(_T_lldiv_t.LAYOUT, Handles.C_LONG_LONG, Handles.C_LONG_LONG));

    private _F_lldiv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
