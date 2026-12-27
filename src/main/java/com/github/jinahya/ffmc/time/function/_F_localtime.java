package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.type._T_tm;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_localtime {

    /**
     * {@code struct tm *localtime(const time_t *timer);}, whose result is sized to {@code struct tm}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "localtime", FunctionDescriptor.of(ADDRESS.withTargetLayout(_T_tm.LAYOUT), ADDRESS));

    private _F_localtime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
