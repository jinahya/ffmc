package com.github.jinahya.ffmc.fenv.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_feraiseexcept {

    /**
     * {@code int feraiseexcept(int excepts);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("feraiseexcept", FunctionDescriptor.of(JAVA_INT, JAVA_INT));

    private _F_feraiseexcept() {
        throw new AssertionError("instantiation is not allowed");
    }
}
