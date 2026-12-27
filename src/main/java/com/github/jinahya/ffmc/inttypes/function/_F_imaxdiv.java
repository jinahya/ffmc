package com.github.jinahya.ffmc.inttypes.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.inttypes.Inttypes;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_LONG;

public final class _F_imaxdiv {

    /**
     * The layout of {@code imaxdiv_t}; {@code quot}, then {@code rem}, both {@code intmax_t}, on glibc, musl, and
     * macOS; see {@link Inttypes#imaxdiv_t()}.
     */
    public static final StructLayout LAYOUT = MemoryLayout.structLayout(JAVA_LONG.withName("quot"),
                                                                 JAVA_LONG.withName("rem"));

    /**
     * {@code imaxdiv_t imaxdiv(intmax_t numer, intmax_t denom);}, of type
     * {@code (SegmentAllocator,long,long)MemorySegment}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "imaxdiv", FunctionDescriptor.of(LAYOUT, JAVA_LONG, JAVA_LONG));

    private _F_imaxdiv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
