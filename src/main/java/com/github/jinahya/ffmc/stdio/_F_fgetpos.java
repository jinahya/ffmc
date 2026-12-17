package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fgetpos {

    /**
     * {@code int fgetpos(FILE * restrict stream, fpos_t * restrict pos);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("fgetpos")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: fgetpos")),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS)
        );
    }

    private _F_fgetpos() {
        throw new AssertionError("instantiation is not allowed");
    }
}
