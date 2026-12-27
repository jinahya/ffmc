package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.type._T_clock_t;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

public final class _F_clock {

    /**
     * {@code clock_t clock(void);}, of type {@code ()long}; {@code clock_t} is 8 bytes on glibc, musl, and macOS.
     */
    public static final MethodHandle HANDLE = Handles.downcall("clock", FunctionDescriptor.of(_T_clock_t.LAYOUT));

    private _F_clock() {
        throw new AssertionError("instantiation is not allowed");
    }
}
