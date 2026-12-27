package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_wcscoll {

    /**
     * {@code int wcscoll(const wchar_t *s1, const wchar_t *s2);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS);
        HANDLE = Handles.downcall("wcscoll", descriptor);
    }

    private _F_wcscoll() {
        throw new AssertionError("instantiation is not allowed");
    }
}
