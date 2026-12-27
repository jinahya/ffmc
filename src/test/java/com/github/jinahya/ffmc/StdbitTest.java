package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.stdbit.macro._M___STDC_ENDIAN_BIG__;
import com.github.jinahya.ffmc.stdbit.macro._M___STDC_ENDIAN_LITTLE__;
import com.github.jinahya.ffmc.stdbit.macro._M___STDC_ENDIAN_NATIVE__;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import java.util.function.LongBinaryOperator;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link Stdbit}; each function against a Java model of C23 §7.18, on edge and random values.
 * <p>
 * The functions are in glibc 2.39 and later only; elsewhere, the tests of them are skipped.
 */
class StdbitTest {

    /**
     * A variant of the functions, per unsigned type.
     *
     * @param suffix  the suffix of the functions; e.g. {@code "uc"}.
     * @param carrier the Java type of the argument.
     * @param width   the width of the C type, in bits.
     */
    record Type(String suffix, Class<?> carrier, int width) {

        long mask() {
            return width == Long.SIZE ? -1L : (1L << width) - 1;
        }

        /**
         * Converts the specified bits to the Java carrier.
         */
        Object box(final long value) {
            if (carrier == byte.class) {
                return (byte) value;
            }
            if (carrier == short.class) {
                return (short) value;
            }
            if (carrier == int.class) {
                return (int) value;
            }
            return value;
        }

        /**
         * Converts the specified carrier value to its unsigned bits, as a {@code long}.
         */
        long unbox(final Object value) {
            return switch (value) {
                case Byte b -> b & 0xFFL;
                case Short s -> s & 0xFFFFL;
                case Integer i -> i & 0xFFFFFFFFL;
                case Long l -> l & mask();
                case Boolean b -> b ? 1L : 0L;
                default -> throw new AssertionError(value);
            };
        }
    }

    static final List<Type> TYPES = List.of(
            new Type("uc", byte.class, Byte.SIZE),
            new Type("us", short.class, Short.SIZE),
            new Type("ui", int.class, Integer.SIZE),
            new Type("ul", long.class, (int) Handles.C_LONG.byteSize() * Byte.SIZE),
            new Type("ull", long.class, (int) Handles.C_LONG_LONG.byteSize() * Byte.SIZE)
    );

    // ------------------------------------------------------------------------------------------------------ the model

    // each takes (value, width), the value being masked to the width

    private static long leadingZeros(final long v, final long w) {
        return Long.numberOfLeadingZeros(v) - (Long.SIZE - w);
    }

    private static long trailingZeros(final long v, final long w) {
        return Math.min(Long.numberOfTrailingZeros(v), w);
    }

    private static long not(final long v, final long w) {
        return ~v & (w == Long.SIZE ? -1L : (1L << w) - 1);
    }

    private static long bitWidth(final long v, final long w) {
        return w - leadingZeros(v, w);
    }

    /**
     * A function family.
     *
     * @param name     the name, without the suffix.
     * @param result   the Java type of the result; {@code null} for the type of the argument.
     * @param expected the model.
     */
    record Family(String name, Class<?> result, LongBinaryOperator expected) {
    }

    static final List<Family> FAMILIES = List.of(
            new Family("stdc_leading_zeros", int.class, StdbitTest::leadingZeros),
            new Family("stdc_leading_ones", int.class, (v, w) -> leadingZeros(not(v, w), w)),
            new Family("stdc_trailing_zeros", int.class, StdbitTest::trailingZeros),
            new Family("stdc_trailing_ones", int.class, (v, w) -> trailingZeros(not(v, w), w)),
            new Family("stdc_first_leading_zero", int.class,
                       (v, w) -> not(v, w) == 0 ? 0 : leadingZeros(not(v, w), w) + 1),
            new Family("stdc_first_leading_one", int.class, (v, w) -> v == 0 ? 0 : leadingZeros(v, w) + 1),
            new Family("stdc_first_trailing_zero", int.class,
                       (v, w) -> not(v, w) == 0 ? 0 : trailingZeros(not(v, w), w) + 1),
            new Family("stdc_first_trailing_one", int.class, (v, w) -> v == 0 ? 0 : trailingZeros(v, w) + 1),
            new Family("stdc_count_zeros", int.class, (v, w) -> w - Long.bitCount(v)),
            new Family("stdc_count_ones", int.class, (v, w) -> Long.bitCount(v)),
            new Family("stdc_has_single_bit", boolean.class, (v, w) -> Long.bitCount(v) == 1 ? 1 : 0),
            new Family("stdc_bit_width", int.class, StdbitTest::bitWidth),
            new Family("stdc_bit_floor", null, (v, w) -> Long.highestOneBit(v)),
            // C23 §7.18.16: 0 if the smallest power of 2 not less than value is not representable
            new Family("stdc_bit_ceil", null, (v, w) -> {
                if (v <= 1 && v >= 0) {
                    return 1;
                }
                final long width = bitWidth(v - 1, w);
                return width >= w ? 0 : 1L << width;
            })
    );

    /**
     * A function to test.
     */
    record Function(Family family, Type type) {

        String name() {
            return family.name() + "_" + type.suffix();
        }

        @Override
        public String toString() {
            return name();
        }
    }

    static Stream<Function> functions() {
        return FAMILIES.stream().flatMap(f -> TYPES.stream().map(t -> new Function(f, t)));
    }

    /**
     * Returns edge values (0, 1, all ones, each power of 2 and its neighbours, alternating bits) and random values
     * for the specified type.
     */
    private static TreeSet<Long> values(final Type type) {
        final var mask = type.mask();
        final var values = new TreeSet<Long>();
        values.add(0L);
        values.add(mask);
        values.add(mask >>> 1);
        values.add(0x5555555555555555L & mask);
        values.add(0xAAAAAAAAAAAAAAAAL & mask);
        for (int i = 0; i < type.width(); i++) {
            final long p = 1L << i;
            values.add(p);
            values.add((p - 1) & mask);
            values.add((p + 1) & mask);
            values.add(~p & mask);
        }
        final var random = new Random(type.width());
        for (int i = 0; i < 256; i++) {
            values.add(random.nextLong() & mask);
        }
        return values;
    }

    @ParameterizedTest
    @MethodSource("functions")
    void matchesModel(final Function function) throws Throwable {
        Assumptions.assumeTrue(Handles.available(function.name()));
        final var type = function.type();
        final var result = function.family().result() == null ? type.carrier() : function.family().result();
        final MethodHandle handle = MethodHandles.lookup().findStatic(
                Stdbit.class, function.name(), MethodType.methodType(result, type.carrier()));
        for (final long value : values(type)) {
            final var expected = function.family().expected().applyAsLong(value, type.width());
            final var actual = type.unbox(handle.invoke(type.box(value)));
            assertEquals(expected, actual,
                         () -> function.name() + "(0x" + Long.toHexString(value) + ")");
        }
    }

    @ParameterizedTest
    @MethodSource("functions")
    void throwsIfMissing(final Function function) throws Throwable {
        Assumptions.assumeFalse(Handles.available(function.name()));
        final var type = function.type();
        final var result = function.family().result() == null ? type.carrier() : function.family().result();
        final MethodHandle handle = MethodHandles.lookup().findStatic(
                Stdbit.class, function.name(), MethodType.methodType(result, type.carrier()));
        assertThrows(UnsatisfiedLinkError.class, () -> handle.invoke(type.box(1L)));
    }

    // ------------------------------------------------------------------------------------------------------- examples

    @Test
    void examples() throws Throwable {
        Assumptions.assumeTrue(Handles.available("stdc_bit_ceil_ui"));
        assertEquals(8, Stdbit.stdc_leading_zeros_uc((byte) 0));
        assertEquals(0, Stdbit.stdc_leading_zeros_uc((byte) 0x80));
        assertEquals(8, Stdbit.stdc_leading_ones_uc((byte) 0xFF));
        assertEquals(16, Stdbit.stdc_count_ones_us((short) 0xFFFF));
        assertEquals(Integer.numberOfLeadingZeros(1), Stdbit.stdc_leading_zeros_ui(1));
        assertEquals(Long.bitCount(-1L), Stdbit.stdc_count_ones_ull(-1L));
        assertEquals(0, Stdbit.stdc_first_leading_one_ull(0L));
        assertEquals(64, Stdbit.stdc_first_trailing_one_ull(Long.MIN_VALUE));
        assertEquals(1, Stdbit.stdc_bit_ceil_ui(0));
        assertEquals(Integer.MIN_VALUE, Stdbit.stdc_bit_ceil_ui(0x40000001));
        assertEquals(0, Stdbit.stdc_bit_ceil_ui(0x80000001)); // not representable
        assertEquals((byte) 0, Stdbit.stdc_bit_ceil_uc((byte) 0x81));
        assertEquals((short) 0x8000, Stdbit.stdc_bit_floor_us((short) 0xFFFF));
        assertEquals(Long.highestOneBit(-1L), Stdbit.stdc_bit_floor_ull(-1L));
        assertEquals(0L, Stdbit.stdc_bit_floor_ull(0L));
        assertEquals(true, Stdbit.stdc_has_single_bit_uc((byte) 0x80));
        assertEquals(false, Stdbit.stdc_has_single_bit_uc((byte) 0));
        assertEquals(0, Stdbit.stdc_bit_width_ui(0));
        assertEquals(32, Stdbit.stdc_bit_width_ui(-1));
    }

    // --------------------------------------------------------------------------------------------------------- checks

    @Test
    void requireValidUnsignedLongChecksWidth() {
        assertEquals(0L, Stdbit.requireValidUnsignedLong(0L));
        assertEquals(0xFFFFFFFFL, Stdbit.requireValidUnsignedLong(0xFFFFFFFFL));
        if (Handles.C_LONG.byteSize() == Long.BYTES) {
            assertDoesNotThrow(() -> Stdbit.requireValidUnsignedLong(-1L));
            assertDoesNotThrow(() -> Stdbit.requireValidUnsignedLong(0x100000000L));
        } else {
            assertThrows(IllegalArgumentException.class, () -> Stdbit.requireValidUnsignedLong(-1L));
            assertThrows(IllegalArgumentException.class, () -> Stdbit.requireValidUnsignedLong(0x100000000L));
            assertThrows(IllegalArgumentException.class, () -> Stdbit.stdc_count_ones_ul(-1L));
        }
    }

    // --------------------------------------------------------------------------------------------------------- macros

    @Test
    void macrosOnGlibc() {
        Assumptions.assumeTrue(Libc.CURRENT.orElse(null) == Libc.GLIBC);
        assertEquals(1234, _M___STDC_ENDIAN_LITTLE__.value());
        assertEquals(4321, _M___STDC_ENDIAN_BIG__.value());
        assertEquals(ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
                     ? _M___STDC_ENDIAN_LITTLE__.value()
                     : _M___STDC_ENDIAN_BIG__.value(),
                     _M___STDC_ENDIAN_NATIVE__.value());
    }

    @Test
    void macrosElsewhere() {
        Assumptions.assumeTrue(Libc.CURRENT.orElse(null) != Libc.GLIBC);
        assertThrows(UnsupportedOperationException.class, _M___STDC_ENDIAN_LITTLE__::value);
        assertThrows(UnsupportedOperationException.class, _M___STDC_ENDIAN_BIG__::value);
        assertThrows(UnsupportedOperationException.class, _M___STDC_ENDIAN_NATIVE__::value);
    }
}
