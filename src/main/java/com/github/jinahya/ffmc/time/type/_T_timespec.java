package com.github.jinahya.ffmc.time.type;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.macro._Values;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles;
import java.util.Objects;
import java.lang.foreign.MemorySegment;

/**
 * {@code struct timespec}; an interval of seconds and nanoseconds.
 * <p>
 * C requires the members {@code time_t tv_sec} and {@code tv_nsec}, of a signed integer type, in any order; glibc,
 * musl, and macOS place {@code tv_sec} at {@code 0} and {@code long tv_nsec} at {@code 8}; {@code 16} bytes in all,
 * aligned to {@code 8}, as measured with {@code offsetof}, {@code sizeof}, and {@code _Alignof} on 64-bit; see
 * {@link _Values}.
 */
public final class _T_timespec {

    /**
     * The layout of {@code struct timespec} on glibc, musl, and macOS, of 64 bits; callers must reject other platforms
     * first.
     */
    public static final StructLayout LAYOUT = MemoryLayout.structLayout(
            _T_time_t.LAYOUT.withName("tv_sec"),
            Handles.C_LONG.withName("tv_nsec")
    ).withName("timespec");

    /**
     * Returns a handle of the specified member of {@link #LAYOUT struct timespec}, whose only coordinate is the
     * segment of the structure; e.g. {@code (long) _T_timespec.handle("tv_nsec").get(ts)}.
     *
     * @param name the name of the member; {@code "tv_sec"} or {@code "tv_nsec"}.
     * @return a handle of the member, of coordinate {@code (MemorySegment)}.
     * @throws IllegalArgumentException      if {@code timespec} has no member of {@code name}.
     */
    public static VarHandle handle(final String name) {
        return member(LAYOUT, Objects.requireNonNull(name, "name is null"));
    }

    private static VarHandle member(final StructLayout layout, final String name) {
        final VarHandle handle;
        try {
            handle = layout.varHandle(MemoryLayout.PathElement.groupElement(name));
        } catch (final IllegalArgumentException iae) {
            throw new IllegalArgumentException(layout.name().orElse("struct") + " has no member " + name, iae);
        }
        return MethodHandles.insertCoordinates(handle, 1, 0L);
    }

    private _T_timespec() {
        throw new AssertionError("instantiation is not allowed");
    }
}
