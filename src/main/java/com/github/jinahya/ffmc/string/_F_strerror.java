package com.github.jinahya.ffmc.string;

import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_strerror {

    /**
     * {@code char *strerror(int errnum);}, whose result is readable as a string; see {@link Segments#C_STRING}.
     */
    static final MethodHandle HANDLE;

    static {
        final var linker = Linker.nativeLinker();
        HANDLE = linker.downcallHandle(
                linker.defaultLookup().find("strerror")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: strerror")),
                FunctionDescriptor.of(Segments.C_STRING, JAVA_INT)
        );
    }

    private _F_strerror() {
        throw new AssertionError("instantiation is not allowed");
    }
}
