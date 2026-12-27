package com.github.jinahya.ffmc.stdio.macro;

import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The logic shared by {@link _M_stdin}, {@link _M_stdout}, and {@link _M_stderr}.
 */
final class _Stream {

    private static final SymbolLookup LOOKUP = Linker.nativeLinker().defaultLookup();

    /**
     * Returns the global variable, of the first found name, whose value is a {@code FILE *}.
     *
     * @param names candidate names of the variable.
     * @return the address of the variable (a {@code FILE **}); empty if none found.
     */
    static Optional<MemorySegment> variable(final String... names) {
        for (final var name : names) {
            final var symbol = LOOKUP.find(name);
            if (symbol.isPresent()) {
                return symbol.map(s -> s.reinterpret(ValueLayout.ADDRESS.byteSize())); // size it to be read
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the value of the specified variable, or the value of the specified supplier when the variable is not
     * known.
     *
     * @param variable the address of the variable (a {@code FILE **}); empty if not known.
     * @param fallback a supplier of the {@code FILE *}; used only when {@code variable} is empty.
     * @return a segment whose address is the {@code FILE *}.
     * @throws NullPointerException     if {@code fallback} is {@code null}, or it supplied {@code null}.
     * @throws IllegalArgumentException if {@code fallback} supplied {@link MemorySegment#NULL}.
     */
    static MemorySegment value(final Optional<MemorySegment> variable,
                               final Supplier<? extends MemorySegment> fallback) {
        Objects.requireNonNull(fallback, "fallback is null");
        return variable
                .<MemorySegment>map(s -> s.get(ValueLayout.ADDRESS, 0L))
                .orElseGet(() -> {
                    final MemorySegment stream = Objects.requireNonNull(fallback.get(), "fallback supplied null");
                    if (stream.equals(MemorySegment.NULL)) {
                        throw new IllegalArgumentException("fallback supplied NULL");
                    }
                    return stream;
                });
    }

    /**
     * Returns a supplier which throws an {@link UnsatisfiedLinkError} for the specified name.
     *
     * @param name the name of the unresolved symbol, for the message.
     * @return a supplier which throws.
     */
    static Supplier<MemorySegment> unresolved(final String name) {
        return () -> {
            throw new UnsatisfiedLinkError("unresolved symbol: " + name);
        };
    }

    private _Stream() {
        throw new AssertionError("instantiation is not allowed");
    }
}
