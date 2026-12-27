package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

public final class _F_stdc_bit_floor_ull {

    /**
     * {@code unsigned long long int stdc_bit_floor_ull(unsigned long long int value);}
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "stdc_bit_floor_ull",
            FunctionDescriptor.of(Handles.C_LONG_LONG, Handles.C_LONG_LONG)
    );

    private _F_stdc_bit_floor_ull() {
        throw new AssertionError("instantiation is not allowed");
    }
}
