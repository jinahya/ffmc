package com.github.jinahya.ffmc.internal;

import java.lang.foreign.AddressLayout;
import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Objects;

/**
 * Checks of segments passed to C, shared by the bindings; in a package the module does not export.
 */
public final class Segments {

    /**
     * The layout of a {@code char *} returned by C as a null-terminated string; its target is unbounded, so that the
     * returned segment can be read with {@link MemorySegment#getString(long)} without the restricted
     * {@link MemorySegment#reinterpret(long)}.
     */
    public static final AddressLayout C_STRING =
            ValueLayout.ADDRESS.withTargetLayout(MemoryLayout.sequenceLayout(Long.MAX_VALUE, ValueLayout.JAVA_BYTE));

    /** Limit a libc-owned string to its current bytes, including the terminator. */
    public static MemorySegment borrowedString(final MemorySegment pointer) {
        if (pointer.equals(MemorySegment.NULL)) {
            return MemorySegment.NULL;
        }
        for (long i = 0; i < pointer.byteSize(); i++) {
            if (pointer.get(ValueLayout.JAVA_BYTE, i) == 0) {
                return pointer.asSlice(0L, i + 1L).asReadOnly();
            }
        }
        throw new IllegalArgumentException("unterminated C string");
    }

    public static String requireNoNul(final String s) {
        if (s.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("embedded NUL in C string");
        }
        return s;
    }

    public static MemorySegment allocateString(final Arena arena, final String s) {
        return arena.allocateFrom(requireNoNul(s));
    }

    /**
     * Checks that the specified segment is neither {@code null} nor {@link MemorySegment#NULL}.
     *
     * @param segment the segment to check.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     * @throws NullPointerException     if {@code segment} is {@code null}.
     * @throws IllegalArgumentException if {@code segment} is {@link MemorySegment#NULL}.
     */
    public static MemorySegment requireNonNULL(final MemorySegment segment, final String name) {
        if (Objects.requireNonNull(segment, () -> name + " is null").equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException(name + " is NULL");
        }
        return segment;
    }

    /**
     * Checks that the specified segment holds a null-terminated string within its bounds.
     *
     * @param s    the segment to check.
     * @param name the name of the parameter, for messages.
     * @return the {@code s}.
     * @throws NullPointerException     if {@code s} is {@code null}.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     */
    public static MemorySegment requireString(final MemorySegment s, final String name) {
        if (!terminated(requireNonNULL(s, name))) {
            throw new IllegalArgumentException(
                    name + " has no null character within its " + s.byteSize() + " byte(s)");
        }
        return s;
    }

    /**
     * Checks that the specified segment has at least the specified number of bytes.
     *
     * @param segment the segment to check.
     * @param n       the number of bytes required.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     * @throws NullPointerException     if {@code segment} is {@code null}.
     * @throws IllegalArgumentException if {@code segment} is {@link MemorySegment#NULL}, or is smaller than {@code n}
     *                                  bytes.
     */
    public static MemorySegment requireBytes(final MemorySegment segment, final long n, final String name) {
        if (requireNonNULL(segment, name).byteSize() < n) {
            throw new IllegalArgumentException(
                    name + " has " + segment.byteSize() + " byte(s); at least " + n + " required");
        }
        return segment;
    }

    /**
     * Checks that the specified segment, which C writes, is not {@link MemorySegment#NULL}, has at least the specified
     * number of bytes, and is not {@linkplain MemorySegment#isReadOnly() read-only}: a downcall would write through the
     * segment's address regardless.
     *
     * @param segment the segment to check.
     * @param n       the number of bytes required.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     * @throws NullPointerException     if {@code segment} is {@code null}.
     * @throws IllegalArgumentException if {@code segment} is {@link MemorySegment#NULL}, is smaller than {@code n}
     *                                  bytes, or is read-only.
     */
    public static MemorySegment requireWritableBytes(final MemorySegment segment, final long n, final String name) {
        if (requireBytes(segment, n, name).isReadOnly()) {
            throw new IllegalArgumentException(name + " is read-only");
        }
        return segment;
    }

    /**
     * Tests whether the specified segment has a null character within its bounds.
     *
     * @param s the segment to test.
     * @return {@code true} if a byte of {@code s} is {@code 0}; {@code false} otherwise.
     */
    public static boolean terminated(final MemorySegment s) {
        final long size = s.byteSize();
        for (long i = 0L; i < size; i++) {
            if (s.get(ValueLayout.JAVA_BYTE, i) == 0) {
                return true;
            }
        }
        return false;
    }

    /** Snapshot the destinations so the downcall uses the same pointers that were checked. */
    public static Object[] requireScanfArgs(final Object[] args) {
        final var copy = Objects.requireNonNull(args, "args is null").clone();
        for (int i = 0; i < copy.length; i++) {
            final var name = "args[" + i + "]";
            if (!(copy[i] instanceof MemorySegment segment) || !segment.isNative()) {
                throw new IllegalArgumentException(name + " must be a native segment");
            }
            requireWritableBytes(segment, 1L, name);
        }
        return copy;
    }

    private Segments() {
        throw new AssertionError("instantiation is not allowed");
    }
}
