package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.type._T_time_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_time {

    /**
     * {@code time_t time(time_t *timer);}, of type {@code (MemorySegment)long}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("time", FunctionDescriptor.of(_T_time_t.LAYOUT, ADDRESS));

    private _F_time() {
        throw new AssertionError("instantiation is not allowed");
    }
}
