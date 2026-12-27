package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_strdup {

    /**
     * {@code char *strdup(const char *s);}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("strdup", FunctionDescriptor.of(ADDRESS, ADDRESS));

    private _F_strdup() {
        throw new AssertionError("instantiation is not allowed");
    }
}
