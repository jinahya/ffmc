package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_at_quick_exit {

    /**
     * {@code int at_quick_exit(void (*func)(void));}
     */
    static final MethodHandle HANDLE = Handles.downcall("at_quick_exit", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_at_quick_exit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
