package com.github.jinahya.ffmc.wctype.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wctype.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_iswspace {

    /**
     * {@code int iswspace(wint_t wc);},
     * of type {@code (int)int}, as {@code wint_t} is a 4-byte integer on each C library known (see {@link _Values}).
     */
    public static final MethodHandle HANDLE = Handles.downcall("iswspace", FunctionDescriptor.of(JAVA_INT, JAVA_INT));

    private _F_iswspace() {
        throw new AssertionError("instantiation is not allowed");
    }
}
