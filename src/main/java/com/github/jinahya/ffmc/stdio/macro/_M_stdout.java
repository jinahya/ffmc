package com.github.jinahya.ffmc.stdio.macro;

import java.lang.foreign.MemorySegment;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@code stdout}, from {@code <stdio.h>}; the {@code FILE *} of the standard output stream.
 */
public final class _M_stdout {

    /**
     * The global variable behind the {@code stdout} macro; {@code extern FILE *stdout} on glibc/musl, and
     * {@code extern FILE *__stdoutp} on macOS/FreeBSD. Note that this is the address of the variable (a
     * {@code FILE **}), not the stream itself.
     */
    private static final Optional<MemorySegment> VARIABLE = _Stream.variable("stdout", "__stdoutp");

    /**
     * Returns the value of C's {@code stdout}, or the value of the specified supplier when the platform's
     * {@code stdout} variable is not known.
     * <p>
     * {@code stdout} is a macro, not a function; this method reads the platform-specific global variable behind it,
     * which is {@code stdout} on glibc/musl, and {@code __stdoutp} on macOS/FreeBSD. On other platforms (e.g.
     * Windows, where {@code stdout} is {@code __acrt_iob_func(1)}), the {@code fallback} is used. Neither the value
     * nor the {@code fallback}'s result is cached, so a {@code freopen} on {@code stdout} is honoured.
     *
     * @param fallback a supplier of the {@code FILE *} of {@code stdout}; used only when the platform's
     *                 {@code stdout} variable is not known.
     * @return a segment whose address is the {@code FILE *} of {@code stdout}.
     * @throws NullPointerException     if {@code fallback} is {@code null}, or it supplied {@code null}.
     * @throws IllegalArgumentException if {@code fallback} supplied {@link MemorySegment#NULL}.
     */
    public static MemorySegment value(final Supplier<? extends MemorySegment> fallback) {
        return _Stream.value(VARIABLE, fallback);
    }

    /**
     * Returns the value of C's {@code stdout}; a {@code FILE *}.
     *
     * @return a zero-length segment whose address is the {@code FILE *} of {@code stdout}.
     * @throws UnsatisfiedLinkError if the platform's {@code stdout} variable is not known.
     * @see #value(Supplier)
     */
    public static MemorySegment value() {
        return value(_Stream.unresolved("stdout"));
    }

    private _M_stdout() {
        throw new AssertionError("instantiation is not allowed");
    }
}
