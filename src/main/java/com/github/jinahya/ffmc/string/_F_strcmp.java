package com.github.jinahya.ffmc.string;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_strcmp {

    /**
     * {@code int strcmp(const char *s1, const char *s2);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("strcmp")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: strcmp")),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS)
        );
    }

    private _F_strcmp() {
        throw new AssertionError("instantiation is not allowed");
    }
}
