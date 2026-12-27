package com.github.jinahya.ffmc.threads.type;

import java.lang.foreign.ValueLayout;

/**
 * {@code thrd_t}, from {@code <threads.h>}.
 */
public final class _T_thrd_t {

    /**
     * The layout of {@code thrd_t}; an identifier for a thread, which the methods here take and return as a
     * {@code long}.
     */
    public static final ValueLayout.OfLong LAYOUT = ValueLayout.JAVA_LONG.withName("thrd_t");

    private _T_thrd_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
