package com.github.jinahya.ffmc.time.macro;

import com.github.jinahya.ffmc.Time;

/**
 * {@code CLOCKS_PER_SEC}, from {@code <time.h>}; the number per second of the value returned by {@code clock}.
 */
public final class _M_CLOCKS_PER_SEC {

    /**
     * Returns the value of {@code CLOCKS_PER_SEC}; the number per second of the value returned by
     * {@link Time#clock() clock}.
     *
     * @return the value of {@code CLOCKS_PER_SEC}; {@code 1000000} on glibc, musl, and macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static long value() {
        return _Values.require("CLOCKS_PER_SEC").clocksPerSec;
    }

    private _M_CLOCKS_PER_SEC() {
        throw new AssertionError("instantiation is not allowed");
    }
}
