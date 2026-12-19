package com.github.jinahya.ffmc.string;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_strtok {

    /**
     * {@code char *strtok(char * restrict s1, const char * restrict s2);}.
     */
    static final MethodHandle HANDLE = Handles.downcall("strtok", FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));

    private _F_strtok() {
        throw new AssertionError("instantiation is not allowed");
    }
}
