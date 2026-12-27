package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_lroundf {

    /**
     * {@code long int lroundf(float x);}, of type {@code (float)long} regardless of the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, the result is sign-extended.
     */
    public static final MethodHandle HANDLE = Handles.signedResult(
            Handles.downcall("lroundf", FunctionDescriptor.of(Handles.C_LONG, JAVA_FLOAT))
    );

    private _F_lroundf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
