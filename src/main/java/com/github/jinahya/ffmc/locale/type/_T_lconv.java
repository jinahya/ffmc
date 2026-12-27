package com.github.jinahya.ffmc.locale.type;

import com.github.jinahya.ffmc.locale.macro._Values;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.StructLayout;
import com.github.jinahya.ffmc.Locale;

/**
 * {@code struct lconv}, from {@code <locale.h>}.
 */
public final class _T_lconv {

    /**
     * Returns the layout of {@code struct lconv}; the numeric formatting conventions returned by
     * {@link Locale#localeconv()}.
     * <p>
     * C names its members but leaves their order to the implementation; the order here was measured with
     * {@code offsetof} for each C library: the same on glibc and musl, where {@code int_p_sep_by_space} precedes
     * {@code int_n_cs_precedes}, and the reverse on macOS; 96 bytes in all on each (64-bit). Select a member by name,
     * e.g.:
     * {@snippet :
     * var decimalPoint = Locale.localeconv("decimal_point").getString(0L);
     * }
     * Raw pointer fields have zero-length targets. Use {@link Locale#localeconv(String)} for a bounded view.
     * The {@code char} members
     * ({@code frac_digits}, ...) are of {@link java.lang.foreign.ValueLayout#JAVA_BYTE}; {@code CHAR_MAX}, meaning
     * "not available", is {@code 127} on macOS, where {@code char} is signed, but {@code 255}, read as the byte
     * {@code -1}, on aarch64 Linux, where {@code char} is unsigned.
     *
     * @return the layout of {@code struct lconv}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static StructLayout layout() {
        return _Values.require("struct lconv").lconv;
    }

    private _T_lconv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
