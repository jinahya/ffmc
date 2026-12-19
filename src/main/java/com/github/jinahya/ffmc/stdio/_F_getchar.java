package com.github.jinahya.ffmc.stdio;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_getchar {

    /**
     * {@code int getchar(void);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("getchar", FunctionDescriptor.of(JAVA_INT));
    }

    private _F_getchar() {
        throw new AssertionError("instantiation is not allowed");
    }
}
