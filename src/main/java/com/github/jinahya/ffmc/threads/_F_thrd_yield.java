package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

final class _F_thrd_yield {

    /**
     * {@code void thrd_yield(void);}, of type {@code ()void}.
     */
    static final MethodHandle HANDLE = Handles.downcall("thrd_yield", FunctionDescriptor.ofVoid());

    private _F_thrd_yield() {
        throw new AssertionError("instantiation is not allowed");
    }
}
