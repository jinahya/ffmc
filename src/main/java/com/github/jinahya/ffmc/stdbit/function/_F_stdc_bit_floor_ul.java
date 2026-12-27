package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

public final class _F_stdc_bit_floor_ul {

    /**
     * {@code unsigned long int stdc_bit_floor_ul(unsigned long int value);}, of type {@code (long)long} regardless of
     * the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, the argument is narrowed to its low 32 bits, and the result is zero-extended; callers
     * must check the argument first.
     */
    public static final MethodHandle HANDLE = Handles.unsignedResult(
            Handles.longParameters(
                    Handles.downcall(
                            "stdc_bit_floor_ul",
                            FunctionDescriptor.of(Handles.C_LONG, Handles.C_LONG)
                    ),
                    0
            )
    );

    private _F_stdc_bit_floor_ul() {
        throw new AssertionError("instantiation is not allowed");
    }
}
