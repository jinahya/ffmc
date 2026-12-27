package com.github.jinahya.ffmc.string;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stdlib.Stdlib;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CstringTest {

    /**
     * Returns a segment of the bytes of the specified string, without a terminating null character.
     */
    private static MemorySegment bytes(final Arena arena, final String s) {
        return arena.allocateFrom(ValueLayout.JAVA_BYTE, s.getBytes(StandardCharsets.UTF_8));
    }

    private static long offset(final MemorySegment s, final MemorySegment result) {
        return result.address() - s.address();
    }

    // --------------------------------------------------------------------------------------------------------- copying

    @Test
    void memcpyCopies() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s1 = arena.allocate(5L);
            final var s2 = bytes(arena, "hello");
            final var result = Cstring.memcpy(s1, s2, 5L);
            assertEquals(s1.address(), result.address());
            assertEquals(0L, result.byteSize());
            assertEquals("hello", new String(s1.toArray(ValueLayout.JAVA_BYTE), StandardCharsets.UTF_8));
            assertEquals(s1.address(), Cstring.memcpy(s1, s2, 0L).address());
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(s1, s2, 6L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(arena.allocate(4L), s2, 5L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(s1, s2, -1L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(MemorySegment.NULL, s2, 0L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(s1, MemorySegment.NULL, 0L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(s1.asReadOnly(), s2, 5L));
            // overlapping
            final var buf = arena.allocate(8L);
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(buf.asSlice(2L), buf, 4L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcpy(buf, buf.asSlice(3L), 4L));
            Cstring.memcpy(buf.asSlice(4L), buf, 4L); // adjacent; not overlapping
        }
    }

    @Test
    void memccpyStopsAfterC() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s2 = bytes(arena, "abc,def");
            final var s1 = arena.allocate(4L);
            final var result = Cstring.memccpy(s1, s2, ',', 100L); // s2 has ',' within; 4 bytes copied
            assertEquals(4L, offset(s1, result));
            assertEquals("abc,", new String(s1.toArray(ValueLayout.JAVA_BYTE), StandardCharsets.UTF_8));
            // not found within n
            final var s1b = arena.allocate(3L);
            assertEquals(MemorySegment.NULL, Cstring.memccpy(s1b, s2, ',', 3L));
            assertEquals("abc", new String(s1b.toArray(ValueLayout.JAVA_BYTE), StandardCharsets.UTF_8));
            // too small
            assertThrows(IllegalArgumentException.class, () -> Cstring.memccpy(arena.allocate(3L), s2, ',', 7L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memccpy(arena.allocate(8L), s2, '!', 8L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memccpy(MemorySegment.NULL, s2, ',', 0L));
            // overlapping
            final var buf = bytes(arena, "abcdefgh");
            assertThrows(IllegalArgumentException.class, () -> Cstring.memccpy(buf.asSlice(1L), buf, 'h', 7L));
        }
    }

    @Test
    void memmoveAllowsOverlap() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var buf = bytes(arena, "abcdefgh");
            final var result = Cstring.memmove(buf.asSlice(2L), buf, 6L);
            assertEquals(buf.address() + 2L, result.address());
            assertEquals("ababcdef", new String(buf.toArray(ValueLayout.JAVA_BYTE), StandardCharsets.UTF_8));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memmove(buf.asSlice(3L), buf, 6L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memmove(buf, buf.asSlice(3L), 6L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memmove(buf.asReadOnly(), buf, 1L));
        }
    }

    @Test
    void strcpyCopiesWithNull() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s2 = arena.allocateFrom("hello");
            final var s1 = arena.allocate(6L);
            s1.fill((byte) 'x');
            assertEquals(s1.address(), Cstring.strcpy(s1, s2).address());
            assertEquals("hello", s1.getString(0L));
            assertEquals(0, s1.get(ValueLayout.JAVA_BYTE, 5L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcpy(arena.allocate(5L), s2));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcpy(s1, s2.asSlice(0L, 5L)));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcpy(MemorySegment.NULL, s2));
            final var buf = arena.allocateFrom("abc", StandardCharsets.UTF_8);
            final var big = arena.allocate(16L);
            Cstring.strcpy(big, buf);
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcpy(big.asSlice(2L), big));
        }
    }

    @Test
    void strncpyWritesExactlyN() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s1 = arena.allocate(6L);
            s1.fill((byte) 'x');
            Cstring.strncpy(s1, arena.allocateFrom("ab"), 6L);
            assertArrayEquals(new byte[] {'a', 'b', 0, 0, 0, 0}, s1.toArray(ValueLayout.JAVA_BYTE));
            // not terminated: s2 without a null character, of n bytes
            final var s1b = arena.allocate(3L);
            Cstring.strncpy(s1b, bytes(arena, "xyz"), 3L);
            assertArrayEquals(new byte[] {'x', 'y', 'z'}, s1b.toArray(ValueLayout.JAVA_BYTE));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strncpy(s1b, bytes(arena, "xy"), 3L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strncpy(s1b, arena.allocateFrom("a"), 4L));
            final var buf = arena.allocate(8L);
            assertThrows(IllegalArgumentException.class, () -> Cstring.strncpy(buf, buf.asSlice(1L), 4L));
        }
    }

    @Test
    void strdupAllocates() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("hello");
            final var copy = Cstring.strdup(s);
            try {
                assertFalse(copy.equals(MemorySegment.NULL));
                assertEquals(0L, copy.byteSize());
                assertEquals("hello", copy.reinterpret(6L).getString(0L));
            } finally {
                Stdlib.free(copy);
            }
            assertThrows(IllegalArgumentException.class, () -> Cstring.strdup(s.asSlice(0L, 5L)));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strdup(MemorySegment.NULL));
        }
        try (var arena = Arena.ofConfined()) {
            final var copy = Cstring.strdup(arena.allocateFrom("hello"), arena);
            assertEquals(6L, copy.byteSize());
            assertEquals("hello", copy.getString(0L));
        }
        final var closed = Arena.ofConfined();
        closed.close();
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalStateException.class, () -> Cstring.strdup(arena.allocateFrom("x"), closed));
        }
    }

    @Test
    void strndupAllocates() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var copy = Cstring.strndup(bytes(arena, "hello"), 3L);
            try {
                assertEquals("hel", copy.reinterpret(4L).getString(0L));
            } finally {
                Stdlib.free(copy);
            }
            final var owned = Cstring.strndup(arena.allocateFrom("hi"), 10L, arena);
            assertEquals(3L, owned.byteSize());
            assertEquals("hi", owned.getString(0L));
            final var cut = Cstring.strndup(bytes(arena, "hello"), 5L, arena);
            assertEquals(6L, cut.byteSize());
            assertEquals("hello", cut.getString(0L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strndup(bytes(arena, "hello"), 6L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strndup(MemorySegment.NULL, 0L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strndup(arena.allocateFrom("x"), -1L));
        }
    }

    // --------------------------------------------------------------------------------------------------- concatenation

    @Test
    void strcatAppends() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s1 = arena.allocate(9L);
            s1.setString(0L, "abc");
            assertEquals(s1.address(), Cstring.strcat(s1, arena.allocateFrom("defgh")).address());
            assertEquals("abcdefgh", s1.getString(0L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcat(s1, arena.allocateFrom("i")));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcat(s1, MemorySegment.NULL));
            final var buf = arena.allocate(16L);
            buf.setString(0L, "ab");
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcat(buf, buf));
        }
    }

    @Test
    void strncatAppendsAtMostN() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s1 = arena.allocate(6L);
            s1.setString(0L, "ab");
            Cstring.strncat(s1, bytes(arena, "cdef"), 3L); // s2 not terminated; 3 bytes read
            assertEquals("abcde", s1.getString(0L));
            final var s1b = arena.allocate(4L);
            s1b.setString(0L, "a");
            Cstring.strncat(s1b, arena.allocateFrom("b"), 100L);
            assertEquals("ab", s1b.getString(0L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strncat(s1b, arena.allocateFrom("cd"), 2L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strncat(s1b, bytes(arena, "c"), 2L));
        }
    }

    // ------------------------------------------------------------------------------------------------------ comparison

    @Test
    void memcmpCompares() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var a = bytes(arena, "abc");
            final var b = bytes(arena, "abd");
            assertTrue(Cstring.memcmp(a, b, 3L) < 0);
            assertEquals(0, Cstring.memcmp(a, b, 2L));
            assertEquals(0, Cstring.memcmp(a, b, 0L));
            assertTrue(Cstring.memcmp(arena.allocateFrom(ValueLayout.JAVA_BYTE, (byte) 0x80), a, 1L) > 0); // unsigned
            assertThrows(IllegalArgumentException.class, () -> Cstring.memcmp(a, b, 4L));
        }
    }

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
    void strcollOrders() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertTrue(Cstring.strcoll(arena.allocateFrom("a"), arena.allocateFrom("b")) < 0);
            assertEquals(0, Cstring.strcoll(arena, "x", "x"));
            assertTrue(Cstring.strcoll(arena, "b", "a") > 0);
            assertThrows(IllegalArgumentException.class,
                         () -> Cstring.strcoll(bytes(arena, "x"), arena.allocateFrom("x")));
        }
    }

    @Test
    void strncmpComparesAtMostN() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(0, Cstring.strncmp(bytes(arena, "abcX"), bytes(arena, "abcY"), 3L));
            assertTrue(Cstring.strncmp(bytes(arena, "abcX"), bytes(arena, "abcY"), 4L) < 0);
            assertEquals(0, Cstring.strncmp(arena.allocateFrom("ab"), arena.allocateFrom("ab"), 100L));
            assertThrows(IllegalArgumentException.class,
                         () -> Cstring.strncmp(bytes(arena, "abc"), bytes(arena, "abc"), 4L));
        }
    }

    @Test
    void strxfrmTransforms() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var a = arena.allocateFrom("apple");
            final var b = arena.allocateFrom("banana");
            final long na = Cstring.strxfrm(MemorySegment.NULL, a, 0L) + 1L;
            final long nb = Cstring.strxfrm(MemorySegment.NULL, b, 0L) + 1L;
            final var ta = arena.allocate(na);
            final var tb = arena.allocate(nb);
            assertEquals(na - 1L, Cstring.strxfrm(ta, a, na));
            assertEquals(nb - 1L, Cstring.strxfrm(tb, b, nb));
            assertEquals(Integer.signum(Cstring.strcoll(a, b)), Integer.signum(Cstring.strcmp(ta, tb)));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strxfrm(MemorySegment.NULL, a, 1L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strxfrm(arena.allocate(1L), a, 2L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strxfrm(a, a, 2L));
        }
    }

    // ---------------------------------------------------------------------------------------------------------- search

    @Test
    void memchrLocates() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = bytes(arena, "abcabc");
            assertEquals(2L, offset(s, Cstring.memchr(s, 'c', 6L)));
            assertEquals(MemorySegment.NULL, Cstring.memchr(s, 'c', 2L));
            assertEquals(MemorySegment.NULL, Cstring.memchr(s, 'c', 0L));
            assertEquals(1L, offset(s, Cstring.memchr(s, 'b', 1000L))); // stops at the match
            assertThrows(IllegalArgumentException.class, () -> Cstring.memchr(s, 'z', 7L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memchr(MemorySegment.NULL, 'a', 0L));
        }
    }

    @Test
    void strchrAndStrrchrLocate() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("a/b/c");
            assertEquals(1L, offset(s, Cstring.strchr(s, '/')));
            assertEquals(3L, offset(s, Cstring.strrchr(s, '/')));
            assertEquals(5L, offset(s, Cstring.strchr(s, 0)));
            assertEquals(5L, offset(s, Cstring.strrchr(s, 0)));
            assertEquals(MemorySegment.NULL, Cstring.strchr(s, 'z'));
            assertEquals(MemorySegment.NULL, Cstring.strrchr(s, 'z'));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strchr(bytes(arena, "a"), 'a'));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strrchr(MemorySegment.NULL, 'a'));
        }
    }

    @Test
    void strspnAndStrcspnMeasure() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("123abc");
            assertEquals(3L, Cstring.strspn(s, arena.allocateFrom("0123456789")));
            assertEquals(3L, Cstring.strcspn(s, arena.allocateFrom("abc")));
            assertEquals(6L, Cstring.strcspn(s, arena.allocateFrom("xyz")));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strspn(s, bytes(arena, "1")));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strcspn(MemorySegment.NULL, s));
        }
    }

    @Test
    void strpbrkAndStrstrLocate() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("hello, world");
            assertEquals(4L, offset(s, Cstring.strpbrk(s, arena.allocateFrom("ow"))));
            assertEquals(MemorySegment.NULL, Cstring.strpbrk(s, arena.allocateFrom("xyz")));
            assertEquals(7L, offset(s, Cstring.strstr(s, arena.allocateFrom("world"))));
            assertEquals(0L, offset(s, Cstring.strstr(s, arena.allocateFrom(""))));
            assertEquals(MemorySegment.NULL, Cstring.strstr(s, arena.allocateFrom("xyz")));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strstr(s, bytes(arena, "w")));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strpbrk(MemorySegment.NULL, s));
        }
    }

    @Test
    void strtokSplits() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            // the example of C23 7.26.5.9
            final var str = arena.allocateFrom("?a???b,,,#c");
            var t = Cstring.strtok(str, arena.allocateFrom("?"));
            assertEquals("a", str.asSlice(offset(str, t)).getString(0L));
            t = Cstring.strtok(MemorySegment.NULL, arena.allocateFrom(","));
            assertEquals("??b", str.asSlice(offset(str, t)).getString(0L));
            t = Cstring.strtok(MemorySegment.NULL, arena.allocateFrom("#,"));
            assertEquals("c", str.asSlice(offset(str, t)).getString(0L));
            assertEquals(MemorySegment.NULL, Cstring.strtok(MemorySegment.NULL, arena.allocateFrom("?")));
            // checks
            assertThrows(IllegalArgumentException.class, () -> Cstring.strtok(bytes(arena, "a"), str));
            assertThrows(IllegalArgumentException.class,
                         () -> Cstring.strtok(arena.allocateFrom("a").asReadOnly(), arena.allocateFrom(",")));
            assertThrows(IllegalArgumentException.class, () -> Cstring.strtok(str, str));
            // another thread
            final var comma = Arena.ofAuto().allocateFrom(","); // readable from another thread
            final var error = new Throwable[1];
            final var thread = Thread.ofPlatform().start(() -> {
                try {
                    Cstring.strtok(MemorySegment.NULL, comma);
                } catch (final Throwable th) {
                    error[0] = th;
                }
            });
            thread.join();
            assertTrue(error[0] instanceof WrongThreadException, String.valueOf(error[0]));
            assertTrue(error[0].getMessage().contains("strtok"), error[0].getMessage());
        }
        // the segment of the first call is closed
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalStateException.class,
                         () -> Cstring.strtok(MemorySegment.NULL, arena.allocateFrom(",")));
        }
    }

    // --------------------------------------------------------------------------------------------------- miscellaneous

    @Test
    void memsetFills() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(4L);
            assertEquals(s.address(), Cstring.memset(s, 0x1FF, 3L).address()); // converted to unsigned char
            assertArrayEquals(new byte[] {-1, -1, -1, 0}, s.toArray(ValueLayout.JAVA_BYTE));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memset(s, 0, 5L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memset(s.asReadOnly(), 0, 1L));
            assertThrows(IllegalArgumentException.class, () -> Cstring.memset(MemorySegment.NULL, 0, 0L));
        }
    }

    @Test
    void memset_explicitFills() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(4L);
            assertThrows(IllegalArgumentException.class, () -> Cstring.memset_explicit(s, 0, 5L));
            Assumptions.assumeTrue(Handles.available("memset_explicit"));
            s.fill((byte) 'x');
            assertEquals(s.address(), Cstring.memset_explicit(s, 0, 4L).address());
            assertArrayEquals(new byte[4], s.toArray(ValueLayout.JAVA_BYTE));
        }
    }

    @Test
    void strerrorDescribes() throws Throwable {
        final var message = Cstring.strerror(2);
        assertFalse(message.getString(0L).isBlank()); // ENOENT
    }

    // ----------------------------------------------------------------------------------------------------- Java forms

    @Test
    void strlenJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(5L, Cstring.strlen(arena, "hello"));
        }
        assertEquals(0L, Cstring.strlen(""));
        assertEquals(2L, Cstring.strlen("\u00e9")); // two bytes in UTF-8
        assertThrows(NullPointerException.class, () -> Cstring.strlen((String) null));
    }

    @Test
    void strcmpJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertTrue(Cstring.strcmp(arena, "a", "b") < 0);
        }
        assertEquals(0, Cstring.strcmp("x", "x"));
        assertTrue(Cstring.strcmp("b", "a") > 0);
    }

    @Test
    void strncmpJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(0, Cstring.strncmp(arena, "abcx", "abcy", 3L));
        }
        assertTrue(Cstring.strncmp("abcx", "abcy", 4L) < 0);
    }

    @Test
    void strcollJava() throws Throwable {
        assertEquals(0, Cstring.strcoll("x", "x"));
        assertTrue(Cstring.strcoll("a", "b") < 0);
    }

    @Test
    void strxfrmJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var ta = Cstring.strxfrm(arena, "apple");
            final var tb = Cstring.strxfrm(arena, "banana");
            assertEquals(Integer.signum(Cstring.strcoll("apple", "banana")),
                         Integer.signum(Cstring.strcmp(arena.allocateFrom(ta), arena.allocateFrom(tb))));
        }
        assertEquals(Cstring.strxfrm("abc"), Cstring.strxfrm("abc"));
    }

    @Test
    void strchrJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals("llo, world", Cstring.strchr(arena, "hello, world", 'l'));
        }
        assertEquals("", Cstring.strchr("abc", 0));
        assertNull(Cstring.strchr("abc", 'z'));
    }

    @Test
    void strrchrJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals("ld", Cstring.strrchr(arena, "hello, world", 'l'));
        }
        assertNull(Cstring.strrchr("abc", 'z'));
    }

    @Test
    void strpbrkJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(", world", Cstring.strpbrk(arena, "hello, world", " ,"));
        }
        assertNull(Cstring.strpbrk("abc", "xyz"));
    }

    @Test
    void strstrJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals("world", Cstring.strstr(arena, "hello, world", "wor"));
        }
        assertEquals("abc", Cstring.strstr("abc", ""));
        assertNull(Cstring.strstr("abc", "abd"));
    }

    @Test
    void strspnJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(3L, Cstring.strspn(arena, "abcdef", "cba"));
        }
        assertEquals(0L, Cstring.strspn("abc", "x"));
    }

    @Test
    void strcspnJava() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(3L, Cstring.strcspn(arena, "abcdef", "fed"));
        }
        assertEquals(3L, Cstring.strcspn("abc", "x"));
    }
}
