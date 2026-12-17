package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_putchar {

    /**
     * {@code int putchar(int c);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("putchar")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: putchar")),
                FunctionDescriptor.of(JAVA_INT, JAVA_INT)
        );
    }

    private _F_putchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
