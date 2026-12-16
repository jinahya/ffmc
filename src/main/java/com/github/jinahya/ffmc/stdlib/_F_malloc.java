package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

final class _F_malloc {

    /**
     * {@code void *malloc(size_t size);}, of type {@code (long)MemorySegment} regardless of the size of
     * {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument is narrowed to its low 32 bits; callers must check it
     * against {@link Stddef#MAX_SIZE_T} first. See {@link Stdlib}'s {@code _malloc(long)}.
     */
    static final MethodHandle HANDLE;

    /**
     * {@code void *malloc(size_t size);}, of the native type; {@code (long)MemorySegment} with an 8-byte
     * {@code size_t}, and {@code (int)MemorySegment} with a 4-byte one. See {@link Stdlib}'s {@code _malloc2(long)}.
     */
    static final MethodHandle HANDLE_NATIVE;

    static {
        final var size_t = Stddef.size_t();
        final var linker = Linker.nativeLinker();
        final var handle = linker.downcallHandle(
                linker.defaultLookup().find("malloc")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: malloc")),
                // plain ADDRESS, so the result is zero-length; see Stdlib#_malloc(long)
                FunctionDescriptor.of(ValueLayout.ADDRESS, size_t)
        );
        HANDLE_NATIVE = handle;
        final var carrier = size_t.carrier();
        if (carrier == long.class) {
            HANDLE = handle;
        } else if (carrier == int.class) {
            // (int)MemorySegment -> (long)MemorySegment; narrows long to int
            HANDLE = MethodHandles.explicitCastArguments(
                    handle, MethodType.methodType(MemorySegment.class, long.class));
        } else {
            throw new ExceptionInInitializerError("unsupported layout of size_t: " + size_t);
        }
    }

    private _F_malloc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
