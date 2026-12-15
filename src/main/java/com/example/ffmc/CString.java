package com.example.ffmc;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;

import static com.example.ffmc.Libc.C_SIZE_T;
import static com.example.ffmc.Libc.C_STRING;
import static com.example.ffmc.Libc.downcall;
import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Functions from {@code <string.h>}.
 */
public final class CString {

    private static final MethodHandle STRLEN =
            downcall("strlen", FunctionDescriptor.of(C_SIZE_T, ADDRESS));

    private static final MethodHandle STRCMP =
            downcall("strcmp", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS));

    private static final MethodHandle STRERROR =
            downcall("strerror", FunctionDescriptor.of(C_STRING, JAVA_INT));

    private CString() {
    }

    /** {@code size_t strlen(const char *s)} on a NUL-terminated segment. */
    public static long strlen(MemorySegment s) {
        try {
            return (long) STRLEN.invokeExact(s);
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }

    /** Length in bytes of {@code s} when encoded as a UTF-8 C string. */
    public static long strlen(String s) {
        try (Arena arena = Arena.ofConfined()) {
            return strlen(arena.allocateFrom(s));
        }
    }

    /** {@code int strcmp(const char *a, const char *b)}; only the sign is meaningful. */
    public static int strcmp(String a, String b) {
        try (Arena arena = Arena.ofConfined()) {
            return (int) STRCMP.invokeExact(arena.allocateFrom(a), arena.allocateFrom(b));
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }

    /** {@code char *strerror(int errnum)}, copied into a Java string. */
    public static String strerror(int errnum) {
        try {
            return ((MemorySegment) STRERROR.invokeExact(errnum)).getString(0);
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }
}
