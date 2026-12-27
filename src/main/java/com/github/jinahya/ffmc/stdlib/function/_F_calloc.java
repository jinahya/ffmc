package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.Stdlib;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

public final class _F_calloc {

    /**
     * {@code void *calloc(size_t nmemb, size_t size);}, of type {@code (long,long)MemorySegment} regardless of the size
     * of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, each {@code long} argument is narrowed to its low 32 bits; callers must check them
     * against {@link _T_size_t#MAX} first. See {@link Stdlib}'s {@code _calloc(long, long)}.
     */
    public static final MethodHandle HANDLE;

    static {
        final var size_t = _T_size_t.LAYOUT;
        final var handle = Handles.downcall(
                "calloc",
                // plain ADDRESS, so the result is zero-length; see Stdlib#_calloc(long, long)
                FunctionDescriptor.of(ValueLayout.ADDRESS, size_t, size_t)
        );
        final var carrier = size_t.carrier();
        if (carrier == long.class) {
            HANDLE = handle;
        } else if (carrier == int.class) {
            // (int,int)MemorySegment -> (long,long)MemorySegment; narrows long to int
            HANDLE = MethodHandles.explicitCastArguments(
                    handle,
                    MethodType.methodType(MemorySegment.class, long.class, long.class)
            );
        } else {
            throw new ExceptionInInitializerError("unsupported layout of size_t: " + size_t);
        }
    }

    private _F_calloc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
