package com.github.jinahya.ffmc.stdbit.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.nio.ByteOrder;

/**
 * {@code __STDC_ENDIAN_NATIVE__}, from {@code <stdbit.h>}; which represents the byte order of the execution environment, taken here from
 * {@link ByteOrder#nativeOrder()}.
 */
public final class _M___STDC_ENDIAN_NATIVE__ {

    /**
     * Returns the value of {@code __STDC_ENDIAN_NATIVE__}; which represents the byte order of the execution
     * environment, taken here from {@link ByteOrder#nativeOrder()}.
     *
     * @return the value of {@code __STDC_ENDIAN_NATIVE__}; {@link _M___STDC_ENDIAN_LITTLE__#value()} on a little-endian
     *         platform, {@link _M___STDC_ENDIAN_BIG__#value()} on a big-endian one.
     * @throws UnsupportedOperationException if the value is not known for the current platform.
     */
    public static int value() {
        requireGlibc("__STDC_ENDIAN_NATIVE__");
        return ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
               ? _M___STDC_ENDIAN_LITTLE__.value()
               : _M___STDC_ENDIAN_BIG__.value();
    }

    private static void requireGlibc(final String macro) {
        if (Libc.require(macro) != Libc.GLIBC) {
            throw new UnsupportedOperationException(
                    macro + " is not defined by the C library of this platform; it has no <stdbit.h>");
        }
    }

    private _M___STDC_ENDIAN_NATIVE__() {
        throw new AssertionError("instantiation is not allowed");
    }
}
