package com.github.jinahya.ffmc.stdlib.macro;

import com.github.jinahya.ffmc.Stdlib;

/**
 * {@code EXIT_SUCCESS}, from {@code <stdlib.h>}; an argument for {@code exit} to return successful termination status.
 */
public final class _M_EXIT_SUCCESS {

    /**
     * The value of {@code EXIT_SUCCESS}; an argument for {@link Stdlib#exit(int) exit} to return successful
     * termination status.
     * <p>
     * {@code 0} on glibc, musl, and macOS.
     */
    public static final int VALUE = 0;

    private _M_EXIT_SUCCESS() {
        throw new AssertionError("instantiation is not allowed");
    }
}
