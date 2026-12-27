package com.github.jinahya.ffmc.stddef.type;

import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;

/**
 * {@code size_t}; a typedef name for the unsigned integer type of the result of {@code sizeof}.
 */
public final class _T_size_t {

    /**
     * The layout of {@code size_t}, taken from the native linker's canonical layouts rather than assumed.
     */
    public static final ValueLayout LAYOUT;

    /**
     * The size of {@code size_t}, in bytes; e.g. {@code 8} on 64-bit platforms.
     */
    public static final int BYTES;

    /**
     * The maximum value of {@code size_t} ({@code SIZE_MAX}), as an unsigned {@code long}.
     */
    public static final long MAX;

    static {
        final var layout = Linker.nativeLinker().canonicalLayouts().get("size_t");
        if (!(layout instanceof ValueLayout valueLayout)) {
            throw new ExceptionInInitializerError("no canonical layout for size_t: " + layout);
        }
        LAYOUT = valueLayout;
        BYTES = Math.toIntExact(LAYOUT.byteSize());
        if (BYTES != Integer.BYTES && BYTES != Long.BYTES) {
            // the handles of the functions taking or returning size_t adapt only an int or a long carrier
            throw new ExceptionInInitializerError("unsupported size of size_t: " + BYTES);
        }
        MAX = -1L >>> (Long.SIZE - BYTES * Byte.SIZE);
    }

    /**
     * Checks that the specified value is a valid {@code size_t} as a Java size; i.e. not negative, and not greater than
     * {@link #MAX}.
     * <p>
     * Negative values are rejected on every platform, even though, as unsigned values, they would fit in an 8-byte
     * {@code size_t}; so the same value is accepted, or rejected, regardless of the size of {@code size_t}. The valid
     * range is {@code 0} to {@code min(SIZE_MAX, Long.MAX_VALUE)}.
     *
     * @param value the value to check.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code value} is negative, or greater than {@link #MAX}.
     */
    public static long require_valid_size_t(final long value) {
        if (value < 0L) {
            throw new IllegalArgumentException("value(" + value + ") is negative");
        }
        if (Long.compareUnsigned(value, MAX) > 0) {
            throw new IllegalArgumentException(
                    "value(" + value + ") > SIZE_MAX(" + Long.toUnsignedString(MAX) + ")"
            );
        }
        return value;
    }

    private _T_size_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
