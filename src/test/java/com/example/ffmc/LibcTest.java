package com.example.ffmc;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibcTest {

    @Test
    void strlenCountsUtf8Bytes() {
        assertEquals(5, CString.strlen("hello"));
        assertEquals(6, CString.strlen("한글")); // 3 bytes each
    }

    @Test
    void strcmpOrders() {
        assertTrue(CString.strcmp("a", "b") < 0);
        assertEquals(0, CString.strcmp("x", "x"));
    }

    @Test
    void strerrorDescribes() {
        assertFalse(CString.strerror(2).isBlank()); // ENOENT
    }

    @Test
    void absAndMath() {
        assertEquals(42, CStdlib.abs(-42));
        assertEquals(3.0, CMath.sqrt(9.0));
        assertEquals(1024.0, CMath.pow(2, 10));
    }

    @Test
    void getenv() {
        assertEquals(System.getenv("PATH"), CStdlib.getenv("PATH"));
        assertNull(CStdlib.getenv("FFMC_SURELY_NOT_SET"));
    }

    @Test
    void strtoll() {
        assertEquals(255, CStdlib.strtoll("ff", 16));
        assertEquals(-12, CStdlib.strtoll("-12", 10));
        assertThrows(NumberFormatException.class, () -> CStdlib.strtoll("12abc", 10));
        assertThrows(NumberFormatException.class, () -> CStdlib.strtoll("", 10));
        var e = assertThrows(NumberFormatException.class,
                () -> CStdlib.strtoll("99999999999999999999", 10));
        System.out.println("overflow: " + e.getMessage());
    }

    @Test
    void qsortSortsWithJavaComparator() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment array = arena.allocateFrom(JAVA_INT, 5, 3, 9, 1, 7);
            CStdlib.qsort(array, JAVA_INT,
                    (a, b) -> Integer.compare(a.get(JAVA_INT, 0), b.get(JAVA_INT, 0)));
            assertArrayEquals(new int[]{1, 3, 5, 7, 9}, array.toArray(JAVA_INT));
        }
    }

    @Test
    void qsortPropagatesComparatorFailure() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment array = arena.allocateFrom(JAVA_INT, 2, 1);
            assertThrows(IllegalStateException.class, () -> CStdlib.qsort(array, JAVA_INT,
                    (a, b) -> { throw new IllegalStateException("boom"); }));
        }
    }

    @Test
    void snprintfFormats() {
        assertEquals("x=42 pi=3.14 s=hi big=9000000000",
                CStdio.format("x=%d pi=%.2f s=%s big=%lld", 42, 3.14159, "hi", 9_000_000_000L));
    }
}
