package com.github.jinahya.ffmc.string;

import java.lang.foreign.MemorySegment;

import static com.github.jinahya.ffmc.internal.Segments.requireString;

/**
 * Functions from {@code <string.h>}.
 * <p>
 * Named after C++'s {@code <cstring>}, as {@code String} would clash with {@link java.lang.String}.
 */
public final class Cstring {

    // -----------------------------------------------------------------------------------------------------------------

    private static int _strcmp(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        final int result = (int) _F_strcmp.HANDLE.invokeExact(s1, s2);
        return result;
    }

    /**
     * Compares the specified strings, byte by byte as {@code unsigned char}s, using C's {@code strcmp}.
     *
     * @param s1 a segment holding a null-terminated string.
     * @param s2 a segment holding a null-terminated string.
     * @return an integer greater than, equal to, or less than zero, as {@code s1} is greater than, equal to, or less
     *         than {@code s2}; only the sign is meaningful.
     * @throws IllegalArgumentException if {@code s1} or {@code s2} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static int strcmp(final MemorySegment s1, final MemorySegment s2) throws Throwable {
        return _strcmp(requireString(s1, "s1"), requireString(s2, "s2"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _strerror(final int errnum) throws Throwable {
        return (MemorySegment) _F_strerror.HANDLE.invokeExact(errnum);
    }

    /**
     * Returns the message of the specified error number using C's {@code strerror}.
     *
     * @param errnum the error number; e.g. a captured {@code errno}.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the message. It must
     *         not be modified, and may be overwritten by a later call.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment strerror(final int errnum) throws Throwable {
        return _strerror(errnum);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _strlen(final MemorySegment s) throws Throwable {
        final long result = (long) _F_strlen.HANDLE.invokeExact(s);
        return result;
    }

    /**
     * Returns the length of the specified string, in bytes, not counting the terminating null character, using C's
     * {@code strlen}.
     *
     * @param s a segment holding a null-terminated string.
     * @return the number of bytes before the terminating null character.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     * @throws Throwable                if the invocation fails.
     */
    public static long strlen(final MemorySegment s) throws Throwable {
        return _strlen(requireString(s, "s"));
    }

    private Cstring() {
        throw new AssertionError("instantiation is not allowed");
    }
}
