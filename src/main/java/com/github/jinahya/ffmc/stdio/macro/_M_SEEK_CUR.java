package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code SEEK_CUR}, from {@code <stdio.h>}; an argument for {@code fseek} to seek relative to the current position.
 */
public final class _M_SEEK_CUR {

    /**
     * The value of {@code SEEK_CUR}; an argument for {@code fseek} to seek relative to the current
     * position.
     * <p>
     * {@code 1} on glibc, musl, and macOS.
     */
    public static final int VALUE = 1;

    private _M_SEEK_CUR() {
        throw new AssertionError("instantiation is not allowed");
    }
}
