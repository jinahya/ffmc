package com.github.jinahya.ffmc.threads.macro;



/**
 * {@code thrd_timedout}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_thrd_timedout {

    /**
     * Returns the value of {@code thrd_timedout}, which is returned by a timed wait function to indicate that the
     * time specified in the call was reached without acquiring the requested resource.
     *
     * @return the value of {@code thrd_timedout}; {@code 4} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("thrd_timedout").thrdTimedout;
    }

    private _M_thrd_timedout() {
        throw new AssertionError("instantiation is not allowed");
    }
}
