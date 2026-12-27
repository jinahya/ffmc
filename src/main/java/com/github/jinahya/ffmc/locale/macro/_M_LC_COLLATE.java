package com.github.jinahya.ffmc.locale.macro;

/**
 * {@code LC_COLLATE}, from {@code <locale.h>}; the category affecting {@code strcoll} and {@code strxfrm}.
 */
public final class _M_LC_COLLATE {

    /**
     * Returns the value of {@code LC_COLLATE}; the category affecting {@code strcoll} and {@code strxfrm}.
     *
     * @return the value of {@code LC_COLLATE}; {@code 3} on glibc and musl, {@code 1} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("LC_COLLATE").lcCollate;
    }

    private _M_LC_COLLATE() {
        throw new AssertionError("instantiation is not allowed");
    }
}
