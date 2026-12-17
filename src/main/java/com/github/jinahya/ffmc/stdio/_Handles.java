package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Helpers for the handle holders of functions whose types depend on the platform: {@code size_t} and C's {@code long}.
 */
final class _Handles {

    /**
     * The layout of C's {@code long}, taken from the native linker's canonical layouts rather than assumed; e.g.
     * {@link ValueLayout#JAVA_LONG} on 64-bit Linux and macOS.
     */
    static final ValueLayout C_LONG;

    static {
        final var layout = Linker.nativeLinker().canonicalLayouts().get("long");
        if (!(layout instanceof ValueLayout valueLayout)
            || (valueLayout.carrier() != long.class && valueLayout.carrier() != int.class)) {
            throw new ExceptionInInitializerError("unsupported layout of long: " + layout);
        }
        C_LONG = valueLayout;
    }

    /**
     * Finds the specified function in the native linker's default lookup.
     *
     * @param name the name of the function.
     * @return the address of the function.
     * @throws UnsatisfiedLinkError if not found.
     */
    static MemorySegment symbol(final String name) {
        return Linker.nativeLinker().defaultLookup().find(name)
                .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: " + name));
    }

    /**
     * Returns a downcall handle of the specified function.
     *
     * @param name       the name of the function.
     * @param descriptor the descriptor of the function.
     * @return a downcall handle.
     */
    static MethodHandle downcall(final String name, final FunctionDescriptor descriptor) {
        return Linker.nativeLinker().downcallHandle(symbol(name), descriptor);
    }

    /**
     * Adapts the specified handle so that each parameter at the specified indices, if of type {@code int} (a 4-byte
     * {@code size_t} or {@code long}), takes a {@code long}; which is narrowed to its low 32 bits. Callers must check
     * the values first.
     *
     * @param handle  the handle to adapt.
     * @param indices the indices of the parameters.
     * @return the adapted handle; {@code handle} itself if no parameter is of type {@code int}.
     */
    static MethodHandle longParameters(final MethodHandle handle, final int... indices) {
        var type = handle.type();
        for (final int index : indices) {
            if (type.parameterType(index) == int.class) {
                type = type.changeParameterType(index, long.class);
            }
        }
        return type.equals(handle.type()) ? handle : MethodHandles.explicitCastArguments(handle, type);
    }

    /**
     * Adapts the specified handle, returning a {@code size_t}, so that it returns a {@code long}; an {@code int} result
     * (a 4-byte {@code size_t}) is zero-extended.
     *
     * @param handle the handle to adapt.
     * @return the adapted handle; {@code handle} itself if it returns a {@code long}.
     */
    static MethodHandle unsignedResult(final MethodHandle handle) {
        if (handle.type().returnType() != int.class) {
            return handle;
        }
        try {
            return MethodHandles.filterReturnValue(
                    handle,
                    MethodHandles.lookup().findStatic(Integer.class, "toUnsignedLong",
                                                      MethodType.methodType(long.class, int.class))
            );
        } catch (final ReflectiveOperationException roe) {
            throw new AssertionError(roe);
        }
    }

    /**
     * Adapts the specified handle, returning a C {@code long}, so that it returns a {@code long}; an {@code int} result
     * (a 4-byte {@code long}) is sign-extended.
     *
     * @param handle the handle to adapt.
     * @return the adapted handle; {@code handle} itself if it returns a {@code long}.
     */
    static MethodHandle signedResult(final MethodHandle handle) {
        if (handle.type().returnType() != int.class) {
            return handle;
        }
        return MethodHandles.explicitCastArguments(handle, handle.type().changeReturnType(long.class));
    }

    private _Handles() {
        throw new AssertionError("instantiation is not allowed");
    }
}
