package com.example.ffmc;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Comparator;
import java.util.Objects;

import static com.example.ffmc.Libc.C_SIZE_T;
import static com.example.ffmc.Libc.C_STRING;
import static com.example.ffmc.Libc.LINKER;
import static com.example.ffmc.Libc.downcall;
import static java.lang.foreign.MemoryLayout.PathElement.groupElement;
import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * Functions from {@code <stdlib.h>}.
 */
public final class CStdlib {

    private static final MethodHandle ABS =
            downcall("abs", FunctionDescriptor.of(JAVA_INT, JAVA_INT));

    private static final MethodHandle GETENV =
            downcall("getenv", FunctionDescriptor.of(C_STRING, ADDRESS));

    // errno is thread-local and may be clobbered by the JVM between calls,
    // so it must be captured by the linker as part of the call itself.
    private static final StructLayout CALL_STATE = Linker.Option.captureStateLayout();
    private static final VarHandle ERRNO = CALL_STATE.varHandle(groupElement("errno"));

    // long long is 64-bit on every platform, unlike long (32-bit on Windows).
    private static final MethodHandle STRTOLL = downcall("strtoll",
            FunctionDescriptor.of(JAVA_LONG, ADDRESS, ADDRESS, JAVA_INT),
            Linker.Option.captureCallState("errno"));

    private static final MemorySegment QSORT_ADDR = Libc.symbol("qsort");

    private static final MethodHandle QSORT = LINKER.downcallHandle(QSORT_ADDR,
            FunctionDescriptor.ofVoid(ADDRESS, C_SIZE_T, C_SIZE_T, ADDRESS));

    private static final MethodHandle COMPARE;

    static {
        try {
            COMPARE = MethodHandles.lookup().findVirtual(GuardedComparator.class, "compare",
                    MethodType.methodType(int.class, MemorySegment.class, MemorySegment.class));
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private CStdlib() {
    }

    /** {@code int abs(int)}. */
    public static int abs(int x) {
        try {
            return (int) ABS.invokeExact(x);
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }

    /** {@code char *getenv(const char *name)}; returns {@code null} if unset. */
    public static String getenv(String name) {
        try (Arena arena = Arena.ofConfined()) {
            return Libc.stringOrNull((MemorySegment) GETENV.invokeExact(arena.allocateFrom(name)));
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }

    /**
     * {@code long long strtoll(const char *s, char **end, int base)}, requiring
     * the whole string to be consumed.
     *
     * @throws NumberFormatException if {@code s} is not a valid number or is out of range
     */
    public static long strtoll(String s, int base) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment str = arena.allocateFrom(s);
            MemorySegment end = arena.allocate(ADDRESS);
            MemorySegment state = arena.allocate(CALL_STATE);

            long value = (long) STRTOLL.invokeExact(state, str, end, base);

            long consumed = end.get(ADDRESS, 0).address() - str.address();
            if (consumed == 0 || consumed != str.byteSize() - 1) {
                throw new NumberFormatException("For input string: \"" + s + "\"");
            }
            // errno is only meaningful when the result signals an error
            if (value == Long.MAX_VALUE || value == Long.MIN_VALUE) {
                int errno = (int) ERRNO.get(state, 0L);
                if (errno != 0) {
                    throw new NumberFormatException(CString.strerror(errno) + ": \"" + s + "\"");
                }
            }
            return value;
        } catch (NumberFormatException e) {
            throw e;
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }

    /**
     * {@code void qsort(void *base, size_t n, size_t size, int (*cmp)(const void *, const void *))}.
     * <p>
     * Sorts {@code array} in place, treating it as a sequence of {@code element}s.
     * The comparator receives segments sized to one element. An exception thrown
     * by the comparator is rethrown after {@code qsort} returns (the array is then
     * in an unspecified order) instead of crashing the JVM.
     */
    public static void qsort(MemorySegment array, MemoryLayout element,
                             Comparator<? super MemorySegment> comparator) {
        Objects.requireNonNull(comparator);
        long size = element.byteSize();
        if (size == 0 || array.byteSize() % size != 0) {
            throw new IllegalArgumentException("array size " + array.byteSize()
                    + " is not a multiple of element size " + size);
        }

        var elementPtr = ADDRESS.withTargetLayout(element);
        var compareDescriptor = FunctionDescriptor.of(JAVA_INT, elementPtr, elementPtr);
        var guarded = new GuardedComparator(comparator);

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment stub = LINKER.upcallStub(COMPARE.bindTo(guarded), compareDescriptor, arena);
            QSORT.invokeExact(array, array.byteSize() / size, size, stub);
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
        guarded.rethrowIfFailed();
    }

    /**
     * Upcalls must not throw: an uncaught exception terminates the JVM. Record
     * the first failure and make the remaining comparisons trivial instead.
     */
    private static final class GuardedComparator {
        private final Comparator<? super MemorySegment> delegate;
        private RuntimeException failure;

        GuardedComparator(Comparator<? super MemorySegment> delegate) {
            this.delegate = delegate;
        }

        int compare(MemorySegment a, MemorySegment b) {
            if (failure != null) {
                return 0;
            }
            try {
                return delegate.compare(a, b);
            } catch (RuntimeException e) {
                failure = e;
                return 0;
            }
        }

        void rethrowIfFailed() {
            if (failure != null) {
                throw failure;
            }
        }
    }
}
