package com.github.jinahya.ffmc.threads.macro;



/**
 * {@code thrd_success}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_thrd_success {

    /**
     * Returns the value of {@code thrd_success}, which is returned by a function to indicate that the requested
     * operation succeeded.
     *
     * @return the value of {@code thrd_success}; {@code 0} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("thrd_success").thrdSuccess;
    }

    private _M_thrd_success() {
        throw new AssertionError("instantiation is not allowed");
    }
}
