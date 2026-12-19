package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_powrf {

    /**
     * {@code float powrf(float y, float x);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("powrf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_powrf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
