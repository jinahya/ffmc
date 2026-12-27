package com.github.jinahya.ffmc.stdbit.macro;

import com.github.jinahya.ffmc.internal.Libc;

/**
 * {@code __STDC_ENDIAN_LITTLE__}, from {@code <stdbit.h>}; which represents the little-endian byte order.
 */
public final class _M___STDC_ENDIAN_LITTLE__ {

    /**
     * Returns the value of {@code __STDC_ENDIAN_LITTLE__}; which represents the little-endian byte order.
     *
     * @return the value of {@code __STDC_ENDIAN_LITTLE__}; {@code 1234} on glibc.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        requireGlibc("__STDC_ENDIAN_LITTLE__");
        return 1234;
    }

    private static void requireGlibc(final String macro) {
        if (Libc.require(macro) != Libc.GLIBC) {
            throw new UnsupportedOperationException(
                    macro + " is not defined by the C library of this platform; it has no <stdbit.h>");
        }
    }

    private _M___STDC_ENDIAN_LITTLE__() {
        throw new AssertionError("instantiation is not allowed");
    }
}
