package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_stdc_first_trailing_zero_ull {

    /**
     * {@code unsigned int stdc_first_trailing_zero_ull(unsigned long long int value);}
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "stdc_first_trailing_zero_ull",
            FunctionDescriptor.of(JAVA_INT, Handles.C_LONG_LONG)
    );

    private _F_stdc_first_trailing_zero_ull() {
        throw new AssertionError("instantiation is not allowed");
    }
}
