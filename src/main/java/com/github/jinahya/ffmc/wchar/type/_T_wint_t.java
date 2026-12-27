package com.github.jinahya.ffmc.wchar.type;

import java.lang.foreign.ValueLayout;

/**
 * {@code wint_t}; an integer type, unchanged by the default argument promotions, which can hold any value of
 * {@code wchar_t} and {@code WEOF}.
 */
public final class _T_wint_t {

    /**
     * The layout of {@code wint_t}; 4 bytes on glibc, musl, and macOS, signed on macOS ({@code int}) and unsigned on
     * glibc and musl ({@code unsigned int}). Either way, Java's {@code int} holds its bits.
     */
    public static final ValueLayout.OfInt LAYOUT = ValueLayout.JAVA_INT;

    private _T_wint_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
