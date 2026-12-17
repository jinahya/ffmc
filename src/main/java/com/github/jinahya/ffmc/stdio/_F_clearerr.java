package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_clearerr {

    /**
     * {@code void clearerr(FILE *stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("clearerr")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: clearerr")),
                FunctionDescriptor.ofVoid(ADDRESS)
        );
    }

    private _F_clearerr() {
        throw new AssertionError("instantiation is not allowed");
    }
}
