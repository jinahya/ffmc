package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_stdc_trailing_zeros_us {

    /**
     * {@code unsigned int stdc_trailing_zeros_us(unsigned short value);}
     */
    public static final MethodHandle HANDLE = _ZeroExtend.unsignedShort(Handles.downcall(
            "stdc_trailing_zeros_us",
            FunctionDescriptor.of(JAVA_INT, JAVA_INT)
    ));

    private _F_stdc_trailing_zeros_us() {
        throw new AssertionError("instantiation is not allowed");
    }
}
