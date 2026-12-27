package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code _IONBF}, from {@code <stdio.h>}; an argument for {@code setvbuf} to make a stream unbuffered.
 */
public final class _M__IONBF {

    /**
     * The value of {@code _IONBF}; an argument for {@code setvbuf} to make a stream unbuffered.
     * <p>
     * {@code 2} on glibc, musl, and macOS.
     */
    public static final int VALUE = 2;

    private _M__IONBF() {
        throw new AssertionError("instantiation is not allowed");
    }
}
