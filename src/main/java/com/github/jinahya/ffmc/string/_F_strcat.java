package com.github.jinahya.ffmc.string;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_strcat {

    /**
     * {@code char *strcat(char * restrict s1, const char * restrict s2);}.
     */
    static final MethodHandle HANDLE = Handles.downcall("strcat", FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));

    private _F_strcat() {
        throw new AssertionError("instantiation is not allowed");
    }
}
