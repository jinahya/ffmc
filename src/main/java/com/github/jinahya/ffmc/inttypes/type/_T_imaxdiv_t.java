package com.github.jinahya.ffmc.inttypes.type;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import com.github.jinahya.ffmc.Inttypes;

import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * The result of {@code imaxdiv}; C's {@code imaxdiv_t}, as a value.
 * <p>
 * C returns the structure by value; as it holds no pointer, it is copied into this record, which needs no arena,
 * and whose members are named rather than placed, as C allows them in either order.
 *
 * @param quot the quotient.
 * @param rem  the remainder.
 * @see Inttypes#imaxdiv(long, long)
 */
public record _T_imaxdiv_t(long quot, long rem) {

    /**
     * The layout of {@code imaxdiv_t}; a structure of the {@code intmax_t} members {@code quot} and
     * {@code rem}.
     * <p>
     * C allows the members in either order; they are {@code quot}, then {@code rem}, of 16 bytes in all, on glibc,
     * musl, and macOS, as measured with {@code offsetof} on aarch64.
     */
    public static final StructLayout LAYOUT = MemoryLayout.structLayout(JAVA_LONG.withName("quot"),
                                                                 JAVA_LONG.withName("rem"));

}
