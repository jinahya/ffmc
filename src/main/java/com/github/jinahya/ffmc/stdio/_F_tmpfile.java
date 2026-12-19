package com.github.jinahya.ffmc.stdio;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_tmpfile {

    /**
     * {@code FILE *tmpfile(void);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("tmpfile", FunctionDescriptor.of(ADDRESS));
    }

    private _F_tmpfile() {
        throw new AssertionError("instantiation is not allowed");
    }
}
