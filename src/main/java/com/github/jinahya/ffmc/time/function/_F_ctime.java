package com.github.jinahya.ffmc.time.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_ctime {

    /**
     * {@code [[deprecated]] char *ctime(const time_t *timer);}, whose result is readable as a string; see
     * {@link Segments#C_STRING}.
     */
    public static final MethodHandle HANDLE = Handles.downcall("ctime", FunctionDescriptor.of(Segments.C_STRING, ADDRESS));

    private _F_ctime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
