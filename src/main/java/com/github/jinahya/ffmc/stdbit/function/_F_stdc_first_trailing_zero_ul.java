package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_stdc_first_trailing_zero_ul {

    /**
     * {@code unsigned int stdc_first_trailing_zero_ul(unsigned long int value);}, of type {@code (long)int} regardless
     * of the size of {@code long}.
     * <p>
     * With a 4-byte {@code long}, the argument is narrowed to its low 32 bits; callers must check the argument first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall(
                    "stdc_first_trailing_zero_ul",
                    FunctionDescriptor.of(JAVA_INT, Handles.C_LONG)
            ),
            0
    );

    private _F_stdc_first_trailing_zero_ul() {
        throw new AssertionError("instantiation is not allowed");
    }
}
