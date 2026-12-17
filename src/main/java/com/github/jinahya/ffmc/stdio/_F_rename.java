package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_rename {

    /**
     * {@code int rename(const char *old, const char *new);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("rename")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: rename")),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS)
        );
    }

    private _F_rename() {
        throw new AssertionError("instantiation is not allowed");
    }
}
