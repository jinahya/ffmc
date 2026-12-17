package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fgets {

    /**
     * {@code char *fgets(char * restrict s, int n, FILE * restrict stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("fgets")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: fgets")),
                FunctionDescriptor.of(ADDRESS, ADDRESS, JAVA_INT, ADDRESS)
        );
    }

    private _F_fgets() {
        throw new AssertionError("instantiation is not allowed");
    }
}
