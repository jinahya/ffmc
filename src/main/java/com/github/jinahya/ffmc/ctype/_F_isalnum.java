package com.github.jinahya.ffmc.ctype;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_isalnum {

    /**
     * {@code int isalnum(int c);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("isalnum", FunctionDescriptor.of(JAVA_INT, JAVA_INT));
    }

    private _F_isalnum() {
        throw new AssertionError("instantiation is not allowed");
    }
}
