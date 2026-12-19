package com.github.jinahya.ffmc.stdbit;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_stdc_first_trailing_zero_uc {

    /**
     * {@code unsigned int stdc_first_trailing_zero_uc(unsigned char value);}
     */
    static final MethodHandle HANDLE = _ZeroExtend.unsignedChar(Handles.downcall(
            "stdc_first_trailing_zero_uc",
            FunctionDescriptor.of(JAVA_INT, JAVA_INT)
    ));

    private _F_stdc_first_trailing_zero_uc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
