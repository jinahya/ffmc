package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_BYTE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_stdc_bit_floor_uc {

    /**
     * {@code unsigned char stdc_bit_floor_uc(unsigned char value);}
     */
    public static final MethodHandle HANDLE = _ZeroExtend.unsignedChar(Handles.downcall(
            "stdc_bit_floor_uc",
            FunctionDescriptor.of(JAVA_BYTE, JAVA_INT)
    ));

    private _F_stdc_bit_floor_uc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
