package com.github.jinahya.ffmc.locale.macro;

/**
 * {@code LC_CTYPE}, from {@code <locale.h>}; the category affecting the character handling functions, and the multibyte and wide
 * character functions.
 */
public final class _M_LC_CTYPE {

    /**
     * Returns the value of {@code LC_CTYPE}; the category affecting the character handling functions, and the
     * multibyte and wide character functions.
     *
     * @return the value of {@code LC_CTYPE}; {@code 0} on glibc and musl, {@code 2} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("LC_CTYPE").lcCtype;
    }

    private _M_LC_CTYPE() {
        throw new AssertionError("instantiation is not allowed");
    }
}
