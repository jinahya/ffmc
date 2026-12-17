package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_setbuf {

    /**
     * {@code void setbuf(FILE * restrict stream, char * restrict buf);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("setbuf")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: setbuf")),
                FunctionDescriptor.ofVoid(ADDRESS, ADDRESS)
        );
    }

    private _F_setbuf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
