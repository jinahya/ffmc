package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stdlib.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_div {

    /**
     * Returns the layout of a structure of two members, {@code quot} and {@code rem}, of the specified layout, in the
     * order of the C library of the current platform; {@code quot} first on an unknown C library, whose callers must
     * reject it first.
     *
     * @param member the layout of each member.
     * @return the layout of the structure.
     */
    public static StructLayout layout(final ValueLayout member) {
        final var quot = member.withName("quot");
        final var rem = member.withName("rem");
        return _Values.current().map(v -> v.quotFirst).orElse(true)
               ? MemoryLayout.structLayout(quot, rem)
               : MemoryLayout.structLayout(rem, quot);
    }

    /**
     * The layout of {@code div_t}.
     */
    public static final StructLayout LAYOUT = layout(JAVA_INT);

    /**
     * {@code div_t div(int numer, int denom);}, of type {@code (SegmentAllocator,int,int)MemorySegment}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("div", FunctionDescriptor.of(LAYOUT, JAVA_INT, JAVA_INT));

    private _F_div() {
        throw new AssertionError("instantiation is not allowed");
    }
}
