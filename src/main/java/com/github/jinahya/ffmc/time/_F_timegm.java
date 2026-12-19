package com.github.jinahya.ffmc.time;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_timegm {

    /**
     * {@code time_t timegm(struct tm *timeptr);}, of type {@code (MemorySegment)long}.
     */
    static final MethodHandle HANDLE = Handles.downcall("timegm", FunctionDescriptor.of(_T_time_t.LAYOUT, ADDRESS));

    private _F_timegm() {
        throw new AssertionError("instantiation is not allowed");
    }
}
