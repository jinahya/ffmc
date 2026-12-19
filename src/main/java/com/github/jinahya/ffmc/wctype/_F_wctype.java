package com.github.jinahya.ffmc.wctype;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;

final class _F_wctype {

    /**
     * {@code wctype_t wctype(const char *property);}, of type {@code (MemorySegment)long} regardless of the size of
     * {@code wctype_t} (see {@link _Values}).
     * <p>
     * With a 4-byte {@code wctype_t} (macOS), the result is sign- or zero-extended per the signedness of
     * {@code wctype_t}.
     */
    static final MethodHandle HANDLE = _Values.longResult(
            Handles.downcall("wctype", FunctionDescriptor.of(_Values.wctype_t(), ADDRESS)),
            _Values.wctypeTSigned()
    );

    private _F_wctype() {
        throw new AssertionError("instantiation is not allowed");
    }
}
