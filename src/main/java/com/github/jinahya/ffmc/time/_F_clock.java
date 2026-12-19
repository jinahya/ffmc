package com.github.jinahya.ffmc.time;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

final class _F_clock {

    /**
     * {@code clock_t clock(void);}, of type {@code ()long}; {@code clock_t} is 8 bytes on glibc, musl, and macOS.
     */
    static final MethodHandle HANDLE = Handles.downcall("clock", FunctionDescriptor.of(_T_clock_t.LAYOUT));

    private _F_clock() {
        throw new AssertionError("instantiation is not allowed");
    }
}
