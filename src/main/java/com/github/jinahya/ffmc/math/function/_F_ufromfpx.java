package com.github.jinahya.ffmc.math.function;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_ufromfpx {

    /**
     * {@code double ufromfpx(double x, int rnd, unsigned int width);}
     */
    public static final MethodHandle HANDLE;

    static {
        // glibc 2.25 to 2.42 exports ufromfpx of TS 18661-1, returning an integer; C23's, returning a floating type, is
        // its default version since 2.43
        final var descriptor = FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_INT, JAVA_INT);
        HANDLE = Libc.glibcOlderThan(2, 43)
                 ? Handles.unusable("ufromfpx of glibc older than 2.43 returns an integer", descriptor)
                 : Handles.downcall("ufromfpx", descriptor);
    }

    private _F_ufromfpx() {
        throw new AssertionError("instantiation is not allowed");
    }
}
