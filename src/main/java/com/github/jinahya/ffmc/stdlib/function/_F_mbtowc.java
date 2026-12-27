package com.github.jinahya.ffmc.stdlib.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_mbtowc {

    /**
     * {@code int mbtowc(wchar_t * restrict pwc, const char * restrict s, size_t n);}, of type
     * {@code (MemorySegment,MemorySegment,long)int} regardless of the size of {@code size_t}.
     * <p>
     * With a 4-byte {@code size_t}, the {@code long} argument is narrowed to its low 32 bits; callers must check it
     * first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("mbtowc", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, _T_size_t.LAYOUT)),
            2
    );

    private _F_mbtowc() {
        throw new AssertionError("instantiation is not allowed");
    }
}
