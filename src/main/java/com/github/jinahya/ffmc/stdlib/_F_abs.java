package com.github.jinahya.ffmc.stdlib;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_abs {

    /**
     * {@code int abs(int j);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("abs")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: abs")),
                FunctionDescriptor.of(JAVA_INT, JAVA_INT)
        );
    }

    private _F_abs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
