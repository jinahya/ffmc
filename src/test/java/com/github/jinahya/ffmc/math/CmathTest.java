package com.github.jinahya.ffmc.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CmathTest {

    @Test
    void sqrt() throws Throwable {
        assertEquals(3.0, Cmath.sqrt(9.0));
        assertTrue(Double.isNaN(Cmath.sqrt(-1.0)));
    }

    @Test
    void pow() throws Throwable {
        assertEquals(1024.0, Cmath.pow(2.0, 10.0));
        assertEquals(1.0, Cmath.pow(0.0, 0.0));
    }
}
