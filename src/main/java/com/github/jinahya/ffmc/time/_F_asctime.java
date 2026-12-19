package com.github.jinahya.ffmc.time;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Segments;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_asctime {

    /**
     * {@code [[deprecated]] char *asctime(const struct tm *timeptr);}, whose result is readable as a string; see
     * {@link Segments#C_STRING}.
     */
    static final MethodHandle HANDLE = Handles.downcall("asctime", FunctionDescriptor.of(Segments.C_STRING, ADDRESS));

    private _F_asctime() {
        throw new AssertionError("instantiation is not allowed");
    }
}
