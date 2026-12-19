package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

final class _F_abort {

    /**
     * {@code [[noreturn]] void abort(void);}
     */
    static final MethodHandle HANDLE = Handles.downcall("abort", FunctionDescriptor.ofVoid());

    private _F_abort() {
        throw new AssertionError("instantiation is not allowed");
    }
}
