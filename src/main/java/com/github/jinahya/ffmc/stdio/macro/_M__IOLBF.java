package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code _IOLBF}, from {@code <stdio.h>}; an argument for {@code setvbuf} to make a stream line buffered.
 */
public final class _M__IOLBF {

    /**
     * The value of {@code _IOLBF}; an argument for {@code setvbuf} to make a stream line buffered.
     * <p>
     * {@code 1} on glibc, musl, and macOS.
     */
    public static final int VALUE = 1;

    private _M__IOLBF() {
        throw new AssertionError("instantiation is not allowed");
    }
}
