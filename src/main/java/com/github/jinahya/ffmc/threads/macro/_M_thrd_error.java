package com.github.jinahya.ffmc.threads.macro;



/**
 * {@code thrd_error}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_thrd_error {

    /**
     * Returns the value of {@code thrd_error}, which is returned by a function to indicate that the requested
     * operation failed.
     *
     * @return the value of {@code thrd_error}; {@code 2} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("thrd_error").thrdError;
    }

    private _M_thrd_error() {
        throw new AssertionError("instantiation is not allowed");
    }
}
