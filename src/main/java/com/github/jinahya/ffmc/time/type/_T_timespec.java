package com.github.jinahya.ffmc.time.type;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.macro._Values;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;

/**
 * {@code struct timespec}; an interval of seconds and nanoseconds.
 * <p>
 * C requires the members {@code time_t tv_sec} and {@code tv_nsec}, of a signed integer type, in any order; glibc,
 * musl, and macOS place {@code tv_sec} at {@code 0} and {@code long tv_nsec} at {@code 8}; {@code 16} bytes in all,
 * aligned to {@code 8}, as measured with {@code offsetof}, {@code sizeof}, and {@code _Alignof} on 64-bit; see
 * {@link _Values}.
 */
public final class _T_timespec {

    /**
     * The layout of {@code struct timespec} on glibc, musl, and macOS, of 64 bits; callers must reject other platforms
     * first.
     */
    public static final StructLayout LAYOUT = MemoryLayout.structLayout(
            _T_time_t.LAYOUT.withName("tv_sec"),
            Handles.C_LONG.withName("tv_nsec")
    ).withName("timespec");

    private _T_timespec() {
        throw new AssertionError("instantiation is not allowed");
    }
}
