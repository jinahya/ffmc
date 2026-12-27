package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code EOF}, from {@code <stdio.h>}; a negative integer returned by several functions to indicate end-of-file, or an error.
 */
public final class _M_EOF {

    /**
     * The value of {@code EOF}; a negative integer returned by several functions to indicate end-of-file,
     * or an error.
     * <p>
     * {@code -1} on glibc, musl, and macOS.
     */
    public static final int VALUE = -1;

    private _M_EOF() {
        throw new AssertionError("instantiation is not allowed");
    }
}
