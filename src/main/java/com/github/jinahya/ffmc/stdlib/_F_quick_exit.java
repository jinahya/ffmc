package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_quick_exit {

    /**
     * {@code [[noreturn]] void quick_exit(int status);}
     */
    static final MethodHandle HANDLE = Handles.downcall("quick_exit", FunctionDescriptor.ofVoid(JAVA_INT));

    private _F_quick_exit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
