package com.github.jinahya.ffmc.inttypes.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.Inttypes;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.inttypes.type._T_intmax_t;

import static java.lang.foreign.ValueLayout.JAVA_LONG;

public final class _F_imaxabs {

    /**
     * {@code intmax_t imaxabs(intmax_t j);}; {@code intmax_t} is 8 bytes; see {@link _T_intmax_t#LAYOUT}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("imaxabs", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));

    private _F_imaxabs() {
        throw new AssertionError("instantiation is not allowed");
    }
}
