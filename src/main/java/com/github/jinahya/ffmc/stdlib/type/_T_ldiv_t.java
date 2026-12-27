package com.github.jinahya.ffmc.stdlib.type;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import com.github.jinahya.ffmc.Stdlib;

/**
 * The result of {@code ldiv}; C's {@code ldiv_t}, as a value. See {@link _T_div_t}.
 *
 * @param quot the quotient; in the range of C's {@code long}.
 * @param rem  the remainder; in the range of C's {@code long}.
 * @see Stdlib#ldiv(long, long)
 */
public record _T_ldiv_t(long quot, long rem) {

    /**
     * The layout of {@code ldiv_t}; a structure of the {@code long int} members {@code quot} and {@code rem}.
     * <p>
     * See {@link _T_div_t#LAYOUT}; 16 bytes in all on 64-bit glibc, musl, and macOS.
     */
    public static final StructLayout LAYOUT = _T_div_t.layout(Handles.C_LONG);

}
