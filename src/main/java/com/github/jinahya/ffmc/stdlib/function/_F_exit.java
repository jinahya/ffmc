package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_exit {

    /**
     * {@code [[noreturn]] void exit(int status);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("exit", FunctionDescriptor.ofVoid(JAVA_INT));

    private _F_exit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
