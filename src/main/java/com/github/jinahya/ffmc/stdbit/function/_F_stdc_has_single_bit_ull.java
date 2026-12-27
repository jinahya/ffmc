package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_BOOLEAN;

public final class _F_stdc_has_single_bit_ull {

    /**
     * {@code bool stdc_has_single_bit_ull(unsigned long long int value);}
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "stdc_has_single_bit_ull",
            FunctionDescriptor.of(JAVA_BOOLEAN, Handles.C_LONG_LONG)
    );

    private _F_stdc_has_single_bit_ull() {
        throw new AssertionError("instantiation is not allowed");
    }
}
