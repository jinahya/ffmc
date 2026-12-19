package com.github.jinahya.ffmc.stdbit;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_BOOLEAN;
import static java.lang.foreign.ValueLayout.JAVA_SHORT;

final class _F_stdc_has_single_bit_us {

    /**
     * {@code bool stdc_has_single_bit_us(unsigned short value);}
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "stdc_has_single_bit_us",
            FunctionDescriptor.of(JAVA_BOOLEAN, JAVA_SHORT)
    );

    private _F_stdc_has_single_bit_us() {
        throw new AssertionError("instantiation is not allowed");
    }
}
