package com.github.jinahya.ffmc.stdio.macro;

import java.lang.foreign.MemorySegment;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@code stdin}, from {@code <stdio.h>}; the {@code FILE *} of the standard input stream.
 */
public final class _M_stdin {

    /**
     * The global variable behind the {@code stdin} macro; {@code extern FILE *stdin} on glibc/musl, and
     * {@code extern FILE *__stdinp} on macOS/FreeBSD. Note that this is the address of the variable (a
     * {@code FILE **}), not the stream itself.
     */
    private static final Optional<MemorySegment> VARIABLE = _Stream.variable("stdin", "__stdinp");

    /**
     * Returns the value of C's {@code stdin}, or the value of the specified supplier when the platform's
     * {@code stdin} variable is not known.
     *
     * @param fallback a supplier of the {@code FILE *} of {@code stdin}; used only when the platform's
     *                 {@code stdin} variable is not known.
     * @return a segment whose address is the {@code FILE *} of {@code stdin}.
     * @throws NullPointerException     if {@code fallback} is {@code null}, or it supplied {@code null}.
     * @throws IllegalArgumentException if {@code fallback} supplied {@link MemorySegment#NULL}.
     * @see _M_stdout#value(Supplier)
     */
    public static MemorySegment value(final Supplier<? extends MemorySegment> fallback) {
        return _Stream.value(VARIABLE, fallback);
    }

    /**
     * Returns the value of C's {@code stdin}; a {@code FILE *}.
     *
     * @return a zero-length segment whose address is the {@code FILE *} of {@code stdin}.
     * @throws UnsatisfiedLinkError if the platform's {@code stdin} variable is not known.
     * @see #value(Supplier)
     */
    public static MemorySegment value() {
        return value(_Stream.unresolved("stdin"));
    }

    private _M_stdin() {
        throw new AssertionError("instantiation is not allowed");
    }
}
