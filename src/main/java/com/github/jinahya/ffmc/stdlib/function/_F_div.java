package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stdlib.type._T_div_t;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_div {

    /**
     * {@code div_t div(int numer, int denom);}, of type {@code (SegmentAllocator,int,int)MemorySegment}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("div", FunctionDescriptor.of(_T_div_t.LAYOUT, JAVA_INT, JAVA_INT));

    private _F_div() {
        throw new AssertionError("instantiation is not allowed");
    }
}
