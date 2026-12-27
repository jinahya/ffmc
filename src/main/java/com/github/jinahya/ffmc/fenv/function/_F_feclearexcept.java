package com.github.jinahya.ffmc.fenv.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_feclearexcept {

    /**
     * {@code int feclearexcept(int excepts);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("feclearexcept", FunctionDescriptor.of(JAVA_INT, JAVA_INT));

    private _F_feclearexcept() {
        throw new AssertionError("instantiation is not allowed");
    }
}
