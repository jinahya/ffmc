package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_rename {

    /**
     * {@code int rename(const char *old, const char *new);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("rename", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_rename() {
        throw new AssertionError("instantiation is not allowed");
    }
}
