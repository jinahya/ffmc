package com.github.jinahya.ffmc.stdlib;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_srand {

    /**
     * {@code void srand(unsigned int seed);}
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("srand")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: srand")),
                FunctionDescriptor.ofVoid(JAVA_INT)
        );
    }

    private _F_srand() {
        throw new AssertionError("instantiation is not allowed");
    }
}
