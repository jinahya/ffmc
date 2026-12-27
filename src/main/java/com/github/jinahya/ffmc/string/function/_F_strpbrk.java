package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_strpbrk {

    /**
     * {@code QChar *strpbrk(QChar *s1, const char *s2);}, a generic function of C23, bound as its external declaration
     * {@code char *strpbrk(const char *s1, const char *s2);}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("strpbrk", FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));

    private _F_strpbrk() {
        throw new AssertionError("instantiation is not allowed");
    }
}
