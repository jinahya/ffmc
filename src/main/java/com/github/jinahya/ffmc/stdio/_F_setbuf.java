package com.github.jinahya.ffmc.stdio;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_setbuf {

    /**
     * {@code void setbuf(FILE * restrict stream, char * restrict buf);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("setbuf", FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));
    }

    private _F_setbuf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
