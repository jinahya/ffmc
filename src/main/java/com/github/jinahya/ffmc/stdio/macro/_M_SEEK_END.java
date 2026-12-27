package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code SEEK_END}, from {@code <stdio.h>}; an argument for {@code fseek} to seek relative to the end of the file.
 */
public final class _M_SEEK_END {

    /**
     * The value of {@code SEEK_END}; an argument for {@code fseek} to seek relative to the end of the
     * file.
     * <p>
     * {@code 2} on glibc, musl, and macOS.
     */
    public static final int VALUE = 2;

    private _M_SEEK_END() {
        throw new AssertionError("instantiation is not allowed");
    }
}
