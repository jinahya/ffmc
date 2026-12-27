package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fsetpos {

    /**
     * {@code int fsetpos(FILE *stream, const fpos_t *pos);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fsetpos", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));
    }

    private _F_fsetpos() {
        throw new AssertionError("instantiation is not allowed");
    }
}
