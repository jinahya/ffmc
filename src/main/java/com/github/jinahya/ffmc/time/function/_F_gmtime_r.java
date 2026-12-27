package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_gmtime_r {

    /**
     * {@code struct tm *gmtime_r(const time_t *timer, struct tm *buf);}, of type
     * {@code (MemorySegment,MemorySegment)MemorySegment}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("gmtime_r", FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS));

    private _F_gmtime_r() {
        throw new AssertionError("instantiation is not allowed");
    }
}
