package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_timespec_get {

    /**
     * {@code int timespec_get(struct timespec *ts, int base);}, of type {@code (MemorySegment,int)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "timespec_get", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));

    private _F_timespec_get() {
        throw new AssertionError("instantiation is not allowed");
    }
}
