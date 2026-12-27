package com.github.jinahya.ffmc.inttypes.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.inttypes.type._T_imaxdiv_t;

import static java.lang.foreign.ValueLayout.JAVA_LONG;

public final class _F_imaxdiv {

    /**
     * {@code imaxdiv_t imaxdiv(intmax_t numer, intmax_t denom);}, of type
     * {@code (SegmentAllocator,long,long)MemorySegment}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "imaxdiv", FunctionDescriptor.of(_T_imaxdiv_t.LAYOUT, JAVA_LONG, JAVA_LONG));

    private _F_imaxdiv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
