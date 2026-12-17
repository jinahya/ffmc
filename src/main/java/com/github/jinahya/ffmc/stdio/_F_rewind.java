package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_rewind {

    /**
     * {@code void rewind(FILE *stream);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("rewind")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: rewind")),
                FunctionDescriptor.ofVoid(ADDRESS)
        );
    }

    private _F_rewind() {
        throw new AssertionError("instantiation is not allowed");
    }
}
