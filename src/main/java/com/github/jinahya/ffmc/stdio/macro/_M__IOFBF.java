package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code _IOFBF}, from {@code <stdio.h>}; an argument for {@code setvbuf} to make a stream fully buffered.
 */
public final class _M__IOFBF {

    /**
     * The value of {@code _IOFBF}; an argument for {@code setvbuf} to make a stream fully buffered.
     * <p>
     * {@code 0} on glibc, musl, and macOS.
     */
    public static final int VALUE = 0;

    private _M__IOFBF() {
        throw new AssertionError("instantiation is not allowed");
    }
}
