package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_strcmp {

    /**
     * {@code int strcmp(const char *s1, const char *s2);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("strcmp", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_strcmp() {
        throw new AssertionError("instantiation is not allowed");
    }
}
