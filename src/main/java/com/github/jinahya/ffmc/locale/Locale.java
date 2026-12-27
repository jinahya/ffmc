package com.github.jinahya.ffmc.locale;

import com.github.jinahya.ffmc.internal.Segments;
import com.github.jinahya.ffmc.locale.function._F_localeconv;
import com.github.jinahya.ffmc.locale.function._F_setlocale;
import com.github.jinahya.ffmc.locale.macro._Values;
import org.jspecify.annotations.Nullable;

import java.lang.foreign.AddressLayout;
import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.util.Objects;
import java.util.Optional;

import static com.github.jinahya.ffmc.internal.Segments.requireString;

/**
 * Functions from {@code <locale.h>}.
 * <p>
 * Not to be confused with {@link java.util.Locale}: C's locale is a process-wide state of the C library, separate from
 * Java's default locale, and changing either does not change the other. It affects C functions only, e.g. the
 * decimal-point character of {@code printf} and {@code strtod}, {@code strcoll}, and the character classification of
 * {@code <ctype.h>}.
 * <p>
 * C's locale is shared by every thread of the process, including the JVM's own and other libraries' native code;
 * {@code setlocale} is not thread-safe in C (a call may race with any function affected by the locale). A program
 * which changes it should do so once, early, or restore it exactly afterwards, as the C standard's example does:
 * {@snippet :
 * try (var arena = Arena.ofConfined()) {
 *     // copy the string now; the next call of setlocale may overwrite it
 *     final var saved = Locale.setlocale(Locale.Macro.LC_ALL(), MemorySegment.NULL).getString(0L);
 *     try {
 *         Locale.setlocale(arena, Locale.Macro.LC_ALL(), "C");
 *         // ...
 *     } finally {
 *         Locale.setlocale(arena, Locale.Macro.LC_ALL(), saved);
 *     }
 * }
 * }
 *
 * @see Macro
 */
public final class Locale {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <locale.h>}; the categories for {@link Locale#setlocale(int, MemorySegment) setlocale}.
     * <p>
     * Their values differ per C library (see the table of each); they were taken by compiling a C program against
     * each library's {@code <locale.h>}, on aarch64: glibc 2.41 (Debian), musl 1.2.6 (Alpine), and macOS (arm64).
     * Not included are {@code NULL} ({@link MemorySegment#NULL}), and the implementation-defined categories (e.g.
     * POSIX's {@code LC_MESSAGES}).
     */
    public static final class Macro {

        /**
         * Returns the value of {@code LC_ALL}; the category of the program's entire locale.
         *
         * @return the value of {@code LC_ALL}; {@code 6} on glibc and musl, {@code 0} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int LC_ALL() {
            return _Values.require("LC_ALL").lcAll;
        }

        /**
         * Returns the value of {@code LC_COLLATE}; the category affecting {@code strcoll} and {@code strxfrm}.
         *
         * @return the value of {@code LC_COLLATE}; {@code 3} on glibc and musl, {@code 1} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int LC_COLLATE() {
            return _Values.require("LC_COLLATE").lcCollate;
        }

        /**
         * Returns the value of {@code LC_CTYPE}; the category affecting the character handling functions, and the
         * multibyte and wide character functions.
         *
         * @return the value of {@code LC_CTYPE}; {@code 0} on glibc and musl, {@code 2} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int LC_CTYPE() {
            return _Values.require("LC_CTYPE").lcCtype;
        }

        /**
         * Returns the value of {@code LC_MONETARY}; the category affecting the monetary formatting information
         * returned by {@link Locale#localeconv() localeconv}.
         *
         * @return the value of {@code LC_MONETARY}; {@code 4} on glibc and musl, {@code 3} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int LC_MONETARY() {
            return _Values.require("LC_MONETARY").lcMonetary;
        }

        /**
         * Returns the value of {@code LC_NUMERIC}; the category affecting the decimal-point character of the
         * formatted input/output and string conversion functions, and the non-monetary formatting information
         * returned by {@link Locale#localeconv() localeconv}.
         *
         * @return the value of {@code LC_NUMERIC}; {@code 1} on glibc and musl, {@code 4} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int LC_NUMERIC() {
            return _Values.require("LC_NUMERIC").lcNumeric;
        }

        /**
         * Returns the value of {@code LC_TIME}; the category affecting {@code strftime} and {@code wcsftime}.
         *
         * @return the value of {@code LC_TIME}; {@code 2} on glibc and musl, {@code 5} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int LC_TIME() {
            return _Values.require("LC_TIME").lcTime;
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // ------------------------------------------------------------------------------------------------------- setlocale

    private static MemorySegment _setlocale(final int category, final MemorySegment locale) throws Throwable {
        return (MemorySegment) _F_setlocale.HANDLE.invokeExact(category, locale);
    }

    /**
     * Selects, or queries, the specified portion of the program's locale using C's {@code setlocale}.
     * <p>
     * A {@code locale} of {@code "C"} selects the minimal environment for C translation, the one in effect at program
     * startup; {@code ""} selects the locale-specific native environment (from {@code LC_ALL}, {@code LC_*}, and
     * {@code LANG} of the environment); other names are implementation-defined. {@link MemorySegment#NULL} queries
     * the current locale of {@code category} without changing it.
     * <p>
     * The returned string is in static storage of the C library: it must not be modified, and it is valid only until
     * the next call of {@code setlocale} (by any thread), or until the calling thread exits; copy it at once with
     * {@link MemorySegment#getString(long) getString(0)}. Passing that string back, with the same category, restores
     * that part of the locale.
     * <p>
     * The locale is process-wide; see {@link Locale} on changing it in a JVM.
     *
     * @param category the category; one of {@link Macro}'s, e.g. {@link Macro#LC_ALL() LC_ALL()}.
     * @param locale   a segment holding the null-terminated name of the locale; or {@link MemorySegment#NULL} to
     *                 query.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the name of the
     *         locale of {@code category}, new or current; or {@link MemorySegment#NULL} if the selection cannot be
     *         honored (e.g. an unknown name or category), in which case the locale is not changed.
     * @throws IllegalArgumentException if {@code locale} is not {@link MemorySegment#NULL} and has no null character
     *                                  within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment setlocale(final int category, final MemorySegment locale) throws Throwable {
        if (!Objects.requireNonNull(locale, "locale is null").equals(MemorySegment.NULL)) {
            requireString(locale, "locale");
        }
        return _setlocale(category, locale);
    }

    /**
     * Selects the specified portion of the program's locale using C's {@code setlocale}, and returns the name of the
     * new locale as a string.
     * <p>
     * See {@link #setlocale(int, MemorySegment)}; query with {@link MemorySegment#NULL} there. The name is copied into
     * the returned string, so a later call of {@code setlocale}, which may overwrite C's string, does not change it.
     *
     * @param arena    an arena for allocating the native copy of {@code locale}.
     * @param category the category; one of {@link Macro}'s, e.g. {@link Macro#LC_ALL() LC_ALL()}.
     * @param locale   the name of the locale, e.g. {@code "C"} or {@code ""}; encoded as UTF-8.
     * @return the name of the new locale of {@code category}; or {@code null} if the selection cannot be honored, in
     *         which case the locale is not changed.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String setlocale(final Arena arena, final int category, final String locale)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(locale, "locale is null");
        return Optional.of(_setlocale(category, arena.allocateFrom(locale)))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> v.getString(0L))
                .orElse(null);
    }

    /**
     * Selects the specified portion of the program's locale using C's {@code setlocale}, and returns the name of the
     * new locale as a string.
     * <p>
     * The name of the locale is copied into a temporary arena, freed before this method returns. See
     * {@link #setlocale(Arena, int, String)}.
     *
     * @param category the category; one of {@link Macro}'s, e.g. {@link Macro#LC_ALL() LC_ALL()}.
     * @param locale   the name of the locale, e.g. {@code "C"} or {@code ""}; encoded as UTF-8.
     * @return the name of the new locale of {@code category}; or {@code null} if the selection cannot be honored, in
     *         which case the locale is not changed.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String setlocale(final int category, final String locale) throws Throwable {
        Objects.requireNonNull(locale, "locale is null");
        try (var arena = Arena.ofConfined()) {
            return setlocale(arena, category, locale);
        }
    }

    // ----------------------------------------------------------------------------------------------------------- lconv

    /**
     * Returns the layout of {@code struct lconv}; the numeric formatting conventions returned by
     * {@link #localeconv()}.
     * <p>
     * C names its members but leaves their order to the implementation; the order here was measured with
     * {@code offsetof} for each C library: the same on glibc and musl, where {@code int_p_sep_by_space} precedes
     * {@code int_n_cs_precedes}, and the reverse on macOS; 96 bytes in all on each (64-bit). Select a member by name,
     * e.g.:
     * {@snippet :
     * var decimalPoint = Locale.localeconv("decimal_point").getString(0L);
     * }
     * Raw pointer fields have zero-length targets. Use {@link #localeconv(String)} for a bounded view.
     * The {@code char} members
     * ({@code frac_digits}, ...) are of {@link java.lang.foreign.ValueLayout#JAVA_BYTE}; {@code CHAR_MAX}, meaning
     * "not available", is {@code 127} on macOS, where {@code char} is signed, but {@code 255}, read as the byte
     * {@code -1}, on aarch64 Linux, where {@code char} is unsigned.
     *
     * @return the layout of {@code struct lconv}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static StructLayout lconv() {
        return _Values.require("struct lconv").lconv;
    }

    // ------------------------------------------------------------------------------------------------------ localeconv

    private static MemorySegment _localeconv() throws Throwable {
        return (MemorySegment) _F_localeconv.HANDLE.invokeExact();
    }

    /**
     * Returns the numeric formatting conventions of the current locale using C's {@code localeconv}.
     * <p>
     * The returned structure is in static storage of the C library: it must not be modified, and it may be
     * overwritten by the next call of {@code localeconv}, or of {@code setlocale} with {@code LC_ALL},
     * {@code LC_MONETARY}, or {@code LC_NUMERIC}; read what is needed at once. In the {@code "C"} locale,
     * {@code decimal_point} is {@code "."}, the other strings are {@code ""}, and the {@code char} members are
     * {@code CHAR_MAX}.
     *
     * @return a segment of {@link #lconv()}'s size, holding the {@code struct lconv}.
     * @throws UnsupportedOperationException if the layout of {@code struct lconv} is not known for the current
     *                                       platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static MemorySegment localeconv() throws Throwable {
        _Values.require("struct lconv");
        return _localeconv().asReadOnly();
    }

    /**
     * Returns a string or grouping field, readable with {@link MemorySegment#getString(long) getString(0)}; it must not
     * be modified. The same lifetime restrictions as for {@link #localeconv()} apply.
     *
     * @param name the name of a pointer member of {@code struct lconv}.
     * @return a segment pointing at the null-terminated bytes of that member.
     * @throws IllegalArgumentException if the name does not identify a pointer member.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment localeconv(final String name) throws Throwable {
        final var path = MemoryLayout.PathElement.groupElement(name);
        final var layout = lconv();
        if (!(layout.select(path) instanceof AddressLayout)) {
            throw new IllegalArgumentException("not a pointer member: " + name);
        }
        return localeconv().get(Segments.C_STRING, layout.byteOffset(path));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private Locale() {
        throw new AssertionError("instantiation is not allowed");
    }
}
