package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fgetc {

    /**
     * {@code int fgetc(FILE *stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("fgetc")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: fgetc")),
                FunctionDescriptor.of(JAVA_INT, ADDRESS)
        );
    }

    private _F_fgetc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
