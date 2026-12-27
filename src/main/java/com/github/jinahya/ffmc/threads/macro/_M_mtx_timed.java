package com.github.jinahya.ffmc.threads.macro;

import com.github.jinahya.ffmc.Threads;

import java.lang.foreign.MemorySegment;

/**
 * {@code mtx_timed}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_mtx_timed {

    /**
     * Returns the value of {@code mtx_timed}, which is passed to {@link Threads#mtx_init(MemorySegment, int)
     * mtx_init} to create a mutex that supports timeout.
     *
     * @return the value of {@code mtx_timed}; {@code 2} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("mtx_timed").mtxTimed;
    }

    private _M_mtx_timed() {
        throw new AssertionError("instantiation is not allowed");
    }
}
