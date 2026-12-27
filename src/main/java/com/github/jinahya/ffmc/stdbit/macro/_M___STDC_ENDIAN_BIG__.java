package com.github.jinahya.ffmc.stdbit.macro;

import com.github.jinahya.ffmc.internal.Libc;

/**
 * {@code __STDC_ENDIAN_BIG__}, from {@code <stdbit.h>}; which represents the big-endian byte order.
 */
public final class _M___STDC_ENDIAN_BIG__ {

    /**
     * Returns the value of {@code __STDC_ENDIAN_BIG__}; which represents the big-endian byte order.
     *
     * @return the value of {@code __STDC_ENDIAN_BIG__}; {@code 4321} on glibc.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        requireGlibc("__STDC_ENDIAN_BIG__");
        return 4321;
    }

    private static void requireGlibc(final String macro) {
        if (Libc.require(macro) != Libc.GLIBC) {
            throw new UnsupportedOperationException(
                    macro + " is not defined by the C library of this platform; it has no <stdbit.h>");
        }
    }

    private _M___STDC_ENDIAN_BIG__() {
        throw new AssertionError("instantiation is not allowed");
    }
}
