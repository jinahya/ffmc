package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

public final class _F_labs {

    /**
     * {@code long int labs(long int j);}, of type {@code (long)long} regardless of the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, the argument is narrowed to its low 32 bits, and the result is sign-extended; callers
     * must check the argument first.
     */
    public static final MethodHandle HANDLE = Handles.signedResult(
            Handles.longParameters(
                    Handles.downcall("labs", FunctionDescriptor.of(Handles.C_LONG, Handles.C_LONG)),
                    0
            )
    );

    private _F_labs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
