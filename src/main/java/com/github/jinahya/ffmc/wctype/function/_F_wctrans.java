package com.github.jinahya.ffmc.wctype.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wctype.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

public final class _F_wctrans {

    /**
     * {@code wctrans_t wctrans(const char *property);}, of type {@code (MemorySegment)long} regardless of the size of
     * {@code wctrans_t} (see {@link _Values}).
     * <p>
     * A pointer {@code wctrans_t} (glibc, musl) is returned as an integer of its size. With a 4-byte {@code wctrans_t}
     * (macOS), the result is sign- or zero-extended per the signedness of {@code wctrans_t}.
     */
    public static final MethodHandle HANDLE = _Values.longResult(
            Handles.downcall("wctrans", FunctionDescriptor.of(_Values.wctrans_t(), ADDRESS)),
            _Values.wctransTSigned()
    );

    private _F_wctrans() {
        throw new AssertionError("instantiation is not allowed");
    }
}
