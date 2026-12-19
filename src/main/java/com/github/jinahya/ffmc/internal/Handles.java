package com.github.jinahya.ffmc.internal;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Optional;

/**
 * Downcall handles, and helpers for types whose sizes depend on the platform; shared by the bindings.
 * <p>
 * A function missing from the running C library (e.g. a C23 function on an older libc) does not fail its holder's
 * initialization; its handle throws an {@link UnsatisfiedLinkError} on each invocation instead.
 */
public final class Handles {

    /**
     * The layout of C's {@code long}, from the native linker's canonical layouts; e.g. {@link ValueLayout#JAVA_LONG} on
     * 64-bit Linux and macOS.
     */
    public static final ValueLayout C_LONG = canonical("long");

    /**
     * The layout of C's {@code long long}, from the native linker's canonical layouts.
     */
    public static final ValueLayout C_LONG_LONG = canonical("long long");

    /**
     * The layout of C's {@code wchar_t}, from the native linker's canonical layouts; e.g. {@link ValueLayout#JAVA_INT}
     * on Linux and macOS.
     */
    public static final ValueLayout WCHAR_T = canonical("wchar_t");

    /**
     * Returns the canonical layout of the specified C type.
     *
     * @param name the name of the C type; e.g. {@code "long"}.
     * @return the canonical layout of {@code name}.
     * @throws ExceptionInInitializerError if the native linker has no value layout for {@code name}.
     */
    public static ValueLayout canonical(final String name) {
        final var layout = Linker.nativeLinker().canonicalLayouts().get(name);
        if (!(layout instanceof ValueLayout valueLayout)) {
            throw new ExceptionInInitializerError("no canonical value layout for " + name + ": " + layout);
        }
        return valueLayout;
    }

    /**
     * Finds the specified symbol in the native linker's default lookup.
     *
     * @param name the name of the symbol.
     * @return the address of the symbol; empty if not found.
     */
    public static Optional<MemorySegment> find(final String name) {
        return Linker.nativeLinker().defaultLookup().find(name);
    }

    /**
     * Tests whether the specified symbol is in the native linker's default lookup.
     *
     * @param name the name of the symbol.
     * @return {@code true} if found; {@code false} otherwise.
     */
    public static boolean available(final String name) {
        return find(name).isPresent();
    }

    /**
     * Returns a downcall handle of the specified function; or, if the function is not found, a handle of the same type
     * which throws an {@link UnsatisfiedLinkError} on each invocation.
     *
     * @param name       the name of the function.
     * @param descriptor the descriptor of the function.
     * @param options    the linker options; e.g. {@link Linker.Option#captureCallState(String...)}.
     * @return a downcall handle.
     */
    public static MethodHandle downcall(final String name, final FunctionDescriptor descriptor,
                                        final Linker.Option... options) {
        final var linker = Linker.nativeLinker();
        final var symbol = find(name);
        if (symbol.isPresent()) {
            return linker.downcallHandle(symbol.get(), descriptor, options);
        }
        // the type of the handle as if bound to an address; e.g. with a leading capture state segment
        final var type = linker.downcallHandle(descriptor, options).type().dropParameterTypes(0, 1);
        return unresolved(name, type);
    }

    /**
     * Returns a handle, of the type {@link #downcall(String, FunctionDescriptor, Linker.Option...)} would return, which
     * throws an {@link UnsatisfiedLinkError} with the specified message on each invocation; for a function whose symbol
     * exists but must not be called with the specified descriptor, such as one of an older ABI.
     *
     * @param message    the message of the error.
     * @param descriptor the descriptor of the function.
     * @param options    the linker options.
     * @return a handle which throws an {@link UnsatisfiedLinkError}.
     */
    public static MethodHandle unusable(final String message, final FunctionDescriptor descriptor,
                                        final Linker.Option... options) {
        final var type = Linker.nativeLinker().downcallHandle(descriptor, options).type().dropParameterTypes(0, 1);
        final var thrower = MethodHandles.throwException(type.returnType(), UnsatisfiedLinkError.class);
        final var error = MethodHandles.insertArguments(UNSATISFIED_LINK_ERROR_MESSAGE, 0, message);
        return MethodHandles.dropArguments(MethodHandles.collectArguments(thrower, 0, error), 0,
                                           type.parameterList());
    }

    /**
     * Returns a handle of the specified type which throws an {@link UnsatisfiedLinkError} on each invocation.
     *
     * @param name the name of the function, for the message.
     * @param type the type of the handle.
     * @return a handle which throws an {@link UnsatisfiedLinkError}.
     */
    public static MethodHandle unresolved(final String name, final MethodType type) {
        final var thrower = MethodHandles.throwException(type.returnType(), UnsatisfiedLinkError.class);
        final var error = UNSATISFIED_LINK_ERROR.bindTo(name);
        return MethodHandles.dropArguments(MethodHandles.collectArguments(thrower, 0, error), 0,
                                           type.parameterList());
    }

    private static UnsatisfiedLinkError unsatisfiedLinkError(final String name) {
        return new UnsatisfiedLinkError("unresolved symbol: " + name);
    }

    private static final MethodHandle UNSATISFIED_LINK_ERROR;

    private static final MethodHandle UNSATISFIED_LINK_ERROR_MESSAGE;

    static {
        try {
            UNSATISFIED_LINK_ERROR = MethodHandles.lookup().findStatic(
                    Handles.class, "unsatisfiedLinkError",
                    MethodType.methodType(UnsatisfiedLinkError.class, String.class));
            UNSATISFIED_LINK_ERROR_MESSAGE = MethodHandles.lookup().findConstructor(
                    UnsatisfiedLinkError.class, MethodType.methodType(void.class, String.class));
        } catch (final ReflectiveOperationException roe) {
            throw new ExceptionInInitializerError(roe);
        }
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
    public static MethodHandle longParameters(final MethodHandle handle, final int... indices) {
        var type = handle.type();
        for (final int index : indices) {
            if (type.parameterType(index) == int.class) {
                type = type.changeParameterType(index, long.class);
            }
        }
        return type.equals(handle.type()) ? handle : MethodHandles.explicitCastArguments(handle, type);
    }

    /**
     * Adapts the specified handle, returning an unsigned integer such as {@code size_t}, so that it returns a
     * {@code long}; an {@code int} result is zero-extended.
     *
     * @param handle the handle to adapt.
     * @return the adapted handle; {@code handle} itself if it returns a {@code long}.
     */
    public static MethodHandle unsignedResult(final MethodHandle handle) {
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
     * Adapts the specified handle, returning a signed integer such as C's {@code long}, so that it returns a
     * {@code long}; an {@code int} result is sign-extended.
     *
     * @param handle the handle to adapt.
     * @return the adapted handle; {@code handle} itself if it returns a {@code long}.
     */
    public static MethodHandle signedResult(final MethodHandle handle) {
        if (handle.type().returnType() != int.class) {
            return handle;
        }
        return MethodHandles.explicitCastArguments(handle, handle.type().changeReturnType(long.class));
    }

    /**
     * Checks that the specified value fits in C's {@code long}; always true with an 8-byte {@code long}.
     *
     * @param value the value to check.
     * @param name  the name of the parameter, for messages.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code value} does not fit in C's {@code long}.
     */
    public static long requireValidLong(final long value, final String name) {
        if (C_LONG.carrier() == int.class && value != (int) value) {
            throw new IllegalArgumentException(name + "(" + value + ") does not fit in a 4-byte long");
        }
        return value;
    }

    private Handles() {
        throw new AssertionError("instantiation is not allowed");
    }
}
