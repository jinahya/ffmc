package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fputs {

    /**
     * {@code int fputs(const char * restrict s, FILE * restrict stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("fputs")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: fputs")),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS)
        );
    }

    private _F_fputs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
