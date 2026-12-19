package com.github.jinahya.ffmc.time;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_gmtime {

    /**
     * {@code struct tm *gmtime(const time_t *timer);}, whose result is sized to {@code struct tm}.
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "gmtime", FunctionDescriptor.of(ADDRESS.withTargetLayout(_T_tm.LAYOUT), ADDRESS));

    private _F_gmtime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
