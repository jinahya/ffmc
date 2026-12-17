package com.github.jinahya.ffmc.stdlib;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_strtoll {

    /**
     * {@code long long int strtoll(const char * restrict nptr, char ** restrict endptr, int base);}
     */
    static final MethodHandle HANDLE;

    /**
     * The same as {@link #HANDLE}, capturing {@code errno}; of type
     * {@code (MemorySegment,MemorySegment,MemorySegment,int)long}, whose first parameter is a segment of
     * {@link Linker.Option#captureStateLayout()}.
     */
    static final MethodHandle HANDLE_CAPTURING_ERRNO;

    static {
        final var linker = Linker.nativeLinker();
        final var symbol = linker.defaultLookup().find("strtoll")
                .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: strtoll"));
        final var longLong = linker.canonicalLayouts().get("long long");
        if (!(longLong instanceof ValueLayout valueLayout) || valueLayout.carrier() != long.class) {
            throw new ExceptionInInitializerError("unsupported layout of long long: " + longLong);
        }
        final var descriptor = FunctionDescriptor.of(valueLayout, ADDRESS, ADDRESS, JAVA_INT);
        HANDLE = linker.downcallHandle(symbol, descriptor);
        HANDLE_CAPTURING_ERRNO = linker.downcallHandle(symbol, descriptor, Linker.Option.captureCallState("errno"));
    }

    private _F_strtoll() {
        throw new AssertionError("instantiation is not allowed");
    }
}
