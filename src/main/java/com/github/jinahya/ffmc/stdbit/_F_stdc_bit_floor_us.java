package com.github.jinahya.ffmc.stdbit;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_SHORT;

final class _F_stdc_bit_floor_us {

    /**
     * {@code unsigned short stdc_bit_floor_us(unsigned short value);}
     */
    static final MethodHandle HANDLE = _ZeroExtend.unsignedShort(Handles.downcall(
            "stdc_bit_floor_us",
            FunctionDescriptor.of(JAVA_SHORT, JAVA_INT)
    ));

    private _F_stdc_bit_floor_us() {
        throw new AssertionError("instantiation is not allowed");
    }
}
