package com.github.jinahya.ffmc.stdlib.type;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import com.github.jinahya.ffmc.Stdlib;

/**
 * The result of {@code lldiv}; C's {@code lldiv_t}, as a value. See {@link _T_div_t}.
 *
 * @param quot the quotient.
 * @param rem  the remainder.
 * @see Stdlib#lldiv(long, long)
 */
public record _T_lldiv_t(long quot, long rem) {

    /**
     * The layout of {@code lldiv_t}; a structure of the {@code long long int} members {@code quot} and
     * {@code rem}.
     * <p>
     * See {@link _T_div_t#LAYOUT}; 16 bytes in all on glibc, musl, and macOS.
     */
    public static final StructLayout LAYOUT = _T_div_t.layout(Handles.C_LONG_LONG);

}
