package com.github.jinahya.ffmc.internal;

import org.junit.jupiter.api.Test;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodType;
import java.util.List;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HandlesTest {

    private static final String MISSING = "ffmc_surely_not_a_symbol";

    @Test
    void available() {
        assertTrue(Handles.available("puts"));
        assertFalse(Handles.available(MISSING));
    }

    @Test
    void missingFunctionThrowsOnEachInvocation() {
        final var descriptor = FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT);
        final var handle = Handles.downcall(MISSING, descriptor);
        assertEquals(MethodType.methodType(int.class, MemorySegment.class, int.class), handle.type());
        for (int i = 0; i < 2; i++) {
            final var e = assertThrows(UnsatisfiedLinkError.class,
                                       () -> {
                                           final int r = (int) handle.invokeExact(MemorySegment.NULL, 0);
                                       });
            assertTrue(e.getMessage().contains(MISSING));
        }
    }

    @Test
    void missingFunctionWithCaptureStateKeepsType() {
        final var handle = Handles.downcall(MISSING, FunctionDescriptor.ofVoid(JAVA_INT),
                                            Linker.Option.captureCallState("errno"));
        assertEquals(MethodType.methodType(void.class, MemorySegment.class, int.class), handle.type());
        assertThrows(UnsatisfiedLinkError.class, () -> {
            handle.invokeExact(MemorySegment.NULL, 0); // a statement; its return type is void
        });
    }

    @Test
    void missingVariadicThrowsOnInvocation() {
        final var variadic = new Variadic(MISSING, FunctionDescriptor.of(JAVA_INT, ADDRESS));
        assertThrows(UnsatisfiedLinkError.class, () -> variadic.invoke(List.of(MemorySegment.NULL), 1));
    }

    @Test
    void unusableThrowsWithMessage() {
        final var handle = Handles.unusable("older ABI", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));
        assertEquals(MethodType.methodType(int.class, MemorySegment.class, int.class), handle.type());
        final var e = assertThrows(UnsatisfiedLinkError.class,
                                   () -> {
                                       final int r = (int) handle.invokeExact(MemorySegment.NULL, 0);
                                   });
        assertEquals("older ABI", e.getMessage());
    }

    @Test
    void glibcOlderThan() {
        assertFalse(Libc.glibcOlderThan(0, 0));
        assertEquals(Libc.current().orElse(null) == Libc.GLIBC, Libc.glibcOlderThan(999, 0));
    }
}
