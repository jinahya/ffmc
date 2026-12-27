package com.github.jinahya.ffmc.stdlib.macro;

/**
 * {@code MB_LEN_MAX}, from {@code <limits.h>}; the maximum number of bytes in a multibyte character, for any
 * supported locale.
 */
public final class _M_MB_LEN_MAX {

    /**
     * Returns the value of {@code MB_LEN_MAX}, of {@code <limits.h>}; the maximum number of bytes in a multibyte
     * character, for any supported locale.
     *
     * @return the value of {@code MB_LEN_MAX}; {@code 16} on glibc, {@code 4} on musl, {@code 6} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("MB_LEN_MAX").mbLenMax;
    }

    private _M_MB_LEN_MAX() {
        throw new AssertionError("instantiation is not allowed");
    }
}
