package com.github.jinahya.ffmc.uchar.type;

import com.github.jinahya.ffmc.uchar.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

/**
 * {@code mbstate_t}, from {@code <uchar.h>}.
 */
public final class _T_mbstate_t {

    /**
     * Returns the layout of {@code mbstate_t}; an opaque type of a conversion state.
     * <p>
     * Allocate one with this layout, e.g. {@code arena.allocate(_T_mbstate_t.layout())}, which zero-fills it; a
     * zero-filled {@code mbstate_t} is in the initial conversion state.
     *
     * @return the layout of {@code mbstate_t}; {@code 8} bytes, aligned to {@code 4}, on glibc and musl; {@code 128}
     *         bytes, aligned to {@code 8}, on macOS.
     * @throws UnsupportedOperationException if {@code mbstate_t} is not known for the current platform; see
     *                                       {@code Libc}.
     */
    public static MemoryLayout layout() {
        final var values = _Values.require("mbstate_t");
        return MemoryLayout.sequenceLayout(values.mbstateTBytes, ValueLayout.JAVA_BYTE)
                .withByteAlignment(values.mbstateTAlignment)
                .withName("mbstate_t");
    }

    private _T_mbstate_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
