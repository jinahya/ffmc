package com.github.jinahya.ffmc.wctype.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.wctype.macro._Values;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_towctrans {

    /**
     * {@code wint_t towctrans(wint_t wc, wctrans_t desc);}, of type {@code (int,long)int} regardless of the size of
     * {@code wctrans_t} (see {@link _Values}).
     * <p>
     * A pointer {@code wctrans_t} (glibc, musl) is passed as an integer of its size. With a 4-byte {@code wctrans_t}
     * (macOS), the {@code long} argument for {@code desc} is narrowed to its low 32 bits; callers must check it first.
     */
    public static final MethodHandle HANDLE = Handles.longParameters(
            Handles.downcall("towctrans", FunctionDescriptor.of(JAVA_INT, JAVA_INT, _Values.wctrans_t())),
            1
    );

    private _F_towctrans() {
        throw new AssertionError("instantiation is not allowed");
    }
}
