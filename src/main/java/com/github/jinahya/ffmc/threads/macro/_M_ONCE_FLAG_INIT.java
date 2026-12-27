package com.github.jinahya.ffmc.threads.macro;

import com.github.jinahya.ffmc.Threads;

import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import com.github.jinahya.ffmc.threads.type._T_once_flag;

/**
 * {@code ONCE_FLAG_INIT}, from {@code <threads.h>}; the initializer of a {@code once_flag}, for {@code call_once}.
 */
public final class _M_ONCE_FLAG_INIT {

    /**
     * Returns the value of {@code ONCE_FLAG_INIT}, as the bytes of a {@link _T_once_flag#layout() once_flag} initialized
     * with it; for {@link Threads#call_once(MemorySegment, MemorySegment) call_once}, e.g.
     * {@code flag.copyFrom(_M_ONCE_FLAG_INIT.value())}. See also
     * {@link _T_once_flag#allocate(SegmentAllocator)}.
     *
     * @return a new read-only heap segment of {@link _T_once_flag#layout() once_flag}{@code ().byteSize()} bytes; all
     *         {@code 0} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static MemorySegment value() {
        return MemorySegment.ofArray(new byte[Math.toIntExact(_Values.require("ONCE_FLAG_INIT").onceFlag)])
                .asReadOnly();
    }

    private _M_ONCE_FLAG_INIT() {
        throw new AssertionError("instantiation is not allowed");
    }
}
