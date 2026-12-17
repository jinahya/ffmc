package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_getenv {

    /**
     * {@code char *getenv(const char *name);}, whose result is readable as a string; see {@link Segments#C_STRING}.
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("getenv")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: getenv")),
                FunctionDescriptor.of(Segments.C_STRING, ADDRESS)
        );
    }

    private _F_getenv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
