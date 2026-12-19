package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

final class _F_fminimum_mag_numf {

    /**
     * {@code float fminimum_mag_numf(float x, float y);}
     */
    static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fminimum_mag_numf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_fminimum_mag_numf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
