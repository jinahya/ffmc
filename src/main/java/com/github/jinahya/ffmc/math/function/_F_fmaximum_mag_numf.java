package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_FLOAT;

public final class _F_fmaximum_mag_numf {

    /**
     * {@code float fmaximum_mag_numf(float x, float y);}
     */
    public static final MethodHandle HANDLE;

    static {
        HANDLE = Handles.downcall("fmaximum_mag_numf", FunctionDescriptor.of(JAVA_FLOAT, JAVA_FLOAT, JAVA_FLOAT));
    }

    private _F_fmaximum_mag_numf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
