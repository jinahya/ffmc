package com.github.jinahya.ffmc.stdio.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_tmpfile {

    /**
     * {@code FILE *tmpfile(void);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("tmpfile", FunctionDescriptor.of(ADDRESS));
    }

    private _F_tmpfile() {
        throw new AssertionError("instantiation is not allowed");
    }
}
