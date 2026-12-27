package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_thrd_sleep {

    /**
     * {@code int thrd_sleep(const struct timespec *duration, struct timespec *remaining);}, of type
     * {@code (MemorySegment,MemorySegment)int}.
     */
    public static final MethodHandle HANDLE = Handles.downcall(
            "thrd_sleep", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    private _F_thrd_sleep() {
        throw new AssertionError("instantiation is not allowed");
    }
}
