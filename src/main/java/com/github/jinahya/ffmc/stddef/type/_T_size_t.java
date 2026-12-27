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
        if (BYTES < 1 || BYTES > Long.BYTES) {
            throw new ExceptionInInitializerError("unsupported size of size_t: " + BYTES);
        }
        MAX = -1L >>> (Long.SIZE - BYTES * Byte.SIZE);
    }

    private _T_size_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
