package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code SEEK_SET}, from {@code <stdio.h>}; an argument for {@code fseek} to seek relative to the beginning of the file.
 */
public final class _M_SEEK_SET {

    /**
     * The value of {@code SEEK_SET}; an argument for {@code fseek} to seek relative to the beginning of the
     * file.
     * <p>
     * {@code 0} on glibc, musl, and macOS.
     */
    public static final int VALUE = 0;

    private _M_SEEK_SET() {
        throw new AssertionError("instantiation is not allowed");
    }
}
