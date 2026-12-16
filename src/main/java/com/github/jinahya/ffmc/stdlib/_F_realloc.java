package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

final class _F_realloc {

    /**
     * {@code void *realloc(void *ptr, size_t size);}, of type {@code (MemorySegment,long)MemorySegment} regardless of
     * the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument is narrowed to its low 32 bits; callers must check it
     * against {@link Stddef#MAX_SIZE_T} first. See {@link Stdlib}'s {@code _realloc(MemorySegment, long)}.
     */
    static final MethodHandle HANDLE;

    static {
        final var size_t = Stddef.size_t();
        final var linker = Linker.nativeLinker();
        final var handle = linker.downcallHandle(
                linker.defaultLookup().find("realloc")
                        .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: realloc")),
                // plain ADDRESS, so the result is zero-length; see Stdlib#_realloc(MemorySegment, long)
                FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS, size_t)
        );
        final var carrier = size_t.carrier();
        if (carrier == long.class) {
            HANDLE = handle;
        } else if (carrier == int.class) {
            // (MemorySegment,int)MemorySegment -> (MemorySegment,long)MemorySegment; narrows long to int
            HANDLE = MethodHandles.explicitCastArguments(
                    handle, MethodType.methodType(MemorySegment.class, MemorySegment.class, long.class));
        } else {
            throw new ExceptionInInitializerError("unsupported layout of size_t: " + size_t);
        }
    }

    private _F_realloc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
