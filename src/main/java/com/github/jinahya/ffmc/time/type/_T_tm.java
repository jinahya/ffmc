package com.github.jinahya.ffmc.time.type;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.macro._Values;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles;
import java.util.Objects;
import java.lang.foreign.MemorySegment;

import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * {@code struct tm}; the components of a calendar time, called the broken-down time.
 * <p>
 * C requires the nine {@code int} members {@code tm_sec} ... {@code tm_isdst}, in any order; glibc, musl, and macOS
 * place them in the order of the standard, at offsets {@code 0}, {@code 4}, ..., {@code 32}, and add
 * {@code long tm_gmtoff} (at {@code 40}) and {@code const char *tm_zone} (at {@code 48}); {@code 56} bytes in all,
 * aligned to {@code 8}, as measured with {@code offsetof}, {@code sizeof}, and {@code _Alignof} on 64-bit; see
 * {@link _Values}.
 */
public final class _T_tm {

    /**
     * The names of the members C requires, in the order of the standard.
     */
    public static final String[] MEMBERS = {
            "tm_sec", "tm_min", "tm_hour", "tm_mday", "tm_mon", "tm_year", "tm_wday", "tm_yday", "tm_isdst"
    };

    /**
     * The layout of {@code struct tm} on glibc, musl, and macOS, of 64 bits; callers must reject other platforms
     * first.
     */
    public static final StructLayout LAYOUT = MemoryLayout.structLayout(
            JAVA_INT.withName("tm_sec"),
            JAVA_INT.withName("tm_min"),
            JAVA_INT.withName("tm_hour"),
            JAVA_INT.withName("tm_mday"),
            JAVA_INT.withName("tm_mon"),
            JAVA_INT.withName("tm_year"),
            JAVA_INT.withName("tm_wday"),
            JAVA_INT.withName("tm_yday"),
            JAVA_INT.withName("tm_isdst"),
            MemoryLayout.paddingLayout(4L),
            Handles.C_LONG.withName("tm_gmtoff"),
            ValueLayout.ADDRESS.withName("tm_zone")
    ).withName("tm");

    /**
     * Returns a handle of the specified member of {@link #LAYOUT struct tm}, whose only coordinate is the segment of the
     * structure; e.g. {@code (int) _T_tm.handle("tm_year").get(tm)}.
     *
     * @param name the name of the member; e.g. {@code "tm_year"}, or {@code "tm_gmtoff"}.
     * @return a handle of the member, of coordinate {@code (MemorySegment)}.
     * @throws IllegalArgumentException      if {@code tm} has no member of {@code name}.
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

    private _T_tm() {
        throw new AssertionError("instantiation is not allowed");
    }
}
