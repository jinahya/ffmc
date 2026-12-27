package com.github.jinahya.ffmc.stdio.macro;

/**
 * {@code TMP_MAX}, from {@code <stdio.h>}; the minimum number of unique file names {@code tmpnam} can generate.
 */
public final class _M_TMP_MAX {

    /**
     * Returns the value of {@code TMP_MAX}; the minimum number of unique file names {@code tmpnam} can generate.
     *
     * @return the value of {@code TMP_MAX}; {@code 238328} on glibc, {@code 10000} on musl, {@code 308915776} on
     *         macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("TMP_MAX").tmpMax;
    }

    private _M_TMP_MAX() {
        throw new AssertionError("instantiation is not allowed");
    }
}
