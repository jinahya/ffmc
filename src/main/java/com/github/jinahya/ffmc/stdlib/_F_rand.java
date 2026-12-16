package com.github.jinahya.ffmc.stdlib;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_rand {

    /**
     * {@code int rand(void);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("rand")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: rand")),
                FunctionDescriptor.of(JAVA_INT)
        );
    }

    private _F_rand() {
        throw new AssertionError("instantiation is not allowed");
    }
}
