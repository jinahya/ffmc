package com.github.jinahya.ffmc.internal;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A variadic C function; e.g. {@code int printf(const char * restrict format, ...);}.
 * <p>
 * The linker needs the layouts of the variadic arguments, which differ per call; a downcall handle is made, and cached,
 * for each distinct sequence of them. Each variadic argument is mapped, after C's default argument promotions, as
 * follows.
 * <table>
 *   <caption>Variadic arguments</caption>
 *   <tr><th>Java</th><th>C</th></tr>
 *   <tr><td>{@link Integer}, {@link Short}, {@link Byte}, {@link Character}</td><td>{@code int}</td></tr>
 *   <tr><td>{@link Long}</td><td>{@code long long}; 8 bytes</td></tr>
 *   <tr><td>{@link Double}, {@link Float}</td><td>{@code double}</td></tr>
 *   <tr><td>{@link MemorySegment}</td><td>a pointer</td></tr>
 * </table>
 */
public final class Variadic {

    /**
     * Returns the layout, after the default argument promotions, of the specified variadic argument.
     *
     * @param arg the argument.
     * @return the layout of {@code arg}.
     * @throws NullPointerException     if {@code arg} is {@code null}.
     * @throws IllegalArgumentException if {@code arg} is of an unsupported type.
     */
    public static ValueLayout layout(final Object arg) {
        return switch (Objects.requireNonNull(arg, "variadic argument is null")) {
            case Integer _, Short _, Byte _, Character _ -> ValueLayout.JAVA_INT;
            case Long _ -> ValueLayout.JAVA_LONG;
            case Double _, Float _ -> ValueLayout.JAVA_DOUBLE;
            case MemorySegment _ -> ValueLayout.ADDRESS;
            default -> throw new IllegalArgumentException("unsupported variadic argument type: " + arg.getClass());
        };
    }

    /**
     * Returns the value, after the default argument promotions, of the specified variadic argument.
     *
     * @param arg the argument.
     * @return the value of {@code arg}, of the carrier of its {@link #layout(Object) layout}.
     */
    public static Object value(final Object arg) {
        return switch (arg) {
            case Short s -> (int) s;
            case Byte b -> (int) b;
            case Character c -> (int) c;
            case Float f -> (double) f;
            default -> arg;
        };
    }

    /**
     * Creates a new instance for the specified function.
     *
     * @param name  the name of the function.
     * @param fixed the descriptor of the function's fixed parameters.
     */
    public Variadic(final String name, final FunctionDescriptor fixed) {
        super();
        this.name = Objects.requireNonNull(name, "name is null");
        this.symbol = Handles.find(name).orElse(null);
        this.fixed = Objects.requireNonNull(fixed, "fixed is null");
    }

    /**
     * Invokes the function with the specified fixed and variadic arguments.
     *
     * @param fixedArgs the fixed arguments, of the carriers of {@code fixed}'s layouts.
     * @param args      the variadic arguments.
     * @return the result of the function.
     * @throws UnsatisfiedLinkError if the function is not found in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public Object invoke(final List<?> fixedArgs, final Object... args) throws Throwable {
        if (symbol == null) {
            throw new UnsatisfiedLinkError("unresolved symbol: " + name);
        }
        final var layouts = new ArrayList<MemoryLayout>(args.length);
        final var values = new ArrayList<Object>(fixedArgs.size() + args.length);
        values.addAll(fixedArgs);
        for (final Object arg : args) {
            layouts.add(layout(arg));
            values.add(value(arg));
        }
        return handles.computeIfAbsent(List.copyOf(layouts), this::downcall).invokeWithArguments(values);
    }

    private MethodHandle downcall(final List<MemoryLayout> variadic) {
        return Linker.nativeLinker().downcallHandle(
                symbol,
                fixed.appendArgumentLayouts(variadic.toArray(MemoryLayout[]::new)),
                Linker.Option.firstVariadicArg(fixed.argumentLayouts().size())
        );
    }

    private final String name;

    /**
     * The address of the function; {@code null} if not found.
     */
    private final MemorySegment symbol;

    private final FunctionDescriptor fixed;

    private final Map<List<MemoryLayout>, MethodHandle> handles = new ConcurrentHashMap<>();
}
