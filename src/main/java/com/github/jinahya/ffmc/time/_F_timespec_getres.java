package com.github.jinahya.ffmc.time;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

final class _F_timespec_getres {

    /**
     * {@code int timespec_getres(struct timespec *ts, int base);}, of type {@code (MemorySegment,int)int}.
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "timespec_getres", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));

    private _F_timespec_getres() {
        throw new AssertionError("instantiation is not allowed");
    }
}
