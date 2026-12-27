package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_ftell {

    /**
     * {@code long int ftell(FILE *stream);}, of type {@code (MemorySegment)long} regardless of the size of
     * {@code long}.
     * <p>
     * With a 4-byte {@code long}, the result is sign-extended; callers must check the arguments first.
     */
    public static final MethodHandle HANDLE = Handles.signedResult(
            Handles.downcall("ftell", FunctionDescriptor.of(Handles.C_LONG, ADDRESS))
    );

    private _F_ftell() {
        throw new AssertionError("instantiation is not allowed");
    }
}
