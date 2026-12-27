package com.github.jinahya.ffmc.stdlib.macro;

import com.github.jinahya.ffmc.Stdlib;

/**
 * {@code EXIT_FAILURE}, from {@code <stdlib.h>}; an argument for {@code exit} to return unsuccessful termination status.
 */
public final class _M_EXIT_FAILURE {

    /**
     * The value of {@code EXIT_FAILURE}; an argument for {@link Stdlib#exit(int) exit} to return
     * unsuccessful termination status.
     * <p>
     * {@code 1} on glibc, musl, and macOS.
     */
    public static final int VALUE = 1;

    private _M_EXIT_FAILURE() {
        throw new AssertionError("instantiation is not allowed");
    }
}
