package com.github.jinahya.ffmc.fenv.type;

import com.github.jinahya.ffmc.fenv.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.MemorySegment;
import com.github.jinahya.ffmc.Fenv;

/**
 * {@code femode_t}, from {@code <fenv.h>}.
 */
public final class _T_femode_t {

    /**
     * Returns the layout of {@code femode_t}; the floating-point control modes collectively. New in C23.
     * <p>
     * {@code femode_t} is opaque; allocate one with this layout, and fill it with
     * {@link Fenv#fegetmode(MemorySegment) fegetmode}.
     *
     * @return the layout of {@code femode_t}; on glibc, 4 bytes on aarch64, and 8 on x86_64; aligned to 4.
     * @throws UnsupportedOperationException if the layout is not known for the current platform, or the C library
     *                                       does not declare {@code femode_t} (musl and macOS).
     */
    public static MemoryLayout layout() {
        final var values = _Values.require("femode_t");
        if (values.femodeSize == 0) {
            throw new UnsupportedOperationException("femode_t is not declared on this platform");
        }
        return opaque("femode_t", values.femodeSize, values.femodeAlignment);
    }

    private static MemoryLayout opaque(final String name, final int size, final int alignment) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    private _T_femode_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
