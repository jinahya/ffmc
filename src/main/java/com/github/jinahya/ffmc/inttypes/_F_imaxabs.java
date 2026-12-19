package com.github.jinahya.ffmc.inttypes;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_LONG;

final class _F_imaxabs {

    /**
     * {@code intmax_t imaxabs(intmax_t j);}; {@code intmax_t} is 8 bytes; see {@link Inttypes#intmax_t()}.
     */
    static final MethodHandle HANDLE = Handles.downcall("imaxabs", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));

    private _F_imaxabs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
