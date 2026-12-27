package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_scalbln {

    /**
     * {@code double scalbln(double x, long int n);}, of type {@code (double,long)double} regardless of the size of
     * {@code long}.
     * <p>
     * With a 4-byte {@code long}, the {@code long} argument for {@code n} is narrowed to its low 32 bits; callers must
     * check the arguments first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("scalbln", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, Handles.C_LONG)),
            1
    );

    private _F_scalbln() {
        throw new AssertionError("instantiation is not allowed");
    }
}
