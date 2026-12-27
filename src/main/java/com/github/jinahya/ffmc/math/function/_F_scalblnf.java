package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_scalblnf {

    /**
     * {@code float scalblnf(float x, long int n);}, of type {@code (float,long)float} regardless of the size of
     * {@code long}.
     * <p>
     * With a 4-byte {@code long}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers must
     * check the arguments first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("scalblnf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, Handles.C_LONG)),
            1
    );

    private _F_scalblnf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
