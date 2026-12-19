package com.github.jinahya.ffmc.stdbit;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_BOOLEAN;
import static java.lang.foreign.ValueLayout.JAVA_BYTE;

final class _F_stdc_has_single_bit_uc {

    /**
     * {@code bool stdc_has_single_bit_uc(unsigned char value);}
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "stdc_has_single_bit_uc",
            FunctionDescriptor.of(JAVA_BOOLEAN, JAVA_BYTE)
    );

    private _F_stdc_has_single_bit_uc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
