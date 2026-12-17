package com.github.jinahya.ffmc.string;

import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_strlen {

    /**
     * {@code size_t strlen(const char *s);}, of type {@code (MemorySegment)long} regardless of the size of
     * {@code size_t}; with a 4-byte {@code size_t}, the result is zero-extended.
     */
    static final MethodHandle HANDLE;

    static {
        final var size_t = Stddef.size_t();
        final var linker = Linker.nativeLinker();
        final var handle = linker.downcallHandle(
                linker.defaultLookup().find("strlen")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: strlen")),
                FunctionDescriptor.of(size_t, ADDRESS)
        );
        final var carrier = size_t.carrier();
        if (carrier == long.class) {
            HANDLE = handle;
        } else if (carrier == int.class) {
            try {
                HANDLE = MethodHandles.filterReturnValue(
                        handle,
                        MethodHandles.lookup().findStatic(Integer.class, "toUnsignedLong",
                                                          MethodType.methodType(long.class, int.class))
                );
            } catch (final ReflectiveOperationException roe) {
                throw new ExceptionInInitializerError(roe);
            }
        } else {
            throw new ExceptionInInitializerError("unsupported layout of size_t: " + size_t);
        }
    }

    private _F_strlen() {
        throw new AssertionError("instantiation is not allowed");
    }
}
