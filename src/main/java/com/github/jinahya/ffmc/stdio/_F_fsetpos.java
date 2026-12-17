package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_fsetpos {

    /**
     * {@code int fsetpos(FILE *stream, const fpos_t *pos);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("fsetpos")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: fsetpos")),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS)
        );
    }

    private _F_fsetpos() {
        throw new AssertionError("instantiation is not allowed");
    }
}
