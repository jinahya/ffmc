package com.github.jinahya.ffmc.threads.type;

import com.github.jinahya.ffmc.threads.macro._Values;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;

/**
 * {@code cnd_t}, from {@code <threads.h>}.
 */
public final class _T_cnd_t {

    /**
     * Returns the layout of {@code cnd_t}; an opaque object that holds an identifier for a condition variable.
     *
     * @return the layout of {@code cnd_t}; {@code 48} bytes on glibc and musl, aligned to {@code 8}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout layout() {
        return opaque(_Values.require("cnd_t").cndT, Long.BYTES, "cnd_t");
    }

    private static MemoryLayout opaque(final long size, final long alignment, final String name) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    private _T_cnd_t() {
        throw new AssertionError("instantiation is not allowed");
    }
}
