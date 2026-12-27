package com.github.jinahya.ffmc.wchar.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_mbsinit {

    /**
     * {@code int mbsinit(const mbstate_t *ps);}
     */
    public static final MethodHandle HANDLE;

    static {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, ADDRESS);
        HANDLE = Handles.downcall("mbsinit", descriptor);
    }

    private _F_mbsinit() {
        throw new AssertionError("instantiation is not allowed");
    }
}
