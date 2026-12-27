package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code FOPEN_MAX}, from {@code <stdio.h>}; the minimum number of files the implementation guarantees can be open simultaneously.
 */
public final class _M_FOPEN_MAX {

    /**
     * Returns the value of {@code FOPEN_MAX}; the minimum number of files the implementation guarantees can be open
     * simultaneously.
     *
     * @return the value of {@code FOPEN_MAX}; {@code 16} on glibc, {@code 1000} on musl, {@code 20} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FOPEN_MAX").fopenMax;
    }

    private _M_FOPEN_MAX() {
        throw new AssertionError("instantiation is not allowed");
    }
}
