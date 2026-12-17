package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_putc {

    /**
     * {@code int putc(int c, FILE *stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("putc")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: putc")),
                FunctionDescriptor.of(JAVA_INT, JAVA_INT, ADDRESS)
        );
    }

    private _F_putc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
