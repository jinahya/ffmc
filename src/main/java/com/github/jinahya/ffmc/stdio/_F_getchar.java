package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_getchar {

    /**
     * {@code int getchar(void);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("getchar")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: getchar")),
                FunctionDescriptor.of(JAVA_INT)
        );
    }

    private _F_getchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
