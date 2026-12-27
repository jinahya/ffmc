package com.github.jinahya.ffmc.threads.macro;

import com.github.jinahya.ffmc.Threads;

import java.lang.foreign.MemorySegment;

/**
 * {@code mtx_plain}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_mtx_plain {

    /**
     * Returns the value of {@code mtx_plain}, which is passed to {@link Threads#mtx_init(MemorySegment, int)
     * mtx_init} to create a mutex that does not support timeout.
     *
     * @return the value of {@code mtx_plain}; {@code 0} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("mtx_plain").mtxPlain;
    }

    private _M_mtx_plain() {
        throw new AssertionError("instantiation is not allowed");
    }
}
