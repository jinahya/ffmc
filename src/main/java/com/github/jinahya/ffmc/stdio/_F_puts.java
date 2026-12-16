package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_puts {

    /**
     * {@code int puts(const char *s);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("puts")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: puts")),
                FunctionDescriptor.of(JAVA_INT, ADDRESS)
        );
    }

    private _F_puts() {
        throw new AssertionError("instantiation is not allowed");
    }
}
