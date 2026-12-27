package com.github.jinahya.ffmc.threads.type;

import com.github.jinahya.ffmc.threads.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

/**
 * {@code mtx_t}, from {@code <threads.h>}.
 */
public final class _T_mtx_t {

    /**
     * Returns the layout of {@code mtx_t}; an opaque object that holds an identifier for a mutex.
     *
     * @return the layout of {@code mtx_t}; {@code 48} bytes on glibc on aarch64, {@code 40} on glibc on x86_64 and on
     *         musl; aligned to {@code 8}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout layout() {
        return opaque(_Values.require("mtx_t").mtxT, Long.BYTES, "mtx_t");
    }

    private static MemoryLayout opaque(final long size, final long alignment, final String name) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    private _T_mtx_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
