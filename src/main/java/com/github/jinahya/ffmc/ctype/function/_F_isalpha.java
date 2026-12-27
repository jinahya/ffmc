package com.github.jinahya.ffmc.ctype.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_isalpha {

    /**
     * {@code int isalpha(int c);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("isalpha", FunctionDescriptor.of(JAVA_INT, JAVA_INT));
    }

    private _F_isalpha() {
        throw new AssertionError("instantiation is not allowed");
    }
}
