package com.github.jinahya.ffmc.string;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CstringTest {

    @Test
    void strlenCountsUtf8Bytes() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(5L, Cstring.strlen(arena.allocateFrom("hello")));
            assertEquals(6L, Cstring.strlen(arena.allocateFrom("한글"))); // 3 bytes each
            assertEquals(0L, Cstring.strlen(arena.allocateFrom("")));
            assertThrows(IllegalArgumentException.class,
                         () -> Cstring.strlen(arena.allocateFrom("abc").asSlice(0L, 3L)));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strlen(MemorySegment.NULL));
        }
    }

    @Test
    void strcmpOrders() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertTrue(Cstring.strcmp(arena.allocateFrom("a"), arena.allocateFrom("b")) < 0);
            assertTrue(Cstring.strcmp(arena.allocateFrom("b"), arena.allocateFrom("a")) > 0);
            assertEquals(0, Cstring.strcmp(arena.allocateFrom("x"), arena.allocateFrom("x")));
            assertThrows(IllegalArgumentException.class,
                         () -> Cstring.strcmp(arena.allocateFrom("x"), MemorySegment.NULL));
        }
    }

    @Test
    void strerrorDescribes() throws Throwable {
        assertFalse(Cstring.strerror(2).getString(0L).isBlank()); // ENOENT
    }
}
