package com.github.jinahya.ffmc.threads.macro;



/**
 * {@code thrd_busy}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_thrd_busy {

    /**
     * Returns the value of {@code thrd_busy}, which is returned by a function to indicate that the requested
     * operation failed because a resource requested by a test and return function is already in use.
     *
     * @return the value of {@code thrd_busy}; {@code 1} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("thrd_busy").thrdBusy;
    }

    private _M_thrd_busy() {
        throw new AssertionError("instantiation is not allowed");
    }
}
