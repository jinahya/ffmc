package com.github.jinahya.ffmc.stdio.type;

import com.github.jinahya.ffmc.stdio.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.MemorySegment;
import com.github.jinahya.ffmc.Stdio;

/**
 * {@code fpos_t}, from {@code <stdio.h>}.
 */
public final class _T_fpos_t {

    /**
     * Returns the layout of {@code fpos_t}; the type of a file position for {@code fgetpos} and {@code fsetpos}.
     * <p>
     * {@code fpos_t} is opaque; allocate one with this layout, e.g. {@code arena.allocate(_T_fpos_t.layout())}, and pass it
     * to {@link Stdio#fgetpos(MemorySegment, MemorySegment) fgetpos}.
     *
     * @return the layout of {@code fpos_t}; {@code 16} bytes on glibc and musl, {@code 8} on macOS; aligned to
     *         {@code 8} bytes.
     * @throws UnsupportedOperationException if the size is not known for the current platform.
     */
    public static MemoryLayout layout() {
        return MemoryLayout.sequenceLayout(_Values.require("fpos_t").fposT, ValueLayout.JAVA_BYTE)
                .withByteAlignment(Long.BYTES)
                .withName("fpos_t");
    }

    private _T_fpos_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
