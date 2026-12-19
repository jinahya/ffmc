package com.github.jinahya.ffmc.time;

import java.lang.foreign.ValueLayout;

/**
 * {@code clock_t}; a real type capable of representing processor times.
 * <p>
 * An 8-byte integer on 64-bit glibc, musl, and macOS, as measured with {@code sizeof}: {@code long} on glibc and musl,
 * {@code unsigned long} on macOS; see {@link _Values}.
 */
final class _T_clock_t {

    /**
     * The layout of {@code clock_t}.
     */
    static final ValueLayout.OfLong LAYOUT = ValueLayout.JAVA_LONG.withName("clock_t");

    private _T_clock_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
