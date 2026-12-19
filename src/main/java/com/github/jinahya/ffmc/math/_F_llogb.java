package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_llogb {

    /**
     * {@code long int llogb(double x);}, of type {@code (double)long} regardless of the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, the result is sign-extended.
     */
    static final MethodHandle HANDLE = Handles.signedResult(
            Handles.downcall("llogb", FunctionDescriptor.of(Handles.C_LONG, JAVA_DOUBLE))
    );

    private _F_llogb() {
        throw new AssertionError("instantiation is not allowed");
    }
}
