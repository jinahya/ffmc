package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_atoll {

    /**
     * {@code long long int atoll(const char *nptr);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("atoll", FunctionDescriptor.of(Handles.C_LONG_LONG, ADDRESS));

    private _F_atoll() {
        throw new AssertionError("instantiation is not allowed");
    }
}
