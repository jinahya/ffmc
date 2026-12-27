package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.StructLayout;
import java.lang.invoke.MethodHandle;

public final class _F_lldiv {

    /**
     * The layout of {@code lldiv_t}; of two {@code long long int} members.
     */
    public static final StructLayout LAYOUT = _F_div.layout(Handles.C_LONG_LONG);

    /**
     * {@code lldiv_t lldiv(long long int numer, long long int denom);}, of type
     * {@code (SegmentAllocator,long,long)MemorySegment}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "lldiv", FunctionDescriptor.of(LAYOUT, Handles.C_LONG_LONG, Handles.C_LONG_LONG));

    private _F_lldiv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
