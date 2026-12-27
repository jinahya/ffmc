package com.github.jinahya.ffmc.stddef;

import com.github.jinahya.ffmc.stddef.type._T_size_t;

import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;

/**
 * Types from {@code <stddef.h>}.
 */
public final class Stddef {

    /**
     * The size of {@code size_t}, in bytes; e.g. {@code 8} on 64-bit platforms. The same as the
     * {@link ValueLayout#byteSize() byteSize()} of {@link #size_t()}.
     */
    public static final int BYTES_SIZE_T = _T_size_t.BYTES;

    /**
     * The maximum value of {@code size_t} ({@code SIZE_MAX}), as an unsigned {@code long}; i.e. {@code -1L} (all bits
     * set) for an 8-byte {@code size_t}, and {@code 0xFFFFFFFFL} for a 4-byte one. Compare with
     * {@link Long#compareUnsigned(long, long)}, not with {@code <} or {@code >}.
     */
    public static final long MAX_SIZE_T = _T_size_t.MAX;

    /**
     * Returns the layout of {@code size_t}; the unsigned integer type of the result of {@code sizeof}.
     * <p>
     * The layout is the native linker's canonical layout for {@code size_t}; e.g. {@link ValueLayout#JAVA_LONG} on
     * 64-bit platforms. Note that Java has no unsigned types, so values above {@link Long#MAX_VALUE} (or
     * {@link Integer#MAX_VALUE}, with a 32-bit {@code size_t}) appear negative.
     *
     * @return the layout of {@code size_t}.
     * @see Linker#canonicalLayouts()
     */
    public static ValueLayout size_t() {
        return _T_size_t.LAYOUT;
    }

    /**
     * Checks that the specified value is a valid {@code size_t} as a Java size; i.e. not negative, and not greater than
     * {@link #MAX_SIZE_T}.
     * <p>
     * Negative values are rejected on every platform, even though, as unsigned values, they would fit in an 8-byte
     * {@code size_t}; so the same value is accepted, or rejected, regardless of the size of {@code size_t}. The valid
     * range is {@code 0} to {@code min(SIZE_MAX, Long.MAX_VALUE)}.
     *
     * @param value the value to check.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code value} is negative, or greater than {@link #MAX_SIZE_T}.
     */
    public static long requireValidSize_t(final long value) {
        if (value < 0L) {
            throw new IllegalArgumentException("value(" + value + ") is negative");
        }
        if (Long.compareUnsigned(value, MAX_SIZE_T) > 0) {
            throw new IllegalArgumentException(
                    "value(" + value + ") > SIZE_MAX(" + Long.toUnsignedString(MAX_SIZE_T) + ")");
        }
        return value;
    }

    private Stddef() {
        throw new AssertionError("instantiation is not allowed");
    }
}
