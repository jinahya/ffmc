package com.github.jinahya.ffmc.threads.macro;



/**
 * {@code thrd_nomem}, from {@code <threads.h>}; an enumeration constant.
 */
public final class _M_thrd_nomem {

    /**
     * Returns the value of {@code thrd_nomem}, which is returned by a function to indicate that the requested
     * operation failed because it was unable to allocate memory.
     *
     * @return the value of {@code thrd_nomem}; {@code 3} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("thrd_nomem").thrdNomem;
    }

    private _M_thrd_nomem() {
        throw new AssertionError("instantiation is not allowed");
    }
}
