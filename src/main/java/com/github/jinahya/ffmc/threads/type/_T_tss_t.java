package com.github.jinahya.ffmc.threads.type;

import java.lang.foreign.ValueLayout;

/**
 * {@code tss_t}, from {@code <threads.h>}.
 */
public final class _T_tss_t {

    /**
     * The layout of {@code tss_t}; an identifier for a thread-specific storage pointer, which the methods here
     * take as an {@code int}.
     */
    public static final ValueLayout.OfInt LAYOUT = ValueLayout.JAVA_INT.withName("tss_t");

    private _T_tss_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
