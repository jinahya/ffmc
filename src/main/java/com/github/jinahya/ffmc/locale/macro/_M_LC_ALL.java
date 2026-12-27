package com.github.jinahya.ffmc.locale.macro;

/**
 * {@code LC_ALL}, from {@code <locale.h>}; the category of the program's entire locale.
 */
public final class _M_LC_ALL {

    /**
     * Returns the value of {@code LC_ALL}; the category of the program's entire locale.
     *
     * @return the value of {@code LC_ALL}; {@code 6} on glibc and musl, {@code 0} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("LC_ALL").lcAll;
    }

    private _M_LC_ALL() {
        throw new AssertionError("instantiation is not allowed");
    }
}
