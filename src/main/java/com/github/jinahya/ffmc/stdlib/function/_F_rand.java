package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_rand {

    /**
     * {@code int rand(void);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("rand", FunctionDescriptor.of(JAVA_INT));
    }

    private _F_rand() {
        throw new AssertionError("instantiation is not allowed");
    }
}
