package com.github.jinahya.ffmc.fenv.function;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class _F_fegetenv {

    /**
     * {@code int fegetenv(fenv_t *envp);}
     */
    public static final MethodHandle HANDLE = Handles.downcall("fegetenv", FunctionDescriptor.of(JAVA_INT, ADDRESS));

    private _F_fegetenv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
