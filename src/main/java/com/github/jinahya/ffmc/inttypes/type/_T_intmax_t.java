package com.github.jinahya.ffmc.inttypes.type;

import java.lang.foreign.ValueLayout;

/**
 * {@code intmax_t}; the greatest-width signed integer type; also the layout of {@code uintmax_t}.
 */
public final class _T_intmax_t {

    /**
     * The layout of {@code intmax_t}; {@link ValueLayout#JAVA_LONG}, 8 bytes on 64-bit glibc, musl, and macOS.
     */
    public static final ValueLayout.OfLong LAYOUT = ValueLayout.JAVA_LONG;

    private _T_intmax_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
