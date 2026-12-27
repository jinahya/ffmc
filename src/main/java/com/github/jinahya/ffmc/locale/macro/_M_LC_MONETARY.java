package com.github.jinahya.ffmc.locale.macro;

import com.github.jinahya.ffmc.Locale;

/**
 * {@code LC_MONETARY}, from {@code <locale.h>}; the category affecting the monetary formatting information returned by
 * {@code localeconv}.
 */
public final class _M_LC_MONETARY {

    /**
     * Returns the value of {@code LC_MONETARY}; the category affecting the monetary formatting information
     * returned by {@link Locale#localeconv() localeconv}.
     *
     * @return the value of {@code LC_MONETARY}; {@code 4} on glibc and musl, {@code 3} on macOS.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("LC_MONETARY").lcMonetary;
    }

    private _M_LC_MONETARY() {
        throw new AssertionError("instantiation is not allowed");
    }
}
