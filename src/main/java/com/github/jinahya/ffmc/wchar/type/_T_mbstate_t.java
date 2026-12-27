package com.github.jinahya.ffmc.wchar.type;

import com.github.jinahya.ffmc.wchar.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

/**
 * {@code mbstate_t}, from {@code <wchar.h>}.
 */
public final class _T_mbstate_t {

    /**
     * Returns the layout of {@code mbstate_t}; the conversion state of the restartable conversion functions.
     * <p>
     * {@code mbstate_t} is opaque; a zero-valued one describes the initial conversion state. Allocate one with this
     * layout, e.g. {@code arena.allocate(_T_mbstate_t.layout())}, which zeroes it. The size and alignment were measured per
     * C library; see the class description of {@code _Values} in the sources.
     *
     * @return the layout of {@code mbstate_t}; {@code 8} bytes aligned to {@code 4} on glibc and musl, {@code 128}
     *         bytes aligned to {@code 8} on macOS.
     * @throws UnsupportedOperationException if the size is not known for the current platform.
     */
    public static MemoryLayout layout() {
        final var values = _Values.require("mbstate_t");
        return MemoryLayout.sequenceLayout(values.mbstateT, ValueLayout.JAVA_BYTE)
                .withByteAlignment(values.mbstateTAlignment)
                .withName("mbstate_t");
    }

    private _T_mbstate_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
