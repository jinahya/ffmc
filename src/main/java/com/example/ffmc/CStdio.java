package com.example.ffmc;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.ffmc.Libc.C_SIZE_T;
import static com.example.ffmc.Libc.LINKER;
import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * Functions from {@code <stdio.h>}.
 */
public final class CStdio {

    private static final MemorySegment SNPRINTF = Libc.symbol("snprintf");

    /**
     * A variadic downcall handle is fixed to one argument signature, so handles
     * are cached per distinct list of argument layouts.
     */
    private static final Map<List<MemoryLayout>, MethodHandle> SNPRINTF_HANDLES =
            new ConcurrentHashMap<>();

    private CStdio() {
    }

    /**
     * Formats with C's {@code snprintf}. Arguments undergo C's default argument
     * promotions: {@code Byte}/{@code Short}/{@code Character}/{@code Integer}
     * pass as {@code int}, {@code Float}/{@code Double} as {@code double},
     * {@code Long} as {@code long long} (use {@code %lld}) and {@code String} as
     * {@code char*}.
     * <p>
     * The format string is passed to C verbatim; it must match the arguments.
     */
    public static String format(String format, Object... args) {
        try (Arena arena = Arena.ofConfined()) {
            List<MemoryLayout> layouts = new ArrayList<>(List.of(ADDRESS, C_SIZE_T, ADDRESS));
            List<Object> values = new ArrayList<>(List.of(MemorySegment.NULL, 0L, arena.allocateFrom(format)));
            for (Object arg : args) {
                switch (arg) {
                    case Byte b -> { layouts.add(JAVA_INT); values.add((int) b); }
                    case Short s -> { layouts.add(JAVA_INT); values.add((int) s); }
                    case Character c -> { layouts.add(JAVA_INT); values.add((int) c); }
                    case Integer i -> { layouts.add(JAVA_INT); values.add(i); }
                    case Long l -> { layouts.add(JAVA_LONG); values.add(l); }
                    case Float f -> { layouts.add(JAVA_DOUBLE); values.add((double) f); }
                    case Double d -> { layouts.add(JAVA_DOUBLE); values.add(d); }
                    case String str -> { layouts.add(ADDRESS); values.add(arena.allocateFrom(str)); }
                    case null, default -> throw new IllegalArgumentException("unsupported argument: " + arg);
                }
            }

            MethodHandle snprintf = SNPRINTF_HANDLES.computeIfAbsent(List.copyOf(layouts),
                    key -> LINKER.downcallHandle(SNPRINTF,
                            FunctionDescriptor.of(JAVA_INT, key.toArray(MemoryLayout[]::new)),
                            Linker.Option.firstVariadicArg(3)));

            // First pass measures, second pass writes.
            int length = (int) snprintf.invokeWithArguments(values);
            if (length < 0) {
                throw new IllegalArgumentException("encoding error in format: " + format);
            }
            MemorySegment buffer = arena.allocate(length + 1L);
            values.set(0, buffer);
            values.set(1, buffer.byteSize());
            snprintf.invokeWithArguments(values);
            return buffer.getString(0);
        } catch (RuntimeException e) {
            throw e;
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }
}
