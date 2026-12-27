package com.github.jinahya.ffmc.time.type;

import com.github.jinahya.ffmc.time.macro._Values;

import java.lang.foreign.ValueLayout;

/**
 * {@code time_t}; a real type capable of representing calendar times.
 * <p>
 * A signed 8-byte integer on 64-bit glibc, musl, and macOS, as measured with {@code sizeof} and
 * {@code (time_t)-1 < 0}; see {@link _Values}.
 */
public final class _T_time_t {

    /**
     * The layout of {@code time_t}.
     */
    public static final ValueLayout.OfLong LAYOUT = ValueLayout.JAVA_LONG.withName("time_t");

    private _T_time_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
