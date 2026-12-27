package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code FILENAME_MAX}, from {@code <stdio.h>}; the size of a {@code char} array large enough to hold the longest file name the implementation
 * guarantees can be opened.
 */
public final class _M_FILENAME_MAX {

    /**
     * Returns the value of {@code FILENAME_MAX}; the size of a {@code char} array large enough to hold the longest
     * file name the implementation guarantees can be opened.
     *
     * @return the value of {@code FILENAME_MAX}; {@code 4096} on glibc and musl, {@code 1024} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FILENAME_MAX").filenameMax;
    }

    private _M_FILENAME_MAX() {
        throw new AssertionError("instantiation is not allowed");
    }
}
