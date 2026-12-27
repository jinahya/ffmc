package com.github.jinahya.ffmc.locale.macro;

import com.github.jinahya.ffmc.Locale;

/**
 * {@code LC_NUMERIC}, from {@code <locale.h>}; the category affecting the decimal-point character, and the non-monetary formatting
 * information returned by {@code localeconv}.
 */
public final class _M_LC_NUMERIC {

    /**
     * Returns the value of {@code LC_NUMERIC}; the category affecting the decimal-point character of the
     * formatted input/output and string conversion functions, and the non-monetary formatting information
     * returned by {@link Locale#localeconv() localeconv}.
     *
     * @return the value of {@code LC_NUMERIC}; {@code 1} on glibc and musl, {@code 4} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("LC_NUMERIC").lcNumeric;
    }

    private _M_LC_NUMERIC() {
        throw new AssertionError("instantiation is not allowed");
    }
}
