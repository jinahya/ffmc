package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_fopen {

    /**
     * {@code FILE *fopen(const char * restrict filename, const char * restrict mode);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("fopen")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: fopen")),
                FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS)
        );
    }

    private _F_fopen() {
        throw new AssertionError("instantiation is not allowed");
    }
}
