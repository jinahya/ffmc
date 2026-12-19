package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_srand {

    /**
     * {@code void srand(unsigned int seed);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("srand", FunctionDescriptor.ofVoid(JAVA_INT));
    }

    private _F_srand() {
        throw new AssertionError("instantiation is not allowed");
    }
}
