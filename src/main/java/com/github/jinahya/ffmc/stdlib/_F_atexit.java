package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_atexit {

    /**
     * {@code int atexit(void (*func)(void));}
     */
    static final MethodHandle HANDLE = Handles.downcall("atexit", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_atexit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
