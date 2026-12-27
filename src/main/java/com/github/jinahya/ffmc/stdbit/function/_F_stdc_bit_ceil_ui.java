package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_stdc_bit_ceil_ui {

    /**
     * {@code unsigned int stdc_bit_ceil_ui(unsigned int value);}
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "stdc_bit_ceil_ui",
            FunctionDescriptor.of(JAVA_INT, JAVA_INT)
    );

    private _F_stdc_bit_ceil_ui() {
        throw new AssertionError("instantiation is not allowed");
    }
}
