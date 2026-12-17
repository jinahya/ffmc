package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_perror {

    /**
     * {@code void perror(const char *s);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("perror")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: perror")),
                FunctionDescriptor.ofVoid(ADDRESS)
        );
    }

    private _F_perror() {
        throw new AssertionError("instantiation is not allowed");
    }
}
