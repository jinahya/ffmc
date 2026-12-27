package com.github.jinahya.ffmc.wctype.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wctype.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_iswctype {

    /**
     * {@code int iswctype(wint_t wc, wctype_t desc);}, of type {@code (int,long)int} regardless of the size of
     * {@code wctype_t} (see {@link _Values}).
     * <p>
     * With a 4-byte {@code wctype_t} (macOS), the {@code long} argument for {@code desc} is narrowed to its low 32
     * bits; callers must check it first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("iswctype", FunctionDescriptor.of(JAVA_INT, JAVA_INT, _Values.wctype_t())),
            1
    );

    private _F_iswctype() {
        throw new AssertionError("instantiation is not allowed");
    }
}
