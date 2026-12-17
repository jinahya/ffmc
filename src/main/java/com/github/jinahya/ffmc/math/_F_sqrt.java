package com.github.jinahya.ffmc.math;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_sqrt {

    /**
     * {@code double sqrt(double x);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("sqrt")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: sqrt")),
                FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE)
        );
    }

    private _F_sqrt() {
        throw new AssertionError("instantiation is not allowed");
    }
}
