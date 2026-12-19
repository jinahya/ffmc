package com.github.jinahya.ffmc.math;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CmathReadOnlyTest {

    @Test
    void outputsMustBeWritable() {
        try (var arena = Arena.ofConfined()) {
            final var exp = arena.allocate(JAVA_INT).asReadOnly();
            assertThrows(IllegalArgumentException.class, () -> Cmath.frexp(1.0d, exp));
            final var iptr = arena.allocate(JAVA_DOUBLE).asReadOnly();
            assertThrows(IllegalArgumentException.class, () -> Cmath.modf(1.5d, iptr));
            assertThrows(IllegalArgumentException.class, () -> Cmath.remquo(5.0d, 3.0d, exp));
        }
    }

    @Test
    void inputsMayBeReadOnly() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var x = arena.allocateFrom(JAVA_DOUBLE, 1.0d).asReadOnly();
            final var y = arena.allocateFrom(JAVA_DOUBLE, 2.0d).asReadOnly();
            org.junit.jupiter.api.Assumptions.assumeTrue(
                    com.github.jinahya.ffmc.internal.Handles.available("totalorder")
                    && !com.github.jinahya.ffmc.internal.Libc.glibcOlderThan(2, 31));
            org.junit.jupiter.api.Assertions.assertNotEquals(0, Cmath.totalorder(x, y));
        }
    }
}
