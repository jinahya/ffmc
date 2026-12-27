package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_stdc_bit_width_ull {

    /**
     * {@code unsigned int stdc_bit_width_ull(unsigned long long int value);}
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "stdc_bit_width_ull",
            FunctionDescriptor.of(JAVA_INT, Handles.C_LONG_LONG)
    );

    private _F_stdc_bit_width_ull() {
        throw new AssertionError("instantiation is not allowed");
    }
}
