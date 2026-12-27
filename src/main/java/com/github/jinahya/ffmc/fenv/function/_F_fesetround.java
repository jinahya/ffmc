package com.github.jinahya.ffmc.fenv.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fesetround {

    /**
     * {@code int fesetround(int rnd);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("fesetround", FunctionDescriptor.of(JAVA_INT, JAVA_INT));

    private _F_fesetround() {
        throw new AssertionError("instantiation is not allowed");
    }
}
