package com.github.jinahya.ffmc.stdlib.macro;

import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import com.github.jinahya.ffmc.stddef.type._T_size_t;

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
        final var values = _Values.CURRENT;
        if (values.isEmpty()) {
            HANDLE = Handles.unresolved("MB_CUR_MAX", MethodType.methodType(long.class));
        } else if (values.get().mbCurMaxSize_t) {
            HANDLE = Handles.unsignedResult(
                    Handles.downcall(values.get().mbCurMax, FunctionDescriptor.of(_T_size_t.LAYOUT)));
        } else {
            // int, never negative; widened
            HANDLE = MethodHandles.explicitCastArguments(
                    Handles.downcall(values.get().mbCurMax, FunctionDescriptor.of(JAVA_INT)),
                    MethodType.methodType(long.class));
        }
    }

    /**
     * Returns the value of {@code MB_CUR_MAX}; the maximum number of bytes in a multibyte character for the current
     * locale (category {@code LC_CTYPE}), which is never greater than {@code MB_LEN_MAX}.
     * <p>
     * Unlike the other macros, {@code MB_CUR_MAX} is not a constant: it expands to a call of a function of the C
     * library, {@code __ctype_get_mb_cur_max()} on glibc and musl, and {@code ___mb_cur_max()} on macOS, which is
     * called here. Its value is, e.g., {@code 1} in the {@code "C"} locale, and {@code 6} (glibc) or {@code 4}
     * (musl, macOS) in a UTF-8 locale; and may change when the locale is changed, e.g. by another thread.
     *
     * @return the value of {@code MB_CUR_MAX}.
     * @throws UnsupportedOperationException if the expansion is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long value() throws Throwable {
        _Values.require("MB_CUR_MAX");
        return (long) _M_MB_CUR_MAX.HANDLE.invokeExact();
    }

    private _M_MB_CUR_MAX() {
        throw new AssertionError("instantiation is not allowed");
    }
}
