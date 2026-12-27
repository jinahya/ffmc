package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_qsort {

    /**
     * {@code void qsort(void *base, size_t nmemb, size_t size, int (*compar)(const void *, const void *));}, of type
     * {@code (MemorySegment,long,long,MemorySegment)void} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, each {@code long} argument is narrowed to its low 32 bits; callers must check them
     * against {@link _T_size_t#MAX} first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var size_t = _T_size_t.LAYOUT;
        final var handle = Handles.downcall("qsort", FunctionDescriptor.ofVoid(ADDRESS, size_t, size_t, ADDRESS));
        final var carrier = size_t.carrier();
        if (carrier == long.class) {
            HANDLE = handle;
        } else if (carrier == int.class) {
            // (MemorySegment,int,int,MemorySegment)void -> (MemorySegment,long,long,MemorySegment)void
            HANDLE = MethodHandles.explicitCastArguments(
                    handle,
                    MethodType.methodType(void.class, MemorySegment.class, long.class, long.class,
                                          MemorySegment.class)
            );
        } else {
            throw new ExceptionInInitializerError("unsupported layout of size_t: " + size_t);
        }
    }

    private _F_qsort() {
        throw new AssertionError("instantiation is not allowed");
    }
}
