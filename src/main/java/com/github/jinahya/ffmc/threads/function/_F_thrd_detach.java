package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.threads.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

public final class _F_thrd_detach {

    /**
     * {@code int thrd_detach(thrd_t thr);}, of type {@code (long)int}.
     * <p>
     * {@code thrd_t} is passed as an 8-byte integer: {@code unsigned long} on glibc, a pointer on musl; see
     * {@link _Values}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("thrd_detach", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));

    private _F_thrd_detach() {
        throw new AssertionError("instantiation is not allowed");
    }
}
