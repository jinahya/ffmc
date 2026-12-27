package com.github.jinahya.ffmc.wctype;

import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.wctype.function._F_iswalnum;
import com.github.jinahya.ffmc.wctype.function._F_iswalpha;
import com.github.jinahya.ffmc.wctype.function._F_iswblank;
import com.github.jinahya.ffmc.wctype.function._F_iswcntrl;
import com.github.jinahya.ffmc.wctype.function._F_iswctype;
import com.github.jinahya.ffmc.wctype.function._F_iswdigit;
import com.github.jinahya.ffmc.wctype.function._F_iswgraph;
import com.github.jinahya.ffmc.wctype.function._F_iswlower;
import com.github.jinahya.ffmc.wctype.function._F_iswprint;
import com.github.jinahya.ffmc.wctype.function._F_iswpunct;
import com.github.jinahya.ffmc.wctype.function._F_iswspace;
import com.github.jinahya.ffmc.wctype.function._F_iswupper;
import com.github.jinahya.ffmc.wctype.function._F_iswxdigit;
import com.github.jinahya.ffmc.wctype.function._F_towctrans;
import com.github.jinahya.ffmc.wctype.function._F_towlower;
import com.github.jinahya.ffmc.wctype.function._F_towupper;
import com.github.jinahya.ffmc.wctype.function._F_wctrans;
import com.github.jinahya.ffmc.wctype.function._F_wctype;
import com.github.jinahya.ffmc.wctype.macro._Values;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Objects;

import static com.github.jinahya.ffmc.internal.Segments.requireString;

/**
 * Functions from {@code <wctype.h>} (C23 §7.32, C11 §7.30); classifying and mapping wide characters.
 * <p>
 * A wide character ({@code wint_t}) is a Java {@code int}: {@code wint_t} is a 4-byte integer on each C library known
 * (glibc, musl, and macOS; see {@link Libc}), unsigned on glibc and musl and signed on macOS, and {@code wchar_t} is a
 * 4-byte signed integer on each. So any {@code int} is a value of {@code wchar_t} or {@link Macro#WEOF() WEOF}, as C
 * requires of each argument of these functions; with the same bit pattern on each library, e.g. {@code WEOF} is
 * {@code -1}. Each function was found to accept any {@code int} without failing (e.g. {@code Integer.MIN_VALUE},
 * {@code 0x110000}), returning {@code 0} from the classifying functions and the argument from the mapping functions.
 * In a UTF-8 locale, on each library, a wide character is a Unicode code point.
 * <p>
 * The descriptors of {@code wctype_t} and {@code wctrans_t}, returned by {@link #wctype(Arena, String) wctype} and
 * {@link #wctrans(Arena, String) wctrans}, are Java {@code long}s, which hold the values of each library:
 * <table>
 *   <caption>The types per C library</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code wctype_t}</td><td>{@code unsigned long}; an address</td><td>{@code unsigned long}</td>
 *       <td>{@code uint32_t}; a bit mask</td></tr>
 *   <tr><td>{@code wctrans_t}</td><td>{@code const int32_t *}</td><td>{@code const int *}</td><td>{@code int}</td>
 *   </tr>
 * </table>
 * A 4-byte value is zero-extended ({@code wctype_t} on macOS) or sign-extended ({@code wctrans_t} on macOS); a pointer
 * is its address. A descriptor must be {@code 0} or a value returned by {@code wctype} or {@code wctrans} with the
 * same {@code LC_CTYPE} locale; this cannot be checked (e.g. glibc reads through a descriptor as a pointer), but a
 * value which does not fit in the type of the current library is rejected.
 * <p>
 * The results depend on the current C locale ({@code LC_CTYPE}), as set with {@code setlocale} of
 * {@code <locale.h>}. Note that the C locale of a JVM process is not the {@code "C"} locale: the Java launcher calls
 * {@code setlocale(LC_ALL, "")}, which takes it from the environment ({@code LC_ALL}, {@code LC_CTYPE},
 * {@code LANG}). In every common locale, the results for ASCII characters are those of the {@code "C"} locale.
 * <p>
 * Each method throws an {@link UnsupportedOperationException} if the C library of the current platform is not known.
 */
public final class Wctype {

    /**
     * Macros from {@code <wctype.h>}.
     */
    public static final class Macro {

        /**
         * Returns the value of {@code WEOF}; a value of {@code wint_t} which corresponds to no member of the extended
         * character set, e.g. the end of a file.
         * <p>
         * {@code WEOF} is {@code (wint_t)-1} on glibc, musl, and macOS; i.e. {@code 0xFFFFFFFF} on glibc and musl,
         * whose {@code wint_t} is unsigned, and {@code -1} on macOS; {@code -1} as a Java {@code int} on each.
         *
         * @return the value of {@code WEOF}; {@code -1}.
         * @throws UnsupportedOperationException if {@code WEOF} is not known for the current platform.
         */
        public static int WEOF() {
            _Values.require("WEOF");
            return -1;
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    /**
     * Checks that {@code wint_t} is known for the current platform.
     *
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     */
    private static void requireWint_t() {
        _Values.require("wint_t");
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswalnum(final int wc) throws Throwable {
        final int result = (int) _F_iswalnum.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is alphanumeric using C's {@code iswalnum}; i.e. any wide character
     * for which {@link #iswalpha(int) iswalpha} or {@link #iswdigit(int) iswdigit} is true.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswalnum(final int wc) throws Throwable {
        requireWint_t();
        return _iswalnum(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswalpha(final int wc) throws Throwable {
        final int result = (int) _F_iswalpha.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is alphabetic using C's {@code iswalpha}; i.e. any wide character for
     * which {@link #iswupper(int) iswupper} or {@link #iswlower(int) iswlower} is true, or one of a locale-specific set
     * of alphabetic wide characters for which none of {@code iswcntrl}, {@code iswdigit}, {@code iswpunct}, or {@code
     * iswspace} is true.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswalpha(final int wc) throws Throwable {
        requireWint_t();
        return _iswalpha(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswblank(final int wc) throws Throwable {
        final int result = (int) _F_iswblank.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a blank wide character using C's {@code iswblank}; i.e. a standard
     * blank wide character (space {@code L' '} or horizontal tab {@code L'\t'}), or one of a locale-specific set of
     * wide characters for which {@code iswspace} is true and that are used to separate words within a line; in the
     * {@code "C"} locale, only the former.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswblank(final int wc) throws Throwable {
        requireWint_t();
        return _iswblank(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswcntrl(final int wc) throws Throwable {
        final int result = (int) _F_iswcntrl.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a control wide character using C's {@code iswcntrl}; i.e. one of a
     * locale-specific set of wide characters that are not printing wide characters.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswcntrl(final int wc) throws Throwable {
        requireWint_t();
        return _iswcntrl(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswdigit(final int wc) throws Throwable {
        final int result = (int) _F_iswdigit.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a decimal digit using C's {@code iswdigit}; i.e. any wide character
     * that corresponds to a decimal-digit character, {@code '0'} through {@code '9'}.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswdigit(final int wc) throws Throwable {
        requireWint_t();
        return _iswdigit(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswgraph(final int wc) throws Throwable {
        final int result = (int) _F_iswgraph.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a printing wide character other than space using C's {@code
     * iswgraph}; i.e. any wide character for which {@link #iswprint(int) iswprint} is true and {@link #iswspace(int)
     * iswspace} is false.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswgraph(final int wc) throws Throwable {
        requireWint_t();
        return _iswgraph(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswlower(final int wc) throws Throwable {
        final int result = (int) _F_iswlower.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a lowercase letter using C's {@code iswlower}; i.e. any wide
     * character that corresponds to a lowercase letter, or one of a locale-specific set of wide characters for which
     * none of {@code iswcntrl}, {@code iswdigit}, {@code iswpunct}, or {@code iswspace} is true.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswlower(final int wc) throws Throwable {
        requireWint_t();
        return _iswlower(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswprint(final int wc) throws Throwable {
        final int result = (int) _F_iswprint.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a printing wide character using C's {@code iswprint}; i.e. one of a
     * locale-specific set of wide characters each of which occupies at least one printing position on a display device.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswprint(final int wc) throws Throwable {
        requireWint_t();
        return _iswprint(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswpunct(final int wc) throws Throwable {
        final int result = (int) _F_iswpunct.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a punctuation wide character using C's {@code iswpunct}; i.e. any
     * printing wide character that is one of a locale-specific set of punctuation wide characters for which neither
     * {@code iswspace} nor {@code iswalnum} is true.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswpunct(final int wc) throws Throwable {
        requireWint_t();
        return _iswpunct(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswspace(final int wc) throws Throwable {
        final int result = (int) _F_iswspace.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a white-space wide character using C's {@code iswspace}; i.e. one
     * of a locale-specific set of white-space wide characters for which none of {@code iswalnum}, {@code iswgraph}, or
     * {@code iswpunct} is true.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswspace(final int wc) throws Throwable {
        requireWint_t();
        return _iswspace(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswupper(final int wc) throws Throwable {
        final int result = (int) _F_iswupper.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is an uppercase letter using C's {@code iswupper}; i.e. any wide
     * character that corresponds to an uppercase letter, or one of a locale-specific set of wide characters for which
     * none of {@code iswcntrl}, {@code iswdigit}, {@code iswpunct}, or {@code iswspace} is true.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswupper(final int wc) throws Throwable {
        requireWint_t();
        return _iswupper(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswxdigit(final int wc) throws Throwable {
        final int result = (int) _F_iswxdigit.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Tests whether the specified wide character is a hexadecimal digit using C's {@code iswxdigit}; i.e. any wide
     * character that corresponds to a hexadecimal-digit character, {@code '0'} through {@code '9'}, {@code 'a'} through
     * {@code 'f'}, or {@code 'A'} through {@code 'F'}.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return non-zero if {@code wc} is such a wide character, in the current locale; {@code 0} otherwise, and for
     * {@code WEOF}.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswxdigit(final int wc) throws Throwable {
        requireWint_t();
        return _iswxdigit(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iswctype(final int wc, final long desc) throws Throwable {
        final int result = (int) _F_iswctype.HANDLE.invokeExact(wc, desc);
        return result;
    }

    /**
     * Tests whether the specified wide character has the property described by the specified descriptor using C's
     * {@code iswctype}.
     * <p>
     * E.g. {@code iswctype(wc, wctype(arena, "alpha"))} is equivalent to {@link #iswalpha(int) iswalpha(wc)}; likewise
     * for {@code "alnum"}, {@code "blank"}, {@code "cntrl"}, {@code "digit"}, {@code "graph"}, {@code "lower"},
     * {@code "print"}, {@code "punct"}, {@code "space"}, {@code "upper"}, and {@code "xdigit"}. The current
     * {@code LC_CTYPE} locale must be the same as during the call to {@code wctype} that returned {@code desc}.
     *
     * @param wc   the wide character; or {@link Macro#WEOF() WEOF}.
     * @param desc the descriptor, as returned by {@link #wctype(Arena, String) wctype}; or {@code 0}.
     * @return non-zero if {@code wc} has the property described by {@code desc}; {@code 0} otherwise, and if
     *         {@code desc} is {@code 0}.
     * @throws IllegalArgumentException      if {@code desc} does not fit in {@code wctype_t}; e.g. is negative, or
     *                                       greater than {@code 0xFFFFFFFF}, on macOS.
     * @throws UnsupportedOperationException if {@code wctype_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int iswctype(final int wc, final long desc) throws Throwable {
        return _iswctype(wc, _Values.require("wctype_t").requireValidWctype_t(desc, "desc"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wctype(final MemorySegment property) throws Throwable {
        final long result = (long) _F_wctype.HANDLE.invokeExact(property);
        return result;
    }

    /**
     * Returns a descriptor of the class of wide characters identified by the specified string using C's
     * {@code wctype}.
     *
     * @param property a segment holding the null-terminated name of the class; e.g. {@code "alpha"}.
     * @return a non-zero descriptor, for {@link #iswctype(int, long) iswctype}, if {@code property} identifies a valid
     *         class of wide characters in the current locale ({@code LC_CTYPE}); {@code 0} otherwise.
     * @throws IllegalArgumentException      if {@code property} is {@link MemorySegment#NULL} or has no null character
     *                                       within its bounds.
     * @throws UnsupportedOperationException if {@code wctype_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    static long wctype(final MemorySegment property) throws Throwable {
        _Values.require("wctype_t");
        return _wctype(requireString(property, "property"));
    }

    /**
     * Returns a descriptor of the class of wide characters identified by the specified string using C's
     * {@code wctype}.
     * <p>
     * The names {@code "alnum"}, {@code "alpha"}, {@code "blank"}, {@code "cntrl"}, {@code "digit"}, {@code "graph"},
     * {@code "lower"}, {@code "print"}, {@code "punct"}, {@code "space"}, {@code "upper"}, and {@code "xdigit"} are
     * valid in all locales.
     *
     * @param arena    an arena for allocating the native copy of {@code property}.
     * @param property the name of the class; e.g. {@code "alpha"}; encoded as UTF-8.
     * @return a non-zero descriptor, for {@link #iswctype(int, long) iswctype}, if {@code property} identifies a valid
     *         class of wide characters in the current locale ({@code LC_CTYPE}); {@code 0} otherwise.
     * @throws Throwable if the invocation fails.
     */
    public static long wctype(final Arena arena, final String property) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(property, "property is null");
        return _wctype(arena.allocateFrom(property));
    }

    /**
     * Returns a descriptor of the class of wide characters identified by the specified string using C's
     * {@code wctype}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #wctype(Arena, String)}.
     *
     * @param property the name of the class; e.g. {@code "alpha"}; encoded as UTF-8.
     * @return a non-zero descriptor, for {@link #iswctype(int, long) iswctype}, if {@code property} identifies a valid
     *         class of wide characters in the current locale ({@code LC_CTYPE}); {@code 0} otherwise.
     * @throws Throwable if the invocation fails.
     */
    public static long wctype(final String property) throws Throwable {
        Objects.requireNonNull(property, "property is null");
        try (var arena = Arena.ofConfined()) {
            return wctype(arena, property);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _towlower(final int wc) throws Throwable {
        final int result = (int) _F_towlower.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Converts the specified uppercase letter to a corresponding lowercase letter using C's {@code towlower}.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return if {@link #iswupper(int) iswupper} is true for {@code wc}, and there are one or more corresponding wide
     *         characters, in the current locale, for which {@link #iswlower(int) iswlower} is true, one of them (always
     *         the same one for a given locale); otherwise, {@code wc} unchanged.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int towlower(final int wc) throws Throwable {
        requireWint_t();
        return _towlower(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _towupper(final int wc) throws Throwable {
        final int result = (int) _F_towupper.HANDLE.invokeExact(wc);
        return result;
    }

    /**
     * Converts the specified lowercase letter to a corresponding uppercase letter using C's {@code towupper}.
     *
     * @param wc the wide character; or {@link Macro#WEOF() WEOF}.
     * @return if {@link #iswlower(int) iswlower} is true for {@code wc}, and there are one or more corresponding wide
     *         characters, in the current locale, for which {@link #iswupper(int) iswupper} is true, one of them (always
     *         the same one for a given locale); otherwise, {@code wc} unchanged.
     * @throws UnsupportedOperationException if {@code wint_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int towupper(final int wc) throws Throwable {
        requireWint_t();
        return _towupper(wc);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _towctrans(final int wc, final long desc) throws Throwable {
        final int result = (int) _F_towctrans.HANDLE.invokeExact(wc, desc);
        return result;
    }

    /**
     * Maps the specified wide character with the mapping described by the specified descriptor using C's
     * {@code towctrans}.
     * <p>
     * E.g. {@code towctrans(wc, wctrans(arena, "tolower"))} is equivalent to {@link #towlower(int) towlower(wc)}, and
     * {@code towctrans(wc, wctrans(arena, "toupper"))} to {@link #towupper(int) towupper(wc)}. The current
     * {@code LC_CTYPE} locale must be the same as during the call to {@code wctrans} that returned {@code desc}.
     *
     * @param wc   the wide character; or {@link Macro#WEOF() WEOF}.
     * @param desc the descriptor, as returned by {@link #wctrans(Arena, String) wctrans}; or {@code 0}.
     * @return the mapped value of {@code wc}; {@code wc} if {@code desc} is {@code 0}.
     * @throws IllegalArgumentException      if {@code desc} does not fit in {@code wctrans_t}; e.g. is not an
     *                                       {@code int}, on macOS.
     * @throws UnsupportedOperationException if {@code wctrans_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int towctrans(final int wc, final long desc) throws Throwable {
        return _towctrans(wc, _Values.require("wctrans_t").requireValidWctrans_t(desc, "desc"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _wctrans(final MemorySegment property) throws Throwable {
        final long result = (long) _F_wctrans.HANDLE.invokeExact(property);
        return result;
    }

    /**
     * Returns a descriptor of the mapping of wide characters identified by the specified string using C's
     * {@code wctrans}.
     *
     * @param property a segment holding the null-terminated name of the mapping; e.g. {@code "toupper"}.
     * @return a non-zero descriptor, for {@link #towctrans(int, long) towctrans}, if {@code property} identifies a
     *         valid mapping of wide characters in the current locale ({@code LC_CTYPE}); {@code 0} otherwise.
     * @throws IllegalArgumentException      if {@code property} is {@link MemorySegment#NULL} or has no null character
     *                                       within its bounds.
     * @throws UnsupportedOperationException if {@code wctrans_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    static long wctrans(final MemorySegment property) throws Throwable {
        _Values.require("wctrans_t");
        return _wctrans(requireString(property, "property"));
    }

    /**
     * Returns a descriptor of the mapping of wide characters identified by the specified string using C's
     * {@code wctrans}.
     * <p>
     * The names {@code "tolower"} and {@code "toupper"} are valid in all locales.
     *
     * @param arena    an arena for allocating the native copy of {@code property}.
     * @param property the name of the mapping; e.g. {@code "toupper"}; encoded as UTF-8.
     * @return a non-zero descriptor, for {@link #towctrans(int, long) towctrans}, if {@code property} identifies a valid
     *         mapping of wide characters in the current locale ({@code LC_CTYPE}); {@code 0} otherwise.
     * @throws Throwable if the invocation fails.
     */
    public static long wctrans(final Arena arena, final String property) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(property, "property is null");
        return _wctrans(arena.allocateFrom(property));
    }

    /**
     * Returns a descriptor of the mapping of wide characters identified by the specified string using C's
     * {@code wctrans}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #wctrans(Arena, String)}.
     *
     * @param property the name of the mapping; e.g. {@code "toupper"}; encoded as UTF-8.
     * @return a non-zero descriptor, for {@link #towctrans(int, long) towctrans}, if {@code property} identifies a valid
     *         mapping of wide characters in the current locale ({@code LC_CTYPE}); {@code 0} otherwise.
     * @throws Throwable if the invocation fails.
     */
    public static long wctrans(final String property) throws Throwable {
        Objects.requireNonNull(property, "property is null");
        try (var arena = Arena.ofConfined()) {
            return wctrans(arena, property);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private Wctype() {
        throw new AssertionError("instantiation is not allowed");
    }
}
