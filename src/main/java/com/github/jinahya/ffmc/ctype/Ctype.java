package com.github.jinahya.ffmc.ctype;

import com.github.jinahya.ffmc.ctype.function._F_isalnum;
import com.github.jinahya.ffmc.ctype.function._F_isalpha;
import com.github.jinahya.ffmc.ctype.function._F_isblank;
import com.github.jinahya.ffmc.ctype.function._F_iscntrl;
import com.github.jinahya.ffmc.ctype.function._F_isdigit;
import com.github.jinahya.ffmc.ctype.function._F_isgraph;
import com.github.jinahya.ffmc.ctype.function._F_islower;
import com.github.jinahya.ffmc.ctype.function._F_isprint;
import com.github.jinahya.ffmc.ctype.function._F_ispunct;
import com.github.jinahya.ffmc.ctype.function._F_isspace;
import com.github.jinahya.ffmc.ctype.function._F_isupper;
import com.github.jinahya.ffmc.ctype.function._F_isxdigit;
import com.github.jinahya.ffmc.ctype.function._F_tolower;
import com.github.jinahya.ffmc.ctype.function._F_toupper;
import com.github.jinahya.ffmc.stdio.Stdio;

/**
 * Functions from {@code <ctype.h>} (C23 §7.4, C11 §7.4); classifying and mapping characters.
 * <p>
 * Each function takes an {@code int} whose value must be {@link Stdio.Macro#EOF() EOF} or representable as an
 * {@code unsigned char} ({@code 0} through {@code 255}); C leaves any other value undefined (e.g. glibc indexes a
 * table with it, reading out of its bounds), so the methods here reject it with an {@link IllegalArgumentException}.
 * A Java {@code byte} must thus be passed as {@code b & 0xFF}, not sign-extended.
 * <p>
 * The results depend on the current C locale ({@code LC_CTYPE}), as set with {@code setlocale} of
 * {@code <locale.h>}. Note that the C locale of a JVM process is not the {@code "C"} locale: the Java launcher calls
 * {@code setlocale(LC_ALL, "")}, which takes it from the environment ({@code LC_ALL}, {@code LC_CTYPE},
 * {@code LANG}). E.g. on macOS, in a UTF-8 locale, {@code isalpha(0xE9)} returns non-zero, whereas glibc and musl
 * return {@code 0} for it. In every common locale, the results for ASCII characters are those of the {@code "C"}
 * locale.
 */
public final class Ctype {

    /**
     * Checks that the specified value is {@link Stdio.Macro#EOF() EOF} or representable as an {@code unsigned char}.
     *
     * @param c the value to check.
     * @return the {@code c}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     */
    private static int requireValidC(final int c) {
        if (c != Stdio.Macro.EOF() && (c < 0 || c > 0xFF)) {
            throw new IllegalArgumentException("c(" + c + ") is neither EOF nor representable as an unsigned char");
        }
        return c;
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isalnum(final int c) throws Throwable {
        final int result = (int) _F_isalnum.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is alphanumeric using C's {@code isalnum}; i.e. any character for which
     * {@link #isalpha(int) isalpha} or {@link #isdigit(int) isdigit} is true.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isalnum(final int c) throws Throwable {
        return _isalnum(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isalpha(final int c) throws Throwable {
        final int result = (int) _F_isalpha.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is alphabetic using C's {@code isalpha}; i.e. any character for which
     * {@link #isupper(int) isupper} or {@link #islower(int) islower} is true, or which is one of a locale-specific set
     * of alphabetic characters; in the {@code "C"} locale, only the former.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isalpha(final int c) throws Throwable {
        return _isalpha(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isblank(final int c) throws Throwable {
        final int result = (int) _F_isblank.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a blank character using C's {@code isblank}; i.e. any character that is
     * a standard blank character (space {@code ' '} or horizontal tab {@code '\t'}), or one of a locale-specific set of
     * characters used to separate words within a line; in the {@code "C"} locale, only the former.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isblank(final int c) throws Throwable {
        return _isblank(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _iscntrl(final int c) throws Throwable {
        final int result = (int) _F_iscntrl.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a control character using C's {@code iscntrl}; i.e. any character that
     * is a control character; e.g. {@code 0x00} through {@code 0x1F}, and {@code 0x7F}, in ASCII.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int iscntrl(final int c) throws Throwable {
        return _iscntrl(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isdigit(final int c) throws Throwable {
        final int result = (int) _F_isdigit.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a decimal digit using C's {@code isdigit}; i.e. any character that is a
     * decimal-digit character, {@code '0'} through {@code '9'}.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isdigit(final int c) throws Throwable {
        return _isdigit(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isgraph(final int c) throws Throwable {
        final int result = (int) _F_isgraph.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a printing character other than space using C's {@code isgraph}; i.e.
     * any character that is a printing character except space ({@code ' '}).
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isgraph(final int c) throws Throwable {
        return _isgraph(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _islower(final int c) throws Throwable {
        final int result = (int) _F_islower.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a lowercase letter using C's {@code islower}; i.e. any character that is
     * a lowercase letter, or one of a locale-specific set of characters for which none of {@code iscntrl}, {@code
     * isdigit}, {@code ispunct}, or {@code isspace} is true; in the {@code "C"} locale, only the former.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int islower(final int c) throws Throwable {
        return _islower(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isprint(final int c) throws Throwable {
        final int result = (int) _F_isprint.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a printing character using C's {@code isprint}; i.e. any character that
     * is a printing character, including space ({@code ' '}).
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isprint(final int c) throws Throwable {
        return _isprint(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _ispunct(final int c) throws Throwable {
        final int result = (int) _F_ispunct.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a punctuation character using C's {@code ispunct}; i.e. any character
     * that is one of a locale-specific set of punctuation printing characters for which neither {@code isspace} nor
     * {@code isalnum} is true; in the {@code "C"} locale, every such printing character.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int ispunct(final int c) throws Throwable {
        return _ispunct(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isspace(final int c) throws Throwable {
        final int result = (int) _F_isspace.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a white-space character using C's {@code isspace}; i.e. any character
     * that is a standard white-space character (space {@code ' '}, form feed {@code '\f'}, new-line {@code '\n'},
     * carriage return {@code '\r'}, horizontal tab {@code '\t'}, or vertical tab {@code '\v'}), or one of a
     * locale-specific set of characters for which {@code isalnum} is false; in the {@code "C"} locale, only the former.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isspace(final int c) throws Throwable {
        return _isspace(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isupper(final int c) throws Throwable {
        final int result = (int) _F_isupper.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is an uppercase letter using C's {@code isupper}; i.e. any character that
     * is an uppercase letter, or one of a locale-specific set of characters for which none of {@code iscntrl}, {@code
     * isdigit}, {@code ispunct}, or {@code isspace} is true; in the {@code "C"} locale, only the former.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isupper(final int c) throws Throwable {
        return _isupper(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _isxdigit(final int c) throws Throwable {
        final int result = (int) _F_isxdigit.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Tests whether the specified character is a hexadecimal digit using C's {@code isxdigit}; i.e. any character that
     * is a hexadecimal-digit character, {@code '0'} through {@code '9'}, {@code 'a'} through {@code 'f'}, or {@code
     * 'A'} through {@code 'F'}.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return non-zero if {@code c} is such a character, in the current locale; {@code 0} otherwise, and for
     * {@code EOF}.
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int isxdigit(final int c) throws Throwable {
        return _isxdigit(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _tolower(final int c) throws Throwable {
        final int result = (int) _F_tolower.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Converts the specified uppercase letter to a corresponding lowercase letter using C's {@code tolower}.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return if {@link #isupper(int) isupper} is true for {@code c} and the current locale has one or more
     * corresponding characters for which {@link #islower(int) islower} is true, one of them (always the same one for a
     * given locale); otherwise, {@code c} unchanged (e.g. {@code EOF}).
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int tolower(final int c) throws Throwable {
        return _tolower(requireValidC(c));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _toupper(final int c) throws Throwable {
        final int result = (int) _F_toupper.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Converts the specified lowercase letter to a corresponding uppercase letter using C's {@code toupper}.
     *
     * @param c the character, as an {@code unsigned char} converted to an {@code int}; or {@code EOF}.
     * @return if {@link #islower(int) islower} is true for {@code c} and the current locale has one or more
     * corresponding characters for which {@link #isupper(int) isupper} is true, one of them (always the same one for a
     * given locale); otherwise, {@code c} unchanged (e.g. {@code EOF}).
     * @throws IllegalArgumentException if {@code c} is neither {@code EOF} nor in {@code [0, 255]}.
     * @throws Throwable                if the invocation fails.
     */
    public static int toupper(final int c) throws Throwable {
        return _toupper(requireValidC(c));
    }

    private Ctype() {
        throw new AssertionError("instantiation is not allowed");
    }
}
