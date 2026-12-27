package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_call_once {

    /**
     * {@code void call_once(once_flag *flag, void (*func)(void));}, of type {@code (MemorySegment,MemorySegment)void}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("call_once", FunctionDescriptor.ofVoid(ADDRESS, ADDRESS));

    private _F_call_once() {
        throw new AssertionError("instantiation is not allowed");
    }
}
