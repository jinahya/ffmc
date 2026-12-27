package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_wctomb {

    /**
     * {@code int wctomb(char *s, wchar_t wc);}, of type {@code (MemorySegment,int)int} regardless of the size of
     * {@code wchar_t}.
     * <p>
     * With a {@code wchar_t} of another carrier than {@code int} (e.g. a 2-byte {@code wchar_t}, carried as
     * {@code char}), the {@code int} argument is narrowed; callers must check it first.
     */
    public static final MethodHandle HANDLE;

    static {
        final var handle = Handles.downcall("wctomb", FunctionDescriptor.of(JAVA_INT, ADDRESS, Handles.WCHAR_T));
        HANDLE = MethodHandles.explicitCastArguments(
                handle, MethodType.methodType(int.class, MemorySegment.class, int.class));
    }

    private _F_wctomb() {
        throw new AssertionError("instantiation is not allowed");
    }
}
