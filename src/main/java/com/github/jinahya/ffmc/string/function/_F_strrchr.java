package com.github.jinahya.ffmc.string.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_strrchr {

    /**
     * {@code QChar *strrchr(QChar *s, int c);}, a generic function of C23, bound as its external declaration
     * {@code char *strrchr(const char *s, int c);}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("strrchr", FunctionDescriptor.of(ADDRESS, ADDRESS, JAVA_INT));

    private _F_strrchr() {
        throw new AssertionError("instantiation is not allowed");
    }
}
