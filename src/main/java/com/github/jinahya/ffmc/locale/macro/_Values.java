package com.github.jinahya.ffmc.locale.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.util.ArrayList;
import java.util.Optional;

import static java.lang.foreign.ValueLayout.JAVA_BYTE;

/**
 * Values for {@code <locale.h>}, per C library known; see {@link Libc}.
 * <p>
 * The values were taken by compiling a C program, printing the {@code LC_*} macros, and {@code sizeof} and
 * {@code offsetof} of each member of {@code struct lconv}, against each library's headers, on aarch64: glibc 2.41
 * (Debian; {@code gcc:latest}), musl 1.2.6 (Alpine), and macOS (arm64, libSystem); and found the same for glibc and
 * musl on x86_64 (Docker's {@code linux/amd64}, emulated).
 * <table>
 *   <caption>Values per C library</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code LC_ALL}</td><td>6</td><td>6</td><td>0</td></tr>
 *   <tr><td>{@code LC_COLLATE}</td><td>3</td><td>3</td><td>1</td></tr>
 *   <tr><td>{@code LC_CTYPE}</td><td>0</td><td>0</td><td>2</td></tr>
 *   <tr><td>{@code LC_MONETARY}</td><td>4</td><td>4</td><td>3</td></tr>
 *   <tr><td>{@code LC_NUMERIC}</td><td>1</td><td>1</td><td>4</td></tr>
 *   <tr><td>{@code LC_TIME}</td><td>2</td><td>2</td><td>5</td></tr>
 *   <tr><td>{@code sizeof(struct lconv)}</td><td>96</td><td>96</td><td>96</td></tr>
 *   <tr><td>{@code offsetof} {@code int_n_cs_precedes} / {@code int_p_sep_by_space}</td>
 *       <td>90 / 89</td><td>90 / 89</td><td>89 / 90</td></tr>
 * </table>
 * The other members of {@code struct lconv} are at the same offsets on each: the ten {@code char *} members at
 * {@code 0}, {@code 8}, ..., {@code 72}, and the other {@code char} members from {@code 80}; see {@link #lconv}.
 */
public enum _Values {

    GLIBC(6, 3, 0, 4, 1, 2, false),

    MUSL(6, 3, 0, 4, 1, 2, false),

    DARWIN(0, 1, 2, 3, 4, 5, true);

    /**
     * The values of the C library of the current platform; empty if not known.
     */
    private static final Optional<_Values> CURRENT = Libc.current().map(l -> valueOf(l.name()));

    /**
     * Returns the values of the C library of the current platform.
     *
     * @return the values of the C library of the current platform; empty if not known.
     */
    public static Optional<_Values> current() {
        return CURRENT;
    }

    /**
     * Returns the values of the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "LC_ALL"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }

    _Values(final int lcAll, final int lcCollate, final int lcCtype, final int lcMonetary, final int lcNumeric,
            final int lcTime, final boolean intCsPrecedesFirst) {
        this.lcAll = lcAll;
        this.lcCollate = lcCollate;
        this.lcCtype = lcCtype;
        this.lcMonetary = lcMonetary;
        this.lcNumeric = lcNumeric;
        this.lcTime = lcTime;
        this.lconv = lconv(intCsPrecedesFirst);
    }

    /**
     * Returns the layout of {@code struct lconv}, in the order measured.
     *
     * @param intCsPrecedesFirst whether {@code int_n_cs_precedes} precedes {@code int_p_sep_by_space}, as on macOS
     *                           (which follows the order of the C standard's list); otherwise, as on glibc and musl,
     *                           {@code int_p_sep_by_space} precedes {@code int_n_cs_precedes}.
     * @return the layout of {@code struct lconv}.
     */
    private static StructLayout lconv(final boolean intCsPrecedesFirst) {
        final var members = new ArrayList<MemoryLayout>();
        for (final var name : new String[] {
                "decimal_point", "thousands_sep", "grouping", "int_curr_symbol", "currency_symbol",
                "mon_decimal_point", "mon_thousands_sep", "mon_grouping", "positive_sign", "negative_sign"}) {
            members.add(ValueLayout.ADDRESS.withName(name));
        }
        for (final var name : new String[] {
                "int_frac_digits", "frac_digits", "p_cs_precedes", "p_sep_by_space", "n_cs_precedes",
                "n_sep_by_space", "p_sign_posn", "n_sign_posn", "int_p_cs_precedes"}) {
            members.add(JAVA_BYTE.withName(name));
        }
        if (intCsPrecedesFirst) {
            members.add(JAVA_BYTE.withName("int_n_cs_precedes"));
            members.add(JAVA_BYTE.withName("int_p_sep_by_space"));
        } else {
            members.add(JAVA_BYTE.withName("int_p_sep_by_space"));
            members.add(JAVA_BYTE.withName("int_n_cs_precedes"));
        }
        for (final var name : new String[] {"int_n_sep_by_space", "int_p_sign_posn", "int_n_sign_posn"}) {
            members.add(JAVA_BYTE.withName(name));
        }
        final long size = members.stream().mapToLong(MemoryLayout::byteSize).sum();
        final long alignment = ValueLayout.ADDRESS.byteAlignment();
        final long padding = (alignment - size % alignment) % alignment;
        if (padding > 0L) {
            members.add(MemoryLayout.paddingLayout(padding));
        }
        return MemoryLayout.structLayout(members.toArray(MemoryLayout[]::new)).withName("lconv");
    }

    public final int lcAll;

    public final int lcCollate;

    public final int lcCtype;

    public final int lcMonetary;

    public final int lcNumeric;

    public final int lcTime;

    /**
     * The layout of {@code struct lconv}; its {@code char *} members are of {@link Segments#C_STRING}, readable with
     * {@code getString(0)}.
     */
    public final StructLayout lconv;
}
