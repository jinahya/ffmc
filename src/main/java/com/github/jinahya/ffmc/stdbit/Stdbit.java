package com.github.jinahya.ffmc.stdbit;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_ceil_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_ceil_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_ceil_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_ceil_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_ceil_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_floor_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_floor_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_floor_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_floor_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_floor_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_width_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_width_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_width_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_width_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_bit_width_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_ones_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_ones_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_ones_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_ones_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_ones_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_zeros_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_zeros_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_zeros_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_zeros_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_count_zeros_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_one_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_one_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_one_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_one_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_one_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_zero_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_zero_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_zero_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_zero_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_leading_zero_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_one_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_one_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_one_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_one_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_one_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_zero_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_zero_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_zero_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_zero_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_first_trailing_zero_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_has_single_bit_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_has_single_bit_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_has_single_bit_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_has_single_bit_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_has_single_bit_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_ones_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_ones_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_ones_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_ones_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_ones_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_zeros_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_zeros_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_zeros_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_zeros_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_leading_zeros_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_ones_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_ones_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_ones_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_ones_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_ones_us;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_zeros_uc;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_zeros_ui;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_zeros_ul;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_zeros_ull;
import com.github.jinahya.ffmc.stdbit.function._F_stdc_trailing_zeros_us;

import java.nio.ByteOrder;

/**
 * Functions from {@code <stdbit.h>} (C23 §7.18); bit and byte utilities, new in C23.
 * <p>
 * Each function of C23 §7.18.3 through §7.18.16 comes in five variants, one per standard unsigned integer type:
 * {@code _uc} ({@code unsigned char}), {@code _us} ({@code unsigned short}), {@code _ui} ({@code unsigned int}),
 * {@code _ul} ({@code unsigned long}), and {@code _ull} ({@code unsigned long long}); each is bound here. A Java
 * {@code byte}, {@code short}, {@code int}, or {@code long} carries the bits of the unsigned value; e.g.
 * {@code (byte) 0x80} is the {@code unsigned char} {@code 128}. The type-generic functions without a suffix (e.g.
 * {@code stdc_leading_zeros}) are not bound: they are macros in glibc, with no symbols of their own (C23 §7.18.1
 * leaves it unspecified whether they are).
 * <p>
 * Of the C libraries known, only glibc 2.39 and later export these functions; musl (1.2.6) and macOS (as of 27) do not
 * have {@code <stdbit.h>}. A missing function throws an {@link UnsatisfiedLinkError} when invoked; check with
 * {@link Handles#available(String)}.
 *
 * @see Macro
 */
public final class Stdbit {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <stdbit.h>} (C23 §7.18.2).
     * <p>
     * The values were taken by compiling a C program, printing the macros, against glibc 2.41's {@code <stdbit.h>}
     * (Debian; {@code gcc:latest}), whose definitions are {@code __LITTLE_ENDIAN} ({@code 1234}),
     * {@code __BIG_ENDIAN} ({@code 4321}), and {@code __BYTE_ORDER} (either of them). musl (1.2.6) and macOS (as of
     * 27) have no {@code <stdbit.h>}; the methods throw an {@link UnsupportedOperationException} there, and on
     * unknown platforms.
     * <p>
     * Not included is {@code __STDC_VERSION_STDBIT_H__} ({@code 202311L}).
     */
    public static final class Macro {

        private static void requireGlibc(final String macro) {
            if (Libc.require(macro) != Libc.GLIBC) {
                throw new UnsupportedOperationException(
                        macro + " is not defined by the C library of this platform; it has no <stdbit.h>");
            }
        }

        /**
         * Returns the value of {@code __STDC_ENDIAN_LITTLE__}; which represents the little-endian byte order.
         *
         * @return the value of {@code __STDC_ENDIAN_LITTLE__}; {@code 1234} on glibc.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int __STDC_ENDIAN_LITTLE__() {
            requireGlibc("__STDC_ENDIAN_LITTLE__");
            return 1234;
        }

        /**
         * Returns the value of {@code __STDC_ENDIAN_BIG__}; which represents the big-endian byte order.
         *
         * @return the value of {@code __STDC_ENDIAN_BIG__}; {@code 4321} on glibc.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int __STDC_ENDIAN_BIG__() {
            requireGlibc("__STDC_ENDIAN_BIG__");
            return 4321;
        }

        /**
         * Returns the value of {@code __STDC_ENDIAN_NATIVE__}; which represents the byte order of the execution
         * environment, taken here from {@link ByteOrder#nativeOrder()}.
         *
         * @return the value of {@code __STDC_ENDIAN_NATIVE__}; {@link #__STDC_ENDIAN_LITTLE__()} on a little-endian
         *         platform, {@link #__STDC_ENDIAN_BIG__()} on a big-endian one.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int __STDC_ENDIAN_NATIVE__() {
            requireGlibc("__STDC_ENDIAN_NATIVE__");
            return ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
                   ? __STDC_ENDIAN_LITTLE__()
                   : __STDC_ENDIAN_BIG__();
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Checks that the specified value, the bits of an {@code unsigned long}, fits in C's {@code unsigned long}; always
     * true with an 8-byte {@code long}.
     *
     * @param value the value to check.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     */
    static long requireValidUnsignedLong(final long value) {
        if (Handles.C_LONG.byteSize() < Long.BYTES && (value >>> Integer.SIZE) != 0L) {
            throw new IllegalArgumentException("value(" + value + ") does not fit in a 4-byte unsigned long");
        }
        return value;
    }

    // --------------------------------------------------------------------------------------------------- leading_zeros

    private static int _stdc_leading_zeros_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_leading_zeros_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned char} value, starting from the most significant
     * bit, using C's {@code stdc_leading_zeros_uc} (C23 §7.18.3).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 8}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_zeros_uc(final byte value) throws Throwable {
        return _stdc_leading_zeros_uc(value);
    }

    private static int _stdc_leading_zeros_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_leading_zeros_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned short} value, starting from the most significant
     * bit, using C's {@code stdc_leading_zeros_us} (C23 §7.18.3).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 16}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_zeros_us(final short value) throws Throwable {
        return _stdc_leading_zeros_us(value);
    }

    private static int _stdc_leading_zeros_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_leading_zeros_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned int} value, starting from the most significant
     * bit, using C's {@code stdc_leading_zeros_ui} (C23 §7.18.3).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 32}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_zeros_ui(final int value) throws Throwable {
        return _stdc_leading_zeros_ui(value);
    }

    private static int _stdc_leading_zeros_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_leading_zeros_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned long int} value, starting from the most
     * significant bit, using C's {@code stdc_leading_zeros_ul} (C23 §7.18.3).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the most significant bit; the width of
     *         {@code unsigned long} ({@code 64} on LP64) if {@code value} is 0.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_leading_zeros_ul(final long value) throws Throwable {
        return _stdc_leading_zeros_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_leading_zeros_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_leading_zeros_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned long long int} value, starting from the most
     * significant bit, using C's {@code stdc_leading_zeros_ull} (C23 §7.18.3).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 64}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_zeros_ull(final long value) throws Throwable {
        return _stdc_leading_zeros_ull(value);
    }

    // ---------------------------------------------------------------------------------------------------- leading_ones

    private static int _stdc_leading_ones_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_leading_ones_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned char} value, starting from the most significant
     * bit, using C's {@code stdc_leading_ones_uc} (C23 §7.18.4).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 8}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_ones_uc(final byte value) throws Throwable {
        return _stdc_leading_ones_uc(value);
    }

    private static int _stdc_leading_ones_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_leading_ones_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned short} value, starting from the most significant
     * bit, using C's {@code stdc_leading_ones_us} (C23 §7.18.4).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 16}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_ones_us(final short value) throws Throwable {
        return _stdc_leading_ones_us(value);
    }

    private static int _stdc_leading_ones_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_leading_ones_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned int} value, starting from the most significant
     * bit, using C's {@code stdc_leading_ones_ui} (C23 §7.18.4).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 32}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_ones_ui(final int value) throws Throwable {
        return _stdc_leading_ones_ui(value);
    }

    private static int _stdc_leading_ones_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_leading_ones_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned long int} value, starting from the most
     * significant bit, using C's {@code stdc_leading_ones_ul} (C23 §7.18.4).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the most significant bit; the width of
     *         {@code unsigned long} ({@code 64} on LP64) if all bits of {@code value} are 1.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_leading_ones_ul(final long value) throws Throwable {
        return _stdc_leading_ones_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_leading_ones_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_leading_ones_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned long long int} value, starting from the most
     * significant bit, using C's {@code stdc_leading_ones_ull} (C23 §7.18.4).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the most significant bit; the width
     *         ({@code 64}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_leading_ones_ull(final long value) throws Throwable {
        return _stdc_leading_ones_ull(value);
    }

    // -------------------------------------------------------------------------------------------------- trailing_zeros

    private static int _stdc_trailing_zeros_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_trailing_zeros_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned char} value, starting from the least significant
     * bit, using C's {@code stdc_trailing_zeros_uc} (C23 §7.18.5).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 8}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_zeros_uc(final byte value) throws Throwable {
        return _stdc_trailing_zeros_uc(value);
    }

    private static int _stdc_trailing_zeros_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_trailing_zeros_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned short} value, starting from the least significant
     * bit, using C's {@code stdc_trailing_zeros_us} (C23 §7.18.5).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 16}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_zeros_us(final short value) throws Throwable {
        return _stdc_trailing_zeros_us(value);
    }

    private static int _stdc_trailing_zeros_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_trailing_zeros_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned int} value, starting from the least significant
     * bit, using C's {@code stdc_trailing_zeros_ui} (C23 §7.18.5).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 32}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_zeros_ui(final int value) throws Throwable {
        return _stdc_trailing_zeros_ui(value);
    }

    private static int _stdc_trailing_zeros_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_trailing_zeros_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned long int} value, starting from the least
     * significant bit, using C's {@code stdc_trailing_zeros_ul} (C23 §7.18.5).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the least significant bit; the width of
     *         {@code unsigned long} ({@code 64} on LP64) if {@code value} is 0.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_trailing_zeros_ul(final long value) throws Throwable {
        return _stdc_trailing_zeros_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_trailing_zeros_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_trailing_zeros_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 0 bits in the specified {@code unsigned long long int} value, starting from the least
     * significant bit, using C's {@code stdc_trailing_zeros_ull} (C23 §7.18.5).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the number of consecutive 0 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 64}) if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_zeros_ull(final long value) throws Throwable {
        return _stdc_trailing_zeros_ull(value);
    }

    // --------------------------------------------------------------------------------------------------- trailing_ones

    private static int _stdc_trailing_ones_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_trailing_ones_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned char} value, starting from the least significant
     * bit, using C's {@code stdc_trailing_ones_uc} (C23 §7.18.6).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 8}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_ones_uc(final byte value) throws Throwable {
        return _stdc_trailing_ones_uc(value);
    }

    private static int _stdc_trailing_ones_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_trailing_ones_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned short} value, starting from the least significant
     * bit, using C's {@code stdc_trailing_ones_us} (C23 §7.18.6).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 16}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_ones_us(final short value) throws Throwable {
        return _stdc_trailing_ones_us(value);
    }

    private static int _stdc_trailing_ones_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_trailing_ones_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned int} value, starting from the least significant
     * bit, using C's {@code stdc_trailing_ones_ui} (C23 §7.18.6).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 32}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_ones_ui(final int value) throws Throwable {
        return _stdc_trailing_ones_ui(value);
    }

    private static int _stdc_trailing_ones_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_trailing_ones_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned long int} value, starting from the least
     * significant bit, using C's {@code stdc_trailing_ones_ul} (C23 §7.18.6).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the least significant bit; the width of
     *         {@code unsigned long} ({@code 64} on LP64) if all bits of {@code value} are 1.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_trailing_ones_ul(final long value) throws Throwable {
        return _stdc_trailing_ones_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_trailing_ones_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_trailing_ones_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the consecutive 1 bits in the specified {@code unsigned long long int} value, starting from the least
     * significant bit, using C's {@code stdc_trailing_ones_ull} (C23 §7.18.6).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the number of consecutive 1 bits in {@code value}, starting from the least significant bit; the width
     *         ({@code 64}) if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_trailing_ones_ull(final long value) throws Throwable {
        return _stdc_trailing_ones_ull(value);
    }

    // ---------------------------------------------------------------------------------------------- first_leading_zero

    private static int _stdc_first_leading_zero_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_zero_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned char} value, from the most significant bit, using C's
     * {@code stdc_first_leading_zero_uc} (C23 §7.18.7).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_zero_uc(final byte value) throws Throwable {
        return _stdc_first_leading_zero_uc(value);
    }

    private static int _stdc_first_leading_zero_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_zero_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned short} value, from the most significant bit, using C's
     * {@code stdc_first_leading_zero_us} (C23 §7.18.7).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_zero_us(final short value) throws Throwable {
        return _stdc_first_leading_zero_us(value);
    }

    private static int _stdc_first_leading_zero_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_zero_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned int} value, from the most significant bit, using C's
     * {@code stdc_first_leading_zero_ui} (C23 §7.18.7).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_zero_ui(final int value) throws Throwable {
        return _stdc_first_leading_zero_ui(value);
    }

    private static int _stdc_first_leading_zero_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_zero_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned long int} value, from the most significant bit, using C's
     * {@code stdc_first_leading_zero_ul} (C23 §7.18.7).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_first_leading_zero_ul(final long value) throws Throwable {
        return _stdc_first_leading_zero_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_first_leading_zero_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_zero_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned long long int} value, from the most significant bit, using
     * C's {@code stdc_first_leading_zero_ull} (C23 §7.18.7).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_zero_ull(final long value) throws Throwable {
        return _stdc_first_leading_zero_ull(value);
    }

    // ----------------------------------------------------------------------------------------------- first_leading_one

    private static int _stdc_first_leading_one_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_one_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned char} value, from the most significant bit, using C's
     * {@code stdc_first_leading_one_uc} (C23 §7.18.8).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_one_uc(final byte value) throws Throwable {
        return _stdc_first_leading_one_uc(value);
    }

    private static int _stdc_first_leading_one_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_one_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned short} value, from the most significant bit, using C's
     * {@code stdc_first_leading_one_us} (C23 §7.18.8).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_one_us(final short value) throws Throwable {
        return _stdc_first_leading_one_us(value);
    }

    private static int _stdc_first_leading_one_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_one_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned int} value, from the most significant bit, using C's
     * {@code stdc_first_leading_one_ui} (C23 §7.18.8).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_one_ui(final int value) throws Throwable {
        return _stdc_first_leading_one_ui(value);
    }

    private static int _stdc_first_leading_one_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_one_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned long int} value, from the most significant bit, using C's
     * {@code stdc_first_leading_one_ul} (C23 §7.18.8).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_first_leading_one_ul(final long value) throws Throwable {
        return _stdc_first_leading_one_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_first_leading_one_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_leading_one_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned long long int} value, from the most significant bit, using
     * C's {@code stdc_first_leading_one_ull} (C23 §7.18.8).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the most significant index (counting from {@code 0}, the most significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_leading_one_ull(final long value) throws Throwable {
        return _stdc_first_leading_one_ull(value);
    }

    // --------------------------------------------------------------------------------------------- first_trailing_zero

    private static int _stdc_first_trailing_zero_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_zero_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned char} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_zero_uc} (C23 §7.18.9).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_zero_uc(final byte value) throws Throwable {
        return _stdc_first_trailing_zero_uc(value);
    }

    private static int _stdc_first_trailing_zero_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_zero_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned short} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_zero_us} (C23 §7.18.9).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_zero_us(final short value) throws Throwable {
        return _stdc_first_trailing_zero_us(value);
    }

    private static int _stdc_first_trailing_zero_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_zero_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned int} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_zero_ui} (C23 §7.18.9).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_zero_ui(final int value) throws Throwable {
        return _stdc_first_trailing_zero_ui(value);
    }

    private static int _stdc_first_trailing_zero_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_zero_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned long int} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_zero_ul} (C23 §7.18.9).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_first_trailing_zero_ul(final long value) throws Throwable {
        return _stdc_first_trailing_zero_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_first_trailing_zero_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_zero_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 0 bit in the specified {@code unsigned long long int} value, from the least significant bit,
     * using C's {@code stdc_first_trailing_zero_ull} (C23 §7.18.9).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 0 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if all bits of {@code value} are 1.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_zero_ull(final long value) throws Throwable {
        return _stdc_first_trailing_zero_ull(value);
    }

    // ---------------------------------------------------------------------------------------------- first_trailing_one

    private static int _stdc_first_trailing_one_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_one_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned char} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_one_uc} (C23 §7.18.10).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_one_uc(final byte value) throws Throwable {
        return _stdc_first_trailing_one_uc(value);
    }

    private static int _stdc_first_trailing_one_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_one_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned short} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_one_us} (C23 §7.18.10).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_one_us(final short value) throws Throwable {
        return _stdc_first_trailing_one_us(value);
    }

    private static int _stdc_first_trailing_one_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_one_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned int} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_one_ui} (C23 §7.18.10).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_one_ui(final int value) throws Throwable {
        return _stdc_first_trailing_one_ui(value);
    }

    private static int _stdc_first_trailing_one_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_one_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned long int} value, from the least significant bit, using C's
     * {@code stdc_first_trailing_one_ul} (C23 §7.18.10).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_first_trailing_one_ul(final long value) throws Throwable {
        return _stdc_first_trailing_one_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_first_trailing_one_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_first_trailing_one_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Finds the first 1 bit in the specified {@code unsigned long long int} value, from the least significant bit,
     * using C's {@code stdc_first_trailing_one_ull} (C23 §7.18.10).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the least significant index (counting from {@code 0}, the least significant bit) of the first 1 bit in
     *         {@code value}, plus 1; or {@code 0} if there is none, i.e. if {@code value} is 0.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_first_trailing_one_ull(final long value) throws Throwable {
        return _stdc_first_trailing_one_ull(value);
    }

    // ----------------------------------------------------------------------------------------------------- count_zeros

    private static int _stdc_count_zeros_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_count_zeros_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 0 bits in the specified {@code unsigned char} value, using C's {@code stdc_count_zeros_uc} (C23
     * §7.18.11).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the total number of 0 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_zeros_uc(final byte value) throws Throwable {
        return _stdc_count_zeros_uc(value);
    }

    private static int _stdc_count_zeros_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_count_zeros_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 0 bits in the specified {@code unsigned short} value, using C's {@code stdc_count_zeros_us} (C23
     * §7.18.11).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the total number of 0 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_zeros_us(final short value) throws Throwable {
        return _stdc_count_zeros_us(value);
    }

    private static int _stdc_count_zeros_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_count_zeros_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 0 bits in the specified {@code unsigned int} value, using C's {@code stdc_count_zeros_ui} (C23
     * §7.18.11).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the total number of 0 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_zeros_ui(final int value) throws Throwable {
        return _stdc_count_zeros_ui(value);
    }

    private static int _stdc_count_zeros_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_count_zeros_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 0 bits in the specified {@code unsigned long int} value, using C's {@code stdc_count_zeros_ul} (C23
     * §7.18.11).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the total number of 0 bits in {@code value}.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_count_zeros_ul(final long value) throws Throwable {
        return _stdc_count_zeros_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_count_zeros_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_count_zeros_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 0 bits in the specified {@code unsigned long long int} value, using C's {@code stdc_count_zeros_ull}
     * (C23 §7.18.11).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the total number of 0 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_zeros_ull(final long value) throws Throwable {
        return _stdc_count_zeros_ull(value);
    }

    // ------------------------------------------------------------------------------------------------------ count_ones

    private static int _stdc_count_ones_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_count_ones_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 1 bits in the specified {@code unsigned char} value, using C's {@code stdc_count_ones_uc} (C23
     * §7.18.12).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the total number of 1 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_ones_uc(final byte value) throws Throwable {
        return _stdc_count_ones_uc(value);
    }

    private static int _stdc_count_ones_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_count_ones_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 1 bits in the specified {@code unsigned short} value, using C's {@code stdc_count_ones_us} (C23
     * §7.18.12).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the total number of 1 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_ones_us(final short value) throws Throwable {
        return _stdc_count_ones_us(value);
    }

    private static int _stdc_count_ones_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_count_ones_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 1 bits in the specified {@code unsigned int} value, using C's {@code stdc_count_ones_ui} (C23
     * §7.18.12).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the total number of 1 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_ones_ui(final int value) throws Throwable {
        return _stdc_count_ones_ui(value);
    }

    private static int _stdc_count_ones_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_count_ones_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 1 bits in the specified {@code unsigned long int} value, using C's {@code stdc_count_ones_ul} (C23
     * §7.18.12).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the total number of 1 bits in {@code value}.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_count_ones_ul(final long value) throws Throwable {
        return _stdc_count_ones_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_count_ones_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_count_ones_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Counts the 1 bits in the specified {@code unsigned long long int} value, using C's {@code stdc_count_ones_ull}
     * (C23 §7.18.12).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the total number of 1 bits in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_count_ones_ull(final long value) throws Throwable {
        return _stdc_count_ones_ull(value);
    }

    // -------------------------------------------------------------------------------------------------- has_single_bit

    private static boolean _stdc_has_single_bit_uc(final byte value) throws Throwable {
        final boolean result = (boolean) _F_stdc_has_single_bit_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Tests whether the specified {@code unsigned char} value has a single 1 bit, i.e. whether it is a power of 2,
     * using C's {@code stdc_has_single_bit_uc} (C23 §7.18.13).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return {@code true} if, and only if, there is a single 1 bit in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static boolean stdc_has_single_bit_uc(final byte value) throws Throwable {
        return _stdc_has_single_bit_uc(value);
    }

    private static boolean _stdc_has_single_bit_us(final short value) throws Throwable {
        final boolean result = (boolean) _F_stdc_has_single_bit_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Tests whether the specified {@code unsigned short} value has a single 1 bit, i.e. whether it is a power of 2,
     * using C's {@code stdc_has_single_bit_us} (C23 §7.18.13).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return {@code true} if, and only if, there is a single 1 bit in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static boolean stdc_has_single_bit_us(final short value) throws Throwable {
        return _stdc_has_single_bit_us(value);
    }

    private static boolean _stdc_has_single_bit_ui(final int value) throws Throwable {
        final boolean result = (boolean) _F_stdc_has_single_bit_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Tests whether the specified {@code unsigned int} value has a single 1 bit, i.e. whether it is a power of 2, using
     * C's {@code stdc_has_single_bit_ui} (C23 §7.18.13).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return {@code true} if, and only if, there is a single 1 bit in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static boolean stdc_has_single_bit_ui(final int value) throws Throwable {
        return _stdc_has_single_bit_ui(value);
    }

    private static boolean _stdc_has_single_bit_ul(final long value) throws Throwable {
        final boolean result = (boolean) _F_stdc_has_single_bit_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Tests whether the specified {@code unsigned long int} value has a single 1 bit, i.e. whether it is a power of 2,
     * using C's {@code stdc_has_single_bit_ul} (C23 §7.18.13).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return {@code true} if, and only if, there is a single 1 bit in {@code value}.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static boolean stdc_has_single_bit_ul(final long value) throws Throwable {
        return _stdc_has_single_bit_ul(requireValidUnsignedLong(value));
    }

    private static boolean _stdc_has_single_bit_ull(final long value) throws Throwable {
        final boolean result = (boolean) _F_stdc_has_single_bit_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Tests whether the specified {@code unsigned long long int} value has a single 1 bit, i.e. whether it is a power
     * of 2, using C's {@code stdc_has_single_bit_ull} (C23 §7.18.13).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return {@code true} if, and only if, there is a single 1 bit in {@code value}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static boolean stdc_has_single_bit_ull(final long value) throws Throwable {
        return _stdc_has_single_bit_ull(value);
    }

    // ------------------------------------------------------------------------------------------------------- bit_width

    private static int _stdc_bit_width_uc(final byte value) throws Throwable {
        final int result = (int) _F_stdc_bit_width_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest number of bits needed to store the specified {@code unsigned char} value, using C's
     * {@code stdc_bit_width_uc} (C23 §7.18.14).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return {@code 0} if {@code value} is 0; {@code 1 + floor(log2(value))} otherwise.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_bit_width_uc(final byte value) throws Throwable {
        return _stdc_bit_width_uc(value);
    }

    private static int _stdc_bit_width_us(final short value) throws Throwable {
        final int result = (int) _F_stdc_bit_width_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest number of bits needed to store the specified {@code unsigned short} value, using C's
     * {@code stdc_bit_width_us} (C23 §7.18.14).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return {@code 0} if {@code value} is 0; {@code 1 + floor(log2(value))} otherwise.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_bit_width_us(final short value) throws Throwable {
        return _stdc_bit_width_us(value);
    }

    private static int _stdc_bit_width_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_bit_width_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest number of bits needed to store the specified {@code unsigned int} value, using C's
     * {@code stdc_bit_width_ui} (C23 §7.18.14).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return {@code 0} if {@code value} is 0; {@code 1 + floor(log2(value))} otherwise.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_bit_width_ui(final int value) throws Throwable {
        return _stdc_bit_width_ui(value);
    }

    private static int _stdc_bit_width_ul(final long value) throws Throwable {
        final int result = (int) _F_stdc_bit_width_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest number of bits needed to store the specified {@code unsigned long int} value, using C's
     * {@code stdc_bit_width_ul} (C23 §7.18.14).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return {@code 0} if {@code value} is 0; {@code 1 + floor(log2(value))} otherwise.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static int stdc_bit_width_ul(final long value) throws Throwable {
        return _stdc_bit_width_ul(requireValidUnsignedLong(value));
    }

    private static int _stdc_bit_width_ull(final long value) throws Throwable {
        final int result = (int) _F_stdc_bit_width_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest number of bits needed to store the specified {@code unsigned long long int} value, using
     * C's {@code stdc_bit_width_ull} (C23 §7.18.14).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return {@code 0} if {@code value} is 0; {@code 1 + floor(log2(value))} otherwise.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_bit_width_ull(final long value) throws Throwable {
        return _stdc_bit_width_ull(value);
    }

    // ------------------------------------------------------------------------------------------------------- bit_floor

    private static byte _stdc_bit_floor_uc(final byte value) throws Throwable {
        final byte result = (byte) _F_stdc_bit_floor_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the largest integral power of 2 that is not greater than the specified {@code unsigned char} value,
     * using C's {@code stdc_bit_floor_uc} (C23 §7.18.15).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return {@code 0} if {@code value} is 0; the largest integral power of 2 that is not greater than {@code value}
     *         otherwise; as the bits of an {@code unsigned char}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static byte stdc_bit_floor_uc(final byte value) throws Throwable {
        return _stdc_bit_floor_uc(value);
    }

    private static short _stdc_bit_floor_us(final short value) throws Throwable {
        final short result = (short) _F_stdc_bit_floor_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the largest integral power of 2 that is not greater than the specified {@code unsigned short} value,
     * using C's {@code stdc_bit_floor_us} (C23 §7.18.15).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return {@code 0} if {@code value} is 0; the largest integral power of 2 that is not greater than {@code value}
     *         otherwise; as the bits of an {@code unsigned short}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static short stdc_bit_floor_us(final short value) throws Throwable {
        return _stdc_bit_floor_us(value);
    }

    private static int _stdc_bit_floor_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_bit_floor_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the largest integral power of 2 that is not greater than the specified {@code unsigned int} value, using
     * C's {@code stdc_bit_floor_ui} (C23 §7.18.15).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return {@code 0} if {@code value} is 0; the largest integral power of 2 that is not greater than {@code value}
     *         otherwise; as the bits of an {@code unsigned int}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_bit_floor_ui(final int value) throws Throwable {
        return _stdc_bit_floor_ui(value);
    }

    private static long _stdc_bit_floor_ul(final long value) throws Throwable {
        final long result = (long) _F_stdc_bit_floor_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the largest integral power of 2 that is not greater than the specified {@code unsigned long int} value,
     * using C's {@code stdc_bit_floor_ul} (C23 §7.18.15).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return {@code 0} if {@code value} is 0; the largest integral power of 2 that is not greater than {@code value}
     *         otherwise; as the bits of an {@code unsigned long}, zero-extended if 4 bytes.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static long stdc_bit_floor_ul(final long value) throws Throwable {
        return _stdc_bit_floor_ul(requireValidUnsignedLong(value));
    }

    private static long _stdc_bit_floor_ull(final long value) throws Throwable {
        final long result = (long) _F_stdc_bit_floor_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the largest integral power of 2 that is not greater than the specified {@code unsigned long long int}
     * value, using C's {@code stdc_bit_floor_ull} (C23 §7.18.15).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return {@code 0} if {@code value} is 0; the largest integral power of 2 that is not greater than {@code value}
     *         otherwise; as the bits of an {@code unsigned long long}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static long stdc_bit_floor_ull(final long value) throws Throwable {
        return _stdc_bit_floor_ull(value);
    }

    // -------------------------------------------------------------------------------------------------------- bit_ceil

    private static byte _stdc_bit_ceil_uc(final byte value) throws Throwable {
        final byte result = (byte) _F_stdc_bit_ceil_uc.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest integral power of 2 that is not less than the specified {@code unsigned char} value, using
     * C's {@code stdc_bit_ceil_uc} (C23 §7.18.16).
     *
     * @param value the value, whose bits are those of an {@code unsigned char}; e.g. {@code (byte) 0xFF} for
     *              {@code 255}.
     * @return the smallest integral power of 2 that is not less than {@code value}, e.g. {@code 1} for {@code 0}; or
     *         {@code 0} if such a value is not representable in the return type; as the bits of an
     *         {@code unsigned char}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static byte stdc_bit_ceil_uc(final byte value) throws Throwable {
        return _stdc_bit_ceil_uc(value);
    }

    private static short _stdc_bit_ceil_us(final short value) throws Throwable {
        final short result = (short) _F_stdc_bit_ceil_us.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest integral power of 2 that is not less than the specified {@code unsigned short} value, using
     * C's {@code stdc_bit_ceil_us} (C23 §7.18.16).
     *
     * @param value the value, whose bits are those of an {@code unsigned short}; e.g. {@code (short) 0xFFFF} for
     *              {@code 65535}.
     * @return the smallest integral power of 2 that is not less than {@code value}, e.g. {@code 1} for {@code 0}; or
     *         {@code 0} if such a value is not representable in the return type; as the bits of an
     *         {@code unsigned short}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static short stdc_bit_ceil_us(final short value) throws Throwable {
        return _stdc_bit_ceil_us(value);
    }

    private static int _stdc_bit_ceil_ui(final int value) throws Throwable {
        final int result = (int) _F_stdc_bit_ceil_ui.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest integral power of 2 that is not less than the specified {@code unsigned int} value, using
     * C's {@code stdc_bit_ceil_ui} (C23 §7.18.16).
     *
     * @param value the value, whose bits are those of an {@code unsigned int}; e.g. {@code -1} for {@code UINT_MAX}.
     * @return the smallest integral power of 2 that is not less than {@code value}, e.g. {@code 1} for {@code 0}; or
     *         {@code 0} if such a value is not representable in the return type; as the bits of an
     *         {@code unsigned int}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static int stdc_bit_ceil_ui(final int value) throws Throwable {
        return _stdc_bit_ceil_ui(value);
    }

    private static long _stdc_bit_ceil_ul(final long value) throws Throwable {
        final long result = (long) _F_stdc_bit_ceil_ul.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest integral power of 2 that is not less than the specified {@code unsigned long int} value,
     * using C's {@code stdc_bit_ceil_ul} (C23 §7.18.16).
     *
     * @param value the value, whose bits are those of an {@code unsigned long}; e.g. {@code -1L} for {@code ULONG_MAX}
     *              with an 8-byte {@code long}. With a 4-byte {@code long}, it must be in {@code [0, 0xFFFFFFFFL]}.
     * @return the smallest integral power of 2 that is not less than {@code value}, e.g. {@code 1} for {@code 0}; or
     *         {@code 0} if such a value is not representable in the return type; as the bits of an
     *         {@code unsigned long}, zero-extended if 4 bytes.
     * @throws IllegalArgumentException if {@code long} is 4 bytes, and {@code value} is not in
     *                                  {@code [0, 0xFFFFFFFFL]}.
     * @throws Throwable                if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the
     *                                  C library lacks the function.
     */
    public static long stdc_bit_ceil_ul(final long value) throws Throwable {
        return _stdc_bit_ceil_ul(requireValidUnsignedLong(value));
    }

    private static long _stdc_bit_ceil_ull(final long value) throws Throwable {
        final long result = (long) _F_stdc_bit_ceil_ull.HANDLE.invokeExact(value);
        return result;
    }

    /**
     * Computes the smallest integral power of 2 that is not less than the specified {@code unsigned long long int}
     * value, using C's {@code stdc_bit_ceil_ull} (C23 §7.18.16).
     *
     * @param value the value, whose bits are those of an {@code unsigned long long}; e.g. {@code -1L} for
     *              {@code ULLONG_MAX}.
     * @return the smallest integral power of 2 that is not less than {@code value}, e.g. {@code 1} for {@code 0}; or
     *         {@code 0} if such a value is not representable in the return type; as the bits of an
     *         {@code unsigned long long}.
     * @throws Throwable if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C library lacks the
     *                   function.
     */
    public static long stdc_bit_ceil_ull(final long value) throws Throwable {
        return _stdc_bit_ceil_ull(value);
    }

    private Stdbit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
