package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_totalordermagf {

    /**
     * {@code int totalordermagf(const float *x, const float *y);}
     */
    public static final MethodHandle HANDLE;

    static {
        // glibc before 2.31 exports totalordermagf taking its arguments by value, not by pointer as C23 does
        final var descriptor = FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS);
        HANDLE = Libc.glibcOlderThan(2, 31)
                ? Handles.unusable("totalordermagf of glibc older than 2.31 takes its arguments by value", descriptor)
                : Handles.downcall("totalordermagf", descriptor);
    }

    private _F_totalordermagf() {
        throw new AssertionError("instantiation is not allowed");
    }
}
