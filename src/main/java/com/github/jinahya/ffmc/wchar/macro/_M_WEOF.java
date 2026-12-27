package com.github.jinahya.ffmc.wchar.macro;

/**
 * {@code WEOF}, from {@code <wchar.h>}; a {@code wint_t} value that does not correspond to any member of the extended character
 * set, returned by several functions to indicate end-of-file, or an error.
 */
public final class _M_WEOF {

    /**
     * The value of {@code WEOF}, as a Java {@code int}; a {@code wint_t} value that does not correspond to
     * any member of the extended character set, returned by several functions to indicate end-of-file, or an
     * error.
     * <p>
     * {@code -1}, which is the bits of {@code 0xFFFFFFFFu} on glibc and musl,
     * and of {@code -1} on macOS.
     */
    public static final int VALUE = -1;

    private _M_WEOF() {
        throw new AssertionError("instantiation is not allowed");
    }
}
