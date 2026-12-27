package com.github.jinahya.ffmc.fenv.type;

import com.github.jinahya.ffmc.fenv.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.MemorySegment;
import com.github.jinahya.ffmc.Fenv;

/**
 * {@code fexcept_t}, from {@code <fenv.h>}.
 */
public final class _T_fexcept_t {

    /**
     * Returns the layout of {@code fexcept_t}; the floating-point status flags collectively.
     * <p>
     * {@code fexcept_t} is opaque; allocate one with this layout, and fill it with
     * {@link Fenv#fegetexceptflag(MemorySegment, int) fegetexceptflag}.
     *
     * @return the layout of {@code fexcept_t}; on aarch64, 4 bytes on glibc and musl, 2 on macOS; on x86_64, 2 bytes
     *         on glibc and musl; aligned to its size.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout layout() {
        final var values = _Values.require("fexcept_t");
        return opaque("fexcept_t", values.fexceptSize, values.fexceptAlignment);
    }

    private static MemoryLayout opaque(final String name, final int size, final int alignment) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    private _T_fexcept_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
