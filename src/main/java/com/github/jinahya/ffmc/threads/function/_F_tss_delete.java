package com.github.jinahya.ffmc.threads.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.threads.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_tss_delete {

    /**
     * {@code void tss_delete(tss_t key);}, of type {@code (int)void}.
     * <p>
     * {@code tss_t} is passed as a 4-byte integer: {@code unsigned int} on glibc and musl; see {@link _Values}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("tss_delete", FunctionDescriptor.ofVoid(JAVA_INT));

    private _F_tss_delete() {
        throw new AssertionError("instantiation is not allowed");
    }
}
