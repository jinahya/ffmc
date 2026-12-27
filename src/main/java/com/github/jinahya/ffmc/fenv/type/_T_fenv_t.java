package com.github.jinahya.ffmc.fenv.type;

import com.github.jinahya.ffmc.fenv.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.MemorySegment;
import com.github.jinahya.ffmc.Fenv;

/**
 * {@code fenv_t}, from {@code <fenv.h>}.
 */
public final class _T_fenv_t {

    /**
     * Returns the layout of {@code fenv_t}; the entire floating-point environment.
     * <p>
     * {@code fenv_t} is opaque; allocate one with this layout, e.g. {@code arena.allocate(_T_fenv_t.layout())}, and fill it
     * with {@link Fenv#fegetenv(MemorySegment) fegetenv} or {@link Fenv#feholdexcept(MemorySegment) feholdexcept}.
     *
     * @return the layout of {@code fenv_t}; on aarch64, 8 bytes aligned to 4 on glibc and musl, 16 bytes aligned to 8
     *         on macOS; on x86_64, 32 bytes aligned to 4 on glibc and musl.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout layout() {
        final var values = _Values.require("fenv_t");
        return opaque("fenv_t", values.fenvSize, values.fenvAlignment);
    }

    private static MemoryLayout opaque(final String name, final int size, final int alignment) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    private _T_fenv_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
