package com.github.jinahya.ffmc.stdlib.type;

import com.github.jinahya.ffmc.stdlib.macro._Values;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import com.github.jinahya.ffmc.Stdlib;

import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * The result of {@code div}; C's {@code div_t}, as a value.
 * <p>
 * C returns the structure by value; as it holds no pointer, it is copied into this record, which needs no arena,
 * and whose members are named rather than placed, as C allows them in either order.
 *
 * @param quot the quotient.
 * @param rem  the remainder.
 * @see Stdlib#div(int, int)
 */
public record _T_div_t(int quot, int rem) {

    /**
     * The layout of {@code div_t}; a structure of the {@code int} members {@code quot} and {@code rem}.
     * <p>
     * C allows the members in either order; they are {@code quot}, then {@code rem}, of 8 bytes in all, on glibc, musl,
     * and macOS, as measured with {@code offsetof}.
     */
    public static final StructLayout LAYOUT = layout(JAVA_INT);

    /**
     * Returns the layout of a structure of two members, {@code quot} and {@code rem}, of the specified layout, in the
     * order of the C library of the current platform; {@code quot} first on an unknown C library, whose callers must
     * reject it first.
     *
     * @param member the layout of each member.
     * @return the layout of the structure.
     */
    public static StructLayout layout(final ValueLayout member) {
        final var quot = member.withName("quot");
        final var rem = member.withName("rem");
        return _Values.CURRENT.map(v -> v.quotFirst).orElse(true)
               ? MemoryLayout.structLayout(quot, rem)
               : MemoryLayout.structLayout(rem, quot);
    }
}
