package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

final class _F_thrd_equal {

    /**
     * {@code int thrd_equal(thrd_t thr0, thrd_t thr1);}, of type {@code (long,long)int}.
     * <p>
     * {@code thrd_t} is passed as an 8-byte integer: {@code unsigned long} on glibc, a pointer on musl; see
     * {@link _Values}.
     */
    static final MethodHandle HANDLE = Handles.downcall(
            "thrd_equal", FunctionDescriptor.of(JAVA_INT, JAVA_LONG, JAVA_LONG));

    private _F_thrd_equal() {
        throw new AssertionError("instantiation is not allowed");
    }
}
