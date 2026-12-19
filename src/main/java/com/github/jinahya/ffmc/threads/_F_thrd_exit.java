package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_thrd_exit {

    /**
     * {@code [[noreturn]] void thrd_exit(int res);}, of type {@code (int)void}.
     */
    static final MethodHandle HANDLE = Handles.downcall("thrd_exit", FunctionDescriptor.ofVoid(JAVA_INT));

    private _F_thrd_exit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
