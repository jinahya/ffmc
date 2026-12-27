package com.github.jinahya.ffmc.stdio.macro;

import java.lang.foreign.MemorySegment;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@code stderr}, from {@code <stdio.h>}; the {@code FILE *} of the standard error stream.
 */
public final class _M_stderr {

    /**
     * The global variable behind the {@code stderr} macro; {@code extern FILE *stderr} on glibc/musl, and
     * {@code extern FILE *__stderrp} on macOS/FreeBSD. Note that this is the address of the variable (a
     * {@code FILE **}), not the stream itself.
     */
    private static final Optional<MemorySegment> VARIABLE = _Stream.variable("stderr", "__stderrp");

    /**
     * Returns the value of C's {@code stderr}, or the value of the specified supplier when the platform's
     * {@code stderr} variable is not known.
     *
     * @param fallback a supplier of the {@code FILE *} of {@code stderr}; used only when the platform's
     *                 {@code stderr} variable is not known.
     * @return a segment whose address is the {@code FILE *} of {@code stderr}.
     * @throws NullPointerException     if {@code fallback} is {@code null}, or it supplied {@code null}.
     * @throws IllegalArgumentException if {@code fallback} supplied {@link MemorySegment#NULL}.
     * @see _M_stdout#value(Supplier)
     */
    public static MemorySegment value(final Supplier<? extends MemorySegment> fallback) {
        return _Stream.value(VARIABLE, fallback);
    }

    /**
     * Returns the value of C's {@code stderr}; a {@code FILE *}.
     *
     * @return a zero-length segment whose address is the {@code FILE *} of {@code stderr}.
     * @throws UnsatisfiedLinkError if the platform's {@code stderr} variable is not known.
     * @see #value(Supplier)
     */
    public static MemorySegment value() {
        return value(_Stream.unresolved("stderr"));
    }

    private _M_stderr() {
        throw new AssertionError("instantiation is not allowed");
    }
}
