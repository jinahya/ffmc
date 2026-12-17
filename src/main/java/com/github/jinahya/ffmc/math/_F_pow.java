package com.github.jinahya.ffmc.math;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_pow {

    /**
     * {@code double pow(double x, double y);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("pow")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: pow")),
                FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_DOUBLE)
        );
    }

    private _F_pow() {
        throw new AssertionError("instantiation is not allowed");
    }
}
