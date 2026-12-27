package com.github.jinahya.ffmc.time.macro;

import java.lang.foreign.MemorySegment;

import com.github.jinahya.ffmc.Time;

/**
 * {@code TIME_UTC}, from {@code <time.h>}; the time base of the calendar time, for {@code timespec_get} and
 * {@code timespec_getres}.
 */
public final class _M_TIME_UTC {

    /**
     * Returns the value of {@code TIME_UTC}; the time base of the calendar time, for
     * {@link Time#timespec_get(MemorySegment, int) timespec_get} and
     * {@link Time#timespec_getres(MemorySegment, int) timespec_getres}.
     *
     * @return the value of {@code TIME_UTC}; {@code 1} on glibc, musl, and macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("TIME_UTC").timeUtc;
    }

    private _M_TIME_UTC() {
        throw new AssertionError("instantiation is not allowed");
    }
}
