package com.github.jinahya.ffmc.threads.macro;

import com.github.jinahya.ffmc.Threads;

import java.lang.foreign.MemorySegment;

/**
 * {@code mtx_recursive}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_mtx_recursive {

    /**
     * Returns the value of {@code mtx_recursive}, which is passed, or'ed with {@link _M_mtx_plain#value() mtx_plain} or
     * {@link _M_mtx_timed#value() mtx_timed}, to {@link Threads#mtx_init(MemorySegment, int) mtx_init} to create a mutex that
     * supports recursive locking.
     *
     * @return the value of {@code mtx_recursive}; {@code 1} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("mtx_recursive").mtxRecursive;
    }

    private _M_mtx_recursive() {
        throw new AssertionError("instantiation is not allowed");
    }
}
