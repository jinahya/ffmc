package com.github.jinahya.ffmc.fenv.macro;

/**
 * {@code FE_ALL_EXCEPT}, from {@code <fenv.h>}; the bitwise OR of all floating-point exception macros defined by the
 * implementation, including implementation-defined ones.
 */
public final class _M_FE_ALL_EXCEPT {

    /**
     * Returns the value of {@code FE_ALL_EXCEPT}; the bitwise OR of all floating-point exception macros defined by
     * the implementation, including implementation-defined ones.
     *
     * @return the value of {@code FE_ALL_EXCEPT}; on aarch64, {@code 31} on glibc and musl, and {@code 159} on
     *         macOS (with its {@code FE_FLUSHTOZERO}, {@code 128}); on x86_64, {@code 61} on glibc, and {@code 63}
     *         on musl (with its {@code FE_DENORM}, {@code 2}).
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("FE_ALL_EXCEPT").feAllExcept;
    }

    private _M_FE_ALL_EXCEPT() {
        throw new AssertionError("instantiation is not allowed");
    }
}
