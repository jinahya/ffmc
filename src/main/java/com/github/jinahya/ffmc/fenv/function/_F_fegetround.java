package com.github.jinahya.ffmc.fenv.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fegetround {

    /**
     * {@code int fegetround(void);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("fegetround", FunctionDescriptor.of(JAVA_INT));

    private _F_fegetround() {
        throw new AssertionError("instantiation is not allowed");
    }
}
