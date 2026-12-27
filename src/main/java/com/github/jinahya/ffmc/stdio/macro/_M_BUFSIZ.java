package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code BUFSIZ}, from {@code <stdio.h>}; the size of the buffer used by {@code setbuf}.
 */
public final class _M_BUFSIZ {

    /**
     * Returns the value of {@code BUFSIZ}; the size of the buffer used by {@code setbuf}.
     *
     * @return the value of {@code BUFSIZ}; {@code 8192} on glibc, {@code 1024} on musl and macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("BUFSIZ").bufsiz;
    }

    private _M_BUFSIZ() {
        throw new AssertionError("instantiation is not allowed");
    }
}
