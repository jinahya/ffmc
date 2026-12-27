package com.github.jinahya.ffmc.threads.macro;

/**
 * {@code TSS_DTOR_ITERATIONS}, from {@code <threads.h>}; the maximum number of times that destructors of thread-specific
 * storage will be called when a thread terminates.
 */
public final class _M_TSS_DTOR_ITERATIONS {

    /**
     * Returns the value of {@code TSS_DTOR_ITERATIONS}; the maximum number of times that destructors of
     * thread-specific storage will be called when a thread terminates.
     *
     * @return the value of {@code TSS_DTOR_ITERATIONS}; {@code 4} on glibc and musl.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("TSS_DTOR_ITERATIONS").tssDtorIterations;
    }

    private _M_TSS_DTOR_ITERATIONS() {
        throw new AssertionError("instantiation is not allowed");
    }
}
