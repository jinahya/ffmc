package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_freopen {

    /**
     * {@code FILE *freopen(const char * restrict filename, const char * restrict mode, FILE * restrict stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("freopen")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: freopen")),
                FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, ADDRESS)
        );
    }

    private _F_freopen() {
        throw new AssertionError("instantiation is not allowed");
    }
}
