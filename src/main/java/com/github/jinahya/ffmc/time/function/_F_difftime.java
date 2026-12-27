package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.type._T_time_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

public final class _F_difftime {

    /**
     * {@code double difftime(time_t time1, time_t time0);}, of type {@code (long,long)double}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "difftime", FunctionDescriptor.of(JAVA_DOUBLE, _T_time_t.LAYOUT, _T_time_t.LAYOUT));

    private _F_difftime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
