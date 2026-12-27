package com.github.jinahya.ffmc.wctype.macro;

/**
 * {@code WEOF}, from {@code <wctype.h>}; a value of {@code wint_t} which corresponds to no member of the extended character
 * set, e.g. the end of a file.
 */
public final class _M_WEOF {

    /**
     * The value of {@code WEOF}; a value of {@code wint_t} which corresponds to no member of the extended
     * character set, e.g. the end of a file.
     * <p>
     * {@code WEOF} is {@code (wint_t)-1} on glibc, musl, and macOS; i.e. {@code 0xFFFFFFFF} on glibc and musl,
     * whose {@code wint_t} is unsigned, and {@code -1} on macOS; {@code -1} as a Java {@code int} on each.
     */
    public static final int VALUE = -1;

    private _M_WEOF() {
        throw new AssertionError("instantiation is not allowed");
    }
}
