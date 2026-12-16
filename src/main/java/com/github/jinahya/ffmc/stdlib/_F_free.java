package com.github.jinahya.ffmc.stdlib;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_free {

    /**
     * {@code void free(void *ptr);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("free")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: free")),
                FunctionDescriptor.ofVoid(ADDRESS)
        );
    }

    private _F_free() {
        throw new AssertionError("instantiation is not allowed");
    }
}
