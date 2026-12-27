package com.github.jinahya.ffmc.stdlib.macro;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stddef.Stddef;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * The function the {@code MB_CUR_MAX} macro expands to a call of, per C library; see {@link _Values}.
 */
public final class _M_MB_CUR_MAX {

    /**
     * {@code size_t __ctype_get_mb_cur_max(void);} on glibc and musl, and {@code int ___mb_cur_max(void);} on macOS;
     * of type {@code ()long}. On an unknown C library, a handle which throws an {@link UnsatisfiedLinkError}.
     */
    public static final MethodHandle HANDLE;

    static {
        final var values = _Values.current();
        if (values.isEmpty()) {
            HANDLE = Handles.unresolved("MB_CUR_MAX", MethodType.methodType(long.class));
        } else if (values.get().mbCurMaxSize_t) {
            HANDLE = Handles.unsignedResult(
                    Handles.downcall(values.get().mbCurMax, FunctionDescriptor.of(Stddef.size_t())));
        } else {
            // int, never negative; widened
            HANDLE = MethodHandles.explicitCastArguments(
                    Handles.downcall(values.get().mbCurMax, FunctionDescriptor.of(JAVA_INT)),
                    MethodType.methodType(long.class));
        }
    }

    private _M_MB_CUR_MAX() {
        throw new AssertionError("instantiation is not allowed");
    }
}
