package com.github.jinahya.ffmc.stdlib;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

final class _F_llabs {

    /**
     * {@code long long int llabs(long long int j);}
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "llabs", FunctionDescriptor.of(Handles.C_LONG_LONG, Handles.C_LONG_LONG));

    private _F_llabs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
