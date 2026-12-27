package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_abs {

    /**
     * {@code int abs(int j);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("abs", FunctionDescriptor.of(JAVA_INT, JAVA_INT));
    }

    private _F_abs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
