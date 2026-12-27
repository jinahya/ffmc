package com.github.jinahya.ffmc.stdbit.function;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Adapters passing C's {@code unsigned char} and {@code unsigned short} as an {@code int} holding the zero-extended
 * value: a downcall would sign-extend a {@code byte} or a {@code short}, while some calling conventions (Apple's arm64;
 * clang's on x86-64) let the callee rely on its caller to zero-extend an unsigned argument.
 */
public final class _ZeroExtend {

    /**
     * Adapts the specified handle, whose first parameter is an {@code int}, to take a {@code byte} instead.
     *
     * @param handle the handle to adapt.
     * @return the adapted handle.
     */
    public static MethodHandle unsignedChar(final MethodHandle handle) {
        return MethodHandles.filterArguments(handle, 0, BYTE);
    }

    /**
     * Adapts the specified handle, whose first parameter is an {@code int}, to take a {@code short} instead.
     *
     * @param handle the handle to adapt.
     * @return the adapted handle.
     */
    public static MethodHandle unsignedShort(final MethodHandle handle) {
        return MethodHandles.filterArguments(handle, 0, SHORT);
    }

    private static final MethodHandle BYTE;

    private static final MethodHandle SHORT;

    static {
        try {
            final var lookup = MethodHandles.publicLookup();
            BYTE = lookup.findStatic(Byte.class, "toUnsignedInt", MethodType.methodType(int.class, byte.class));
            SHORT = lookup.findStatic(Short.class, "toUnsignedInt", MethodType.methodType(int.class, short.class));
        } catch (final ReflectiveOperationException roe) {
            throw new ExceptionInInitializerError(roe);
        }
    }

    private _ZeroExtend() {
        throw new AssertionError("instantiation is not allowed");
    }
}
