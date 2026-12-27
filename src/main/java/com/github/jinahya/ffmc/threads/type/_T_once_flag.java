package com.github.jinahya.ffmc.threads.type;

import com.github.jinahya.ffmc.threads.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import com.github.jinahya.ffmc.threads.macro._M_ONCE_FLAG_INIT;
import java.util.Objects;
import java.lang.foreign.Arena;
import com.github.jinahya.ffmc.Threads;

/**
 * {@code once_flag}, from {@code <threads.h>}.
 */
public final class _T_once_flag {

    /**
     * Returns the layout of {@code once_flag}; an opaque object that holds a flag for use by
     * {@link Threads#call_once(MemorySegment, MemorySegment) call_once}, which must be initialized with
     * {@code ONCE_FLAG_INIT}; see {@link #allocate(SegmentAllocator)}.
     *
     * @return the layout of {@code once_flag}; {@code 4} bytes on glibc and musl, aligned to {@code 4}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout layout() {
        final long size = _Values.require("once_flag").onceFlag;
        return opaque(size, size, "once_flag");
    }

    private static MemoryLayout opaque(final long size, final long alignment, final String name) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    /**
     * Allocates a {@link _T_once_flag#layout() once_flag} initialized with {@code ONCE_FLAG_INIT}, as
     * {@code once_flag flag = ONCE_FLAG_INIT;} does in C.
     *
     * @param allocator the allocator; e.g. an {@link Arena}.
     * @return a new {@code once_flag}, initialized.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemorySegment allocate(final SegmentAllocator allocator) {
        Objects.requireNonNull(allocator, "allocator is null");
        return allocator.allocate(layout()).copyFrom(_M_ONCE_FLAG_INIT.value());
    }

    private _T_once_flag() {
        throw new AssertionError("instantiation is not allowed");
    }
}
