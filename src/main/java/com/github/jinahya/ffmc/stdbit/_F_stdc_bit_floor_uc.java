package com.github.jinahya.ffmc.stdbit;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_BYTE;

final class _F_stdc_bit_floor_uc {

    /**
     * {@code unsigned char stdc_bit_floor_uc(unsigned char value);}
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "stdc_bit_floor_uc",
            FunctionDescriptor.of(JAVA_BYTE, JAVA_BYTE)
    );

    private _F_stdc_bit_floor_uc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
