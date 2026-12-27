package com.github.jinahya.ffmc.locale.macro;

/**
 * {@code LC_TIME}, from {@code <locale.h>}; the category affecting {@code strftime} and {@code wcsftime}.
 */
public final class _M_LC_TIME {

    /**
     * Returns the value of {@code LC_TIME}; the category affecting {@code strftime} and {@code wcsftime}.
     *
     * @return the value of {@code LC_TIME}; {@code 2} on glibc and musl, {@code 5} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("LC_TIME").lcTime;
    }

    private _M_LC_TIME() {
        throw new AssertionError("instantiation is not allowed");
    }
}
