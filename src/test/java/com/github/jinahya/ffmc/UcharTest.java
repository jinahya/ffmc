package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.uchar.macro._Values;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import com.github.jinahya.ffmc.stddef.type._T_size_t;
import com.github.jinahya.ffmc.uchar.type._T_mbstate_t;

import static java.lang.foreign.ValueLayout.JAVA_BYTE;
import static java.lang.foreign.ValueLayout.JAVA_CHAR;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link Uchar}; the conversions of non-ASCII characters only in a UTF-8 locale.
 */
class UcharTest {

    /**
     * {@code (size_t)-1}; an encoding error.
     */
    private static final long ERROR = _T_size_t.MAX;

    /**
     * {@code (size_t)-2}; an incomplete multibyte character.
     */
    private static final long INCOMPLETE = _T_size_t.MAX - 1L;

    /**
     * {@code (size_t)-3}; a stored character which consumed no input.
     */
    private static final long PENDING = _T_size_t.MAX - 2L;

    /**
     * U+1F600, in UTF-8.
     */
    private static final byte[] GRINNING = {(byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80};

    private static int mbLenMax() {
        return _Values.require("MB_LEN_MAX").mbLenMax;
    }

    /**
     * Assumes {@code c32rtomb} is available, and the current C locale is a UTF-8 one; by converting {@code U+00E9}.
     */
    private static void assumeUtf8() throws Throwable {
        Assumptions.assumeTrue(Handles.available("c32rtomb"), "c32rtomb is not available");
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(mbLenMax());
            final long n = Uchar.c32rtomb(s, 0xE9, arena.allocate(_T_mbstate_t.layout()));
            Assumptions.assumeTrue(
                    n == 2L && s.get(JAVA_BYTE, 0L) == (byte) 0xC3 && s.get(JAVA_BYTE, 1L) == (byte) 0xA9,
                    "not a UTF-8 locale");
        }
    }

    private static MemorySegment bytes(final Arena arena, final byte... bytes) {
        return arena.allocate(bytes.length).copyFrom(MemorySegment.ofArray(bytes));
    }

    // ---------------------------------------------------------------------------------------------------- mbstate_t

    @Test
    void mbstate_t() {
        final var libc = Libc.CURRENT;
        Assumptions.assumeTrue(libc.isPresent());
        final var layout = _T_mbstate_t.layout();
        switch (libc.get()) {
            case GLIBC, MUSL -> {
                assertEquals(8L, layout.byteSize());
                assertEquals(4L, layout.byteAlignment());
            }
            case DARWIN -> {
                assertEquals(128L, layout.byteSize());
                assertEquals(8L, layout.byteAlignment());
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ mbrtoc*

    @Test
    void mbrtoc32_ascii() throws Throwable {
        Assumptions.assumeTrue(Handles.available("mbrtoc32"));
        try (var arena = Arena.ofConfined()) {
            final var pc32 = arena.allocate(JAVA_INT);
            final var ps = arena.allocate(_T_mbstate_t.layout());
            final var s = arena.allocateFrom("A");
            assertEquals(1L, Uchar.mbrtoc32(pc32, s, s.byteSize(), ps));
            assertEquals('A', pc32.get(JAVA_INT, 0L));
            assertEquals(0L, Uchar.mbrtoc32(pc32, s.asSlice(1L), 1L, ps));
            assertEquals(0, pc32.get(JAVA_INT, 0L));
            // the internal state
            assertEquals(1L, Uchar.mbrtoc32(MemorySegment.NULL, s, 1L, MemorySegment.NULL));
            // s of NULL; pc32 and n are ignored
            assertEquals(0L, Uchar.mbrtoc32(MemorySegment.NULL, MemorySegment.NULL, 0L, ps));
        }
    }

    @Test
    void mbrtoc32_utf8() throws Throwable {
        assumeUtf8();
        Assumptions.assumeTrue(Handles.available("mbrtoc32"));
        try (var arena = Arena.ofConfined()) {
            final var pc32 = arena.allocate(JAVA_INT);
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(2L, Uchar.mbrtoc32(pc32, bytes(arena, (byte) 0xC3, (byte) 0xA9), 2L, ps));
            assertEquals(0xE9, pc32.get(JAVA_INT, 0L));
            assertEquals(4L, Uchar.mbrtoc32(pc32, bytes(arena, GRINNING), 4L, ps));
            assertEquals(0x1F600, pc32.get(JAVA_INT, 0L));
            // incomplete, then completed with the state
            assertEquals(INCOMPLETE, Uchar.mbrtoc32(pc32, bytes(arena, (byte) 0xC3), 1L, ps));
            assertEquals(1L, Uchar.mbrtoc32(pc32, bytes(arena, (byte) 0xA9), 1L, ps));
            assertEquals(0xE9, pc32.get(JAVA_INT, 0L));
            // an encoding error
            assertEquals(ERROR, Uchar.mbrtoc32(pc32, bytes(arena, (byte) 0xFF), 1L, ps));
        }
    }

    @Test
    void mbrtoc16_utf8() throws Throwable {
        assumeUtf8();
        Assumptions.assumeTrue(Handles.available("mbrtoc16"));
        try (var arena = Arena.ofConfined()) {
            final var pc16 = arena.allocate(JAVA_CHAR);
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(2L, Uchar.mbrtoc16(pc16, bytes(arena, (byte) 0xC3, (byte) 0xA9), 2L, ps));
            assertEquals('é', pc16.get(JAVA_CHAR, 0L));
            // a surrogate pair; the low surrogate consumes no input
            final var s = bytes(arena, GRINNING[0], GRINNING[1], GRINNING[2], GRINNING[3], (byte) 0);
            assertEquals(4L, Uchar.mbrtoc16(pc16, s, 4L, ps));
            assertEquals('\uD83D', pc16.get(JAVA_CHAR, 0L));
            assertEquals(PENDING, Uchar.mbrtoc16(pc16, s.asSlice(4L), 1L, ps));
            assertEquals('\uDE00', pc16.get(JAVA_CHAR, 0L));
            assertEquals(0L, Uchar.mbrtoc16(pc16, s.asSlice(4L), 1L, ps));
            assertEquals(ERROR, Uchar.mbrtoc16(pc16, bytes(arena, (byte) 0xFF), 1L, ps));
        }
    }

    @Test
    void mbrtoc8_utf8() throws Throwable {
        assumeUtf8();
        Assumptions.assumeTrue(Handles.available("mbrtoc8"));
        try (var arena = Arena.ofConfined()) {
            final var pc8 = arena.allocate(JAVA_BYTE);
            final var ps = arena.allocate(_T_mbstate_t.layout());
            final var s = bytes(arena, (byte) 'A', (byte) 0xC3, (byte) 0xA9, (byte) 0);
            assertEquals(1L, Uchar.mbrtoc8(pc8, s, 4L, ps));
            assertEquals((byte) 'A', pc8.get(JAVA_BYTE, 0L));
            assertEquals(2L, Uchar.mbrtoc8(pc8, s.asSlice(1L), 3L, ps));
            assertEquals((byte) 0xC3, pc8.get(JAVA_BYTE, 0L));
            assertEquals(PENDING, Uchar.mbrtoc8(pc8, s.asSlice(3L), 1L, ps));
            assertEquals((byte) 0xA9, pc8.get(JAVA_BYTE, 0L));
            assertEquals(0L, Uchar.mbrtoc8(pc8, s.asSlice(3L), 1L, ps));
        }
    }

    @Test
    void mbrtoc_iae() {
        try (var arena = Arena.ofConfined()) {
            final var ps = arena.allocate(_T_mbstate_t.layout());
            final var s = arena.allocateFrom("A");
            final var unterminated = bytes(arena, (byte) 'A');
            final var pc32 = arena.allocate(JAVA_INT);
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc32(pc32, s, -1L, ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc32(pc32, unterminated, 2L, ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc32(pc32.asSlice(1L), s, 2L, ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc16(arena.allocate(1L), s, 2L, ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc8(arena.allocate(0L), s, 2L, ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc32(pc32, s, 2L, ps.asSlice(1L)));
            // read-only outputs
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc32(pc32.asReadOnly(), s, 2L, ps));
            assertThrows(IllegalArgumentException.class,
                         () -> Uchar.mbrtoc16(arena.allocate(JAVA_CHAR).asReadOnly(), s, 2L, ps));
            assertThrows(IllegalArgumentException.class,
                         () -> Uchar.mbrtoc8(arena.allocate(JAVA_BYTE).asReadOnly(), s, 2L, ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.mbrtoc32(pc32, s, 2L, ps.asReadOnly()));
            assertThrows(NullPointerException.class, () -> Uchar.mbrtoc32(null, s, 2L, ps));
            assertThrows(NullPointerException.class, () -> Uchar.mbrtoc32(pc32, null, 2L, ps));
            assertThrows(NullPointerException.class, () -> Uchar.mbrtoc32(pc32, s, 2L, null));
        }
    }

    @Test
    void mbrtoc_readOnlyInput() throws Throwable {
        Assumptions.assumeTrue(Handles.available("mbrtoc32"));
        try (var arena = Arena.ofConfined()) {
            final var pc32 = arena.allocate(JAVA_INT);
            assertEquals(1L, Uchar.mbrtoc32(pc32, arena.allocateFrom("A").asReadOnly(), 2L,
                                            arena.allocate(_T_mbstate_t.layout())));
        }
    }

    // ------------------------------------------------------------------------------------------------------ c*rtomb

    private static byte[] stored(final MemorySegment s, final long n) {
        return s.asSlice(0L, n).toArray(JAVA_BYTE);
    }

    @Test
    void c32rtomb_ascii() throws Throwable {
        Assumptions.assumeTrue(Handles.available("c32rtomb"));
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(mbLenMax());
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(1L, Uchar.c32rtomb(s, 'A', ps));
            assertEquals((byte) 'A', s.get(JAVA_BYTE, 0L));
            assertEquals(1L, Uchar.c32rtomb(s, 0, ps));
            assertEquals(0, s.get(JAVA_BYTE, 0L));
            assertEquals(1L, Uchar.c32rtomb(s, 'B', MemorySegment.NULL));
            // s of NULL: c32rtomb(buf, U'\0', ps)
            assertEquals(1L, Uchar.c32rtomb(MemorySegment.NULL, 'A', ps));
        }
    }

    @Test
    void c32rtomb_utf8() throws Throwable {
        assumeUtf8();
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(mbLenMax());
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(4L, Uchar.c32rtomb(s, 0x1F600, ps));
            assertArrayEquals(GRINNING, stored(s, 4L));
            // 0x110000 is not rejected by every C library; glibc 2.43 stores 4 bytes for it
        }
    }

    @Test
    void c16rtomb_utf8() throws Throwable {
        assumeUtf8();
        Assumptions.assumeTrue(Handles.available("c16rtomb"));
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(mbLenMax());
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(2L, Uchar.c16rtomb(s, 'é', ps));
            assertArrayEquals(new byte[] {(byte) 0xC3, (byte) 0xA9}, stored(s, 2L));
            assertEquals(0L, Uchar.c16rtomb(s, '\uD83D', ps));
            assertEquals(4L, Uchar.c16rtomb(s, '\uDE00', ps));
            assertArrayEquals(GRINNING, stored(s, 4L));
        }
    }

    @Test
    void c8rtomb_utf8() throws Throwable {
        assumeUtf8();
        Assumptions.assumeTrue(Handles.available("c8rtomb"));
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(mbLenMax());
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(1L, Uchar.c8rtomb(s, (byte) 'A', ps));
            assertEquals((byte) 'A', s.get(JAVA_BYTE, 0L));
            assertEquals(0L, Uchar.c8rtomb(s, (byte) 0xC3, ps));
            assertEquals(2L, Uchar.c8rtomb(s, (byte) 0xA9, ps));
            assertArrayEquals(new byte[] {(byte) 0xC3, (byte) 0xA9}, stored(s, 2L));
        }
    }

    @Test
    void crtomb_iae() {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(mbLenMax());
            final var ps = arena.allocate(_T_mbstate_t.layout());
            final var small = arena.allocate(mbLenMax() - 1L);
            assertThrows(IllegalArgumentException.class, () -> Uchar.c32rtomb(small, 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.c16rtomb(small, 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.c8rtomb(small, (byte) 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.c32rtomb(s, 'A', ps.asSlice(1L)));
            // read-only outputs
            assertThrows(IllegalArgumentException.class, () -> Uchar.c32rtomb(s.asReadOnly(), 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.c16rtomb(s.asReadOnly(), 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.c8rtomb(s.asReadOnly(), (byte) 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Uchar.c32rtomb(s, 'A', ps.asReadOnly()));
            assertThrows(NullPointerException.class, () -> Uchar.c32rtomb(null, 'A', ps));
            assertThrows(NullPointerException.class, () -> Uchar.c32rtomb(s, 'A', null));
        }
    }

    @Test
    void outputIsCheckedEvenWithNullInput() {
        try (var arena = java.lang.foreign.Arena.ofConfined()) {
            final var readOnly = arena.allocate(4L).asReadOnly();
            assertThrows(IllegalArgumentException.class,
                         () -> Uchar.mbrtoc16(readOnly, MemorySegment.NULL, 0L, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Uchar.mbrtoc8(readOnly, MemorySegment.NULL, 0L, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Uchar.mbrtoc16(arena.allocate(1L), MemorySegment.NULL, 0L, MemorySegment.NULL));
        }
    }
}
