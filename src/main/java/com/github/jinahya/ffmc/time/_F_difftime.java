package com.github.jinahya.ffmc.time;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

final class _F_difftime {

    /**
     * {@code double difftime(time_t time1, time_t time0);}, of type {@code (long,long)double}.
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "difftime", FunctionDescriptor.of(JAVA_DOUBLE, _T_time_t.LAYOUT, _T_time_t.LAYOUT));

    private _F_difftime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
