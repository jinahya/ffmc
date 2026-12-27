package com.github.jinahya.ffmc.stdbit.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_BOOLEAN;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_stdc_has_single_bit_us {

    /**
     * {@code bool stdc_has_single_bit_us(unsigned short value);}
     */
    public static final MethodHandle HANDLE = _ZeroExtend.unsignedShort(Handles.downcall(
            "stdc_has_single_bit_us",
            FunctionDescriptor.of(JAVA_BOOLEAN, JAVA_INT)
    ));

    private _F_stdc_has_single_bit_us() {
        throw new AssertionError("instantiation is not allowed");
    }
}
