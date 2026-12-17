package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_tmpnam {

    /**
     * {@code char *tmpnam(char *s);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("tmpnam")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: tmpnam")),
                FunctionDescriptor.of(ADDRESS, ADDRESS)
        );
    }

    private _F_tmpnam() {
        throw new AssertionError("instantiation is not allowed");
    }
}
