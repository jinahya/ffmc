package com.github.jinahya.ffmc.stdlib.macro;

import com.github.jinahya.ffmc.Stdlib;

/**
 * {@code RAND_MAX}, from {@code <stdlib.h>}; the maximum value returned by {@code rand}.
 */
public final class _M_RAND_MAX {

    /**
     * Returns the value of {@code RAND_MAX}; the maximum value returned by {@link Stdlib#rand() rand}.
     *
     * @return the value of {@code RAND_MAX}; {@code 2147483647} on glibc, musl, and macOS. The C standard requires
     *         at least {@code 32767}.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        return _Values.require("RAND_MAX").randMax;
    }

    private _M_RAND_MAX() {
        throw new AssertionError("instantiation is not allowed");
    }
}
