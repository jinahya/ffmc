package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_atol {

    /**
     * {@code long int atol(const char *nptr);}, of type {@code (MemorySegment)long} regardless of the size of
     * {@code long}.
     * <p>
     * With a 4-byte {@code long}, the result is sign-extended.
     */
    public static final MethodHandle HANDLE = Handles.signedResult(
            Handles.downcall("atol", FunctionDescriptor.of(Handles.C_LONG, ADDRESS))
    );

    private _F_atol() {
        throw new AssertionError("instantiation is not allowed");
    }
}
