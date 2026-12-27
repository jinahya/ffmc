package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_lround {

    /**
     * {@code long int lround(double x);}, of type {@code (double)long} regardless of the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, the result is sign-extended.
     */
    public static final MethodHandle HANDLE = Handles.signedResult(
            Handles.downcall("lround", FunctionDescriptor.of(Handles.C_LONG, JAVA_DOUBLE))
    );

    private _F_lround() {
        throw new AssertionError("instantiation is not allowed");
    }
}
