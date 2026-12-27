package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stdio.macro._M_stderr;
import com.github.jinahya.ffmc.stdlib.macro._M_MB_CUR_MAX;
import com.github.jinahya.ffmc.wchar.macro._M_WEOF;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.List;
import com.github.jinahya.ffmc.wchar.type._T_wint_t;
import com.github.jinahya.ffmc.stddef.type._T_size_t;
import com.github.jinahya.ffmc.wchar.type._T_mbstate_t;
import com.github.jinahya.ffmc.wchar.type._T_wchar_t;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class WcharTest {

    private static final long W = Handles.WCHAR_T.byteSize();

    private static final long SIZE_MAX = _T_size_t.MAX;

    /**
     * {@code (size_t)-2}.
     */
    private static final long SIZE_MAX_1 = _T_size_t.MAX - 1L;

    private static long index(final MemorySegment result, final MemorySegment s) {
        return (result.address() - s.address()) / W;
    }

    private static MemorySegment tmpfile() throws Throwable {
        final var stream = Stdio.tmpfile();
        assertNotEquals(MemorySegment.NULL, stream);
        return stream;
    }

    private static void assumeMultibyteLocale() throws Throwable {
        assumeTrue(_M_MB_CUR_MAX.value() > 1L, "not a multibyte locale");
    }

    private static int errno(final MemorySegment state) {
        return (int) Linker.Option.captureStateLayout()
                .varHandle(MemoryLayout.PathElement.groupElement("errno")).get(state, 0L);
    }

    // ------------------------------------------------------------------------------------------------- types, helpers

    @Test
    void rejectsEmbeddedNul() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class, () -> _T_wchar_t.allocateFrom(arena, "a\0b"));
        }
    }

    @Test
    void rejectsInvalidScanDestinations() {
        try (var arena = Arena.ofConfined()) {
            final var value = arena.allocate(4L);
            for (final Object arg : new Object[]{1, "text", MemorySegment.NULL, MemorySegment.ofArray(new byte[4]),
                                                value.asReadOnly(), value.asSlice(0L, 0L)}) {
                // Empty input prevents a native write even if the check regresses.
                assertThrows(IllegalArgumentException.class, () -> Wchar.swscanf(arena, "", "%d", arg));
            }
        }
    }

    @Test
    void allFunctionsAreAvailable() {
        for (final var name : List.of(
                "fwprintf", "fwscanf", "swprintf", "swscanf", "wprintf", "wscanf", "fgetwc", "fgetws", "fputwc",
                "fputws", "fwide", "getwc", "getwchar", "putwc", "putwchar", "ungetwc", "wcstod", "wcstof", "wcstol",
                "wcstoll", "wcstoul", "wcstoull", "wcscpy", "wcsncpy", "wmemcpy", "wmemmove", "wcscat", "wcsncat",
                "wcscmp", "wcscoll", "wcsncmp", "wcsxfrm", "wmemcmp", "wcschr", "wcscspn", "wcspbrk", "wcsrchr",
                "wcsspn", "wcsstr", "wcstok", "wmemchr", "wcslen", "wmemset", "wcsftime", "btowc", "wctob",
                "mbsinit", "mbrlen", "mbrtowc", "wcrtomb", "mbsrtowcs", "wcsrtombs")) {
            assertTrue(Handles.available(name), name);
        }
    }

    @Test
    void types() {
        assertEquals(4L, W);
        assertEquals(4L, _T_wint_t.LAYOUT.byteSize());
        assertEquals(-1, _M_WEOF.VALUE);
        final var mbstate = _T_mbstate_t.layout();
        assertTrue(mbstate.byteSize() == 8L || mbstate.byteSize() == 128L, "mbstate_t: " + mbstate);
    }

    @Test
    void allocateFromAndGetString() {
        try (var arena = Arena.ofConfined()) {
            final var s = _T_wchar_t.allocateFrom(arena, "aé😀");
            assertEquals(4L * W, s.byteSize());
            assertEquals(0x1F600, s.get(ValueLayout.JAVA_INT, 2L * W));
            assertEquals(0, s.get(ValueLayout.JAVA_INT, 3L * W));
            assertEquals("aé😀", _T_wchar_t.getString(s));
            assertThrows(IllegalArgumentException.class, () -> _T_wchar_t.getString(s.asSlice(0L, 3L * W)));
            assertThrows(IllegalArgumentException.class, () -> _T_wchar_t.getString(MemorySegment.NULL));
        }
    }

    // ----------------------------------------------------------------------------------------- formatted input/output

    @Test
    void fwprintfAndFwscanf() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = tmpfile();
            try {
                assertEquals(6, Wchar.fwprintf(arena, stream, "%d %ls", 42, _T_wchar_t.allocateFrom(arena, "abc")));
                assertEquals(6, Wchar.fwprintf(stream, _T_wchar_t.allocateFrom(arena, "%d %ls"), 43,
                                               _T_wchar_t.allocateFrom(arena, "def")));
                Stdio.rewind(stream);
                final var i = arena.allocate(ValueLayout.JAVA_INT);
                final var j = arena.allocate(ValueLayout.JAVA_INT);
                final var s = arena.allocate(W * 8L);
                assertEquals(2, Wchar.fwscanf(arena, stream, "%d %3ls", i, s));
                assertEquals(42, i.get(ValueLayout.JAVA_INT, 0L));
                assertEquals("abc", _T_wchar_t.getString(s));
                assertEquals(1, Wchar.fwscanf(stream, _T_wchar_t.allocateFrom(arena, "%d"), j));
                assertEquals(43, j.get(ValueLayout.JAVA_INT, 0L));
                assertThrows(IllegalArgumentException.class,
                             () -> Wchar.fwscanf(arena, stream, "%d", i.asReadOnly()));
                assertThrows(IllegalArgumentException.class, () -> Wchar.fwprintf(arena, stream, "%ls", "abc"));
            } finally {
                Stdio.fclose(stream);
            }
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.fwprintf(_M_stderr.value(), arena.allocate(W)
                                 .fill((byte) 1)));
        }
    }

    @Test
    void swprintf() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(W * 16L);
            final var x = _T_wchar_t.allocateFrom(arena, "x");
            assertEquals("42-x", Wchar.swprintf(arena, 16L, "%d-%ls", 42, x));
            assertEquals("42-x", Wchar.swprintf(16L, "%d-%ls", 42, x));
            assertEquals(2, Wchar.swprintf(s, 16L, _T_wchar_t.allocateFrom(arena, "%lc%lc"), (int) 'a', (int) 'b'));
            assertEquals("ab", _T_wchar_t.getString(s));
            assertTrue(Wchar.swprintf(s, 3L, _T_wchar_t.allocateFrom(arena, "%d"), 12345) < 0); // does not fit
            assertNull(Wchar.swprintf(arena, 3L, "%d", 12345)); // does not fit
            assertNull(Wchar.swprintf(3L, "%d", 12345));
            assertThrows(IllegalArgumentException.class, () -> Wchar.swprintf(arena, 16L, "%ls", "abc"));
            assertThrows(IllegalArgumentException.class, () -> Wchar.swprintf(s, 17L, x));
            assertThrows(IllegalArgumentException.class, () -> Wchar.swprintf(s.asReadOnly(), 16L, x));
            assertThrows(IllegalArgumentException.class, () -> Wchar.swprintf(s, -1L, x));
            assertThrows(IllegalArgumentException.class, () -> Wchar.swprintf(MemorySegment.NULL, 0L, x));
        }
    }

    @Test
    void swscanf() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var i = arena.allocate(ValueLayout.JAVA_INT);
            final var j = arena.allocate(ValueLayout.JAVA_INT);
            assertEquals(2, Wchar.swscanf(arena, "12 34", "%d %d", i, j));
            assertEquals(12, i.get(ValueLayout.JAVA_INT, 0L));
            assertEquals(34, j.get(ValueLayout.JAVA_INT, 0L));
            assertEquals(1, Wchar.swscanf(_T_wchar_t.allocateFrom(arena, "56"), _T_wchar_t.allocateFrom(arena, "%d"), i));
            assertEquals(56, i.get(ValueLayout.JAVA_INT, 0L));
            assertEquals(-1, Wchar.swscanf(arena, "", "%d", i)); // EOF
            assertThrows(IllegalArgumentException.class, () -> Wchar.swscanf(arena, "1", "%d", i.asReadOnly()));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.swscanf(arena.allocate(W).fill((byte) 1), _T_wchar_t.allocateFrom(arena, "%d"), i));
        }
    }

    @Test
    void wprintfAndWscanfCheckArguments() {
        // not invoked: wprintf would orient C's stdout, and wscanf reads stdin
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class, () -> Wchar.wprintf(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wprintf(arena.allocate(W).fill((byte) 1)));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wprintf(arena, "%ls", "abc"));
            assertThrows(NullPointerException.class, () -> Wchar.wprintf((Arena) null, "x"));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wscanf(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.wscanf(arena, "%d", arena.allocate(4L).asReadOnly()));
            assertThrows(NullPointerException.class, () -> Wchar.wscanf(arena, (String) null));
        }
    }

    // ------------------------------------------------------------------------------------- wide character input/output

    @Test
    void wideCharacterIo() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = tmpfile();
            try {
                assertEquals(0, Wchar.fwide(stream, 0));
                assertTrue(Wchar.fwide(stream, 1) > 0);
                assertTrue(Wchar.fwide(stream, -1) > 0); // unchanged once determined
                assertEquals('A', Wchar.fputwc('A', stream));
                assertEquals('B', Wchar.putwc('B', stream));
                assertTrue(Wchar.fputws(arena, "CD\nEF", stream) >= 0);
                assertTrue(Wchar.fputws(_T_wchar_t.allocateFrom(arena, "G"), stream) >= 0);
                Stdio.rewind(stream);
                assertEquals('A', Wchar.fgetwc(stream));
                assertEquals('B', Wchar.getwc(stream));
                assertEquals('X', Wchar.ungetwc('X', stream));
                assertEquals('X', Wchar.fgetwc(stream));
                assertEquals(_M_WEOF.VALUE, Wchar.ungetwc(_M_WEOF.VALUE, stream));
                final var s = arena.allocate(W * 8L);
                assertEquals(s.address(), Wchar.fgetws(s, 8, stream).address());
                assertEquals("CD\n", _T_wchar_t.getString(s));
                assertEquals(s.address(), Wchar.fgetws(s, 2, stream).address());
                assertEquals("E", _T_wchar_t.getString(s));
                assertEquals(s.address(), Wchar.fgetws(s, 8, stream).address());
                assertEquals("FG", _T_wchar_t.getString(s));
                assertEquals(MemorySegment.NULL, Wchar.fgetws(s, 8, stream));
                assertEquals(_M_WEOF.VALUE, Wchar.fgetwc(stream));
                assertThrows(IllegalArgumentException.class, () -> Wchar.fgetws(s, 9, stream));
                assertThrows(IllegalArgumentException.class, () -> Wchar.fgetws(s, 0, stream));
                assertThrows(IllegalArgumentException.class, () -> Wchar.fgetws(s.asReadOnly(), 8, stream));
            } finally {
                Stdio.fclose(stream);
            }
            final var bytes = tmpfile();
            try {
                assertTrue(Wchar.fwide(bytes, -1) < 0);
            } finally {
                Stdio.fclose(bytes);
            }
        }
    }

    @Test
    void wideCharacterIoRejectsNullStream() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class, () -> Wchar.fgetwc(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.getwc(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.fputwc('a', MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.putwc('a', MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.fwide(MemorySegment.NULL, 0));
            assertThrows(IllegalArgumentException.class, () -> Wchar.ungetwc('a', MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.fgetws(arena.allocate(W * 2L), 2, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.fputws(arena.allocate(W).fill((byte) 1), _M_stderr.value()));
        }
    }

    @Test
    void multibyteIo() throws Throwable {
        assumeMultibyteLocale();
        try (var arena = Arena.ofConfined()) {
            final var stream = tmpfile();
            try {
                assertTrue(Wchar.fputws(arena, "é😀", stream) >= 0);
                Stdio.rewind(stream);
                assertEquals(0xE9, Wchar.fgetwc(stream));
                assertEquals(0x1F600, Wchar.fgetwc(stream));
            } finally {
                Stdio.fclose(stream);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------- numeric conversion

    @Test
    void wcstod() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var nptr = _T_wchar_t.allocateFrom(arena, " 1.5x");
            final var endptr = arena.allocate(ValueLayout.ADDRESS);
            assertEquals(1.5d, Wchar.wcstod(nptr, endptr));
            assertEquals(4L, index(endptr.get(ValueLayout.ADDRESS, 0L), nptr));
            assertEquals(1.5f, Wchar.wcstof(nptr, MemorySegment.NULL));
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            assertEquals(Double.POSITIVE_INFINITY, Wchar.wcstod(_T_wchar_t.allocateFrom(arena, "1e999"),
                                                                 MemorySegment.NULL, state));
            assertEquals(34, errno(state)); // ERANGE
            assertEquals(Float.POSITIVE_INFINITY, Wchar.wcstof(_T_wchar_t.allocateFrom(arena, "1e99"),
                                                                MemorySegment.NULL, state));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstod(nptr, endptr.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstod(nptr, arena.allocate(1L)));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstod(nptr.asSlice(0L, W), endptr));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.wcstod(nptr, endptr, state.asReadOnly()));
        }
    }

    @Test
    void wcstolFamily() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var nptr = _T_wchar_t.allocateFrom(arena, "-0x1F!");
            final var endptr = arena.allocate(ValueLayout.ADDRESS);
            assertEquals(-31L, Wchar.wcstol(nptr, endptr, 0));
            assertEquals(5L, index(endptr.get(ValueLayout.ADDRESS, 0L), nptr));
            assertEquals(-31L, Wchar.wcstoll(nptr, MemorySegment.NULL, 16));
            assertEquals(-31L, Wchar.wcstoull(nptr, MemorySegment.NULL, 16));
            assertEquals(-31L, Wchar.wcstoul(nptr, MemorySegment.NULL, 16)); // 8-byte long
            final var state = arena.allocate(Linker.Option.captureStateLayout());
            final var big = _T_wchar_t.allocateFrom(arena, "99999999999999999999999");
            assertEquals(Long.MAX_VALUE, Wchar.wcstoll(big, MemorySegment.NULL, 10, state));
            assertEquals(34, errno(state));
            assertEquals(-1L, Wchar.wcstoull(big, MemorySegment.NULL, 10, state));
            assertEquals(34, errno(state));
            assertEquals(Long.MAX_VALUE, Wchar.wcstol(big, MemorySegment.NULL, 10, state));
            assertEquals(-1L, Wchar.wcstoul(big, MemorySegment.NULL, 10, state));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstol(nptr, endptr.asReadOnly(), 10));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstoll(MemorySegment.NULL, endptr, 10));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.wcstoul(nptr, endptr, 10, arena.allocate(1L)));
        }
    }

    // --------------------------------------------------------------------------------------------------------- copying

    @Test
    void wcscpy() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s2 = _T_wchar_t.allocateFrom(arena, "abc");
            final var s1 = arena.allocate(W * 4L);
            assertEquals(s1.address(), Wchar.wcscpy(s1, s2).address());
            assertEquals("abc", _T_wchar_t.getString(s1));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscpy(arena.allocate(W * 3L), s2));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscpy(s1.asReadOnly(), s2));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscpy(s1, s1.asSlice(W)));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscpy(s1, s2.asSlice(0L, W * 3L)));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscpy(MemorySegment.NULL, s2));
        }
    }

    @Test
    void wcsncpy() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s1 = arena.allocate(W * 5L).fill((byte) 1);
            Wchar.wcsncpy(s1, _T_wchar_t.allocateFrom(arena, "ab"), 5L);
            assertEquals("ab", _T_wchar_t.getString(s1));
            assertEquals(0, s1.get(ValueLayout.JAVA_INT, 4L * W)); // padded
            final var unterminated = arena.allocate(W * 2L).fill((byte) 0x41);
            Wchar.wcsncpy(s1, unterminated, 2L); // reads exactly n
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsncpy(s1, unterminated, 3L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsncpy(s1, unterminated, 6L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsncpy(s1.asReadOnly(), unterminated, 2L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsncpy(s1, s1.asSlice(W), 2L));
        }
    }

    @Test
    void wmemcpyAndWmemmove() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = _T_wchar_t.allocateFrom(arena, "abcdef");
            final var d = arena.allocate(W * 7L);
            Wchar.wmemcpy(d, s, 7L);
            assertEquals("abcdef", _T_wchar_t.getString(d));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemcpy(s, s.asSlice(W), 2L)); // overlap
            Wchar.wmemmove(s, s.asSlice(W), 2L);
            assertEquals("bccdef", _T_wchar_t.getString(s));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemmove(d, s, 8L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemmove(d.asReadOnly(), s, 1L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemcpy(d.asReadOnly(), s, 1L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemcpy(d, s, -1L));
            Wchar.wmemcpy(d, s, 0L);
        }
    }

    // --------------------------------------------------------------------------------------------------- concatenation

    @Test
    void wcscatAndWcsncat() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s1 = arena.allocate(W * 6L);
            Wchar.wcscpy(s1, _T_wchar_t.allocateFrom(arena, "ab"));
            Wchar.wcscat(s1, _T_wchar_t.allocateFrom(arena, "c"));
            assertEquals("abc", _T_wchar_t.getString(s1));
            Wchar.wcsncat(s1, _T_wchar_t.allocateFrom(arena, "def"), 2L);
            assertEquals("abcde", _T_wchar_t.getString(s1));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscat(s1, _T_wchar_t.allocateFrom(arena, "f")));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsncat(s1, _T_wchar_t.allocateFrom(arena, "f"), 1L));
            Wchar.wcsncat(s1, _T_wchar_t.allocateFrom(arena, "f"), 0L);
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.wcsncat(s1.asReadOnly(), _T_wchar_t.allocateFrom(arena, ""), 0L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscat(s1, s1));
        }
    }

    // ------------------------------------------------------------------------------------------------------ comparison

    @Test
    void comparison() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var abc = _T_wchar_t.allocateFrom(arena, "abc");
            final var abd = _T_wchar_t.allocateFrom(arena, "abd");
            assertTrue(Wchar.wcscmp(abc, abd) < 0);
            assertEquals(0, Wchar.wcscmp(abc, _T_wchar_t.allocateFrom(arena, "abc")));
            assertTrue(Wchar.wcscoll(abd, abc) > 0);
            assertEquals(0, Wchar.wcscoll(arena, "x", "x"));
            assertEquals(0, Wchar.wcsncmp(abc, abd, 2L));
            assertTrue(Wchar.wcsncmp(abc, abd, 3L) < 0);
            assertEquals(0, Wchar.wmemcmp(abc, abd, 2L));
            assertTrue(Wchar.wmemcmp(abd, abc, 3L) > 0);
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemcmp(abc, abd, 5L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcscmp(abc.asSlice(0L, W), abd));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsncmp(abc.asSlice(0L, W), abd, 2L));
            Wchar.wcsncmp(abc.asSlice(0L, W), abd, 1L);
        }
    }

    @Test
    void wcsxfrm() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s2 = _T_wchar_t.allocateFrom(arena, "abc");
            final long length = Wchar.wcsxfrm(MemorySegment.NULL, s2, 0L);
            final var s1 = arena.allocate(W * (length + 1L));
            assertEquals(length, Wchar.wcsxfrm(s1, s2, length + 1L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsxfrm(MemorySegment.NULL, s2, 1L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsxfrm(s1.asReadOnly(), s2, 1L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsxfrm(s1, s2, length + 2L));
        }
    }

    // ---------------------------------------------------------------------------------------------------------- search

    @Test
    void search() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = _T_wchar_t.allocateFrom(arena, "abcabc");
            assertEquals(1L, index(Wchar.wcschr(s, 'b'), s));
            assertEquals(6L, index(Wchar.wcschr(s, 0), s));
            assertEquals(MemorySegment.NULL, Wchar.wcschr(s, 'z'));
            assertEquals(4L, index(Wchar.wcsrchr(s, 'b'), s));
            assertEquals(2L, Wchar.wcscspn(s, _T_wchar_t.allocateFrom(arena, "c")));
            assertEquals(2L, Wchar.wcsspn(s, _T_wchar_t.allocateFrom(arena, "ba")));
            assertEquals(2L, index(Wchar.wcspbrk(s, _T_wchar_t.allocateFrom(arena, "xc")), s));
            assertEquals(MemorySegment.NULL, Wchar.wcspbrk(s, _T_wchar_t.allocateFrom(arena, "xy")));
            assertEquals(1L, index(Wchar.wcsstr(s, _T_wchar_t.allocateFrom(arena, "bca")), s));
            assertEquals(0L, index(Wchar.wcsstr(s, _T_wchar_t.allocateFrom(arena, "")), s));
            assertEquals(2L, index(Wchar.wmemchr(s, 'c', 6L), s));
            assertEquals(MemorySegment.NULL, Wchar.wmemchr(s, 'c', 2L));
            assertEquals(2L, index(Wchar.wmemchr(s.asSlice(0L, W * 3L), 'c', 100L), s)); // stops at the match
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemchr(s.asSlice(0L, W * 3L), 'z', 4L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcschr(s.asSlice(0L, W), 'a'));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsstr(s, MemorySegment.NULL));
        }
    }

    @Test
    void wcstok() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            // the example of C23 7.31.4.5.8
            final var str1 = _T_wchar_t.allocateFrom(arena, "?a???b,,,#c");
            final var str2 = _T_wchar_t.allocateFrom(arena, "\t \t");
            final var ptr1 = arena.allocate(ValueLayout.ADDRESS);
            final var ptr2 = arena.allocate(ValueLayout.ADDRESS);
            var t = Wchar.wcstok(str1, _T_wchar_t.allocateFrom(arena, "?"), ptr1);
            assertEquals("a", _T_wchar_t.getString(str1.asSlice(index(t, str1) * W)));
            t = Wchar.wcstok(MemorySegment.NULL, _T_wchar_t.allocateFrom(arena, ","), ptr1);
            assertEquals("??b", _T_wchar_t.getString(str1.asSlice(index(t, str1) * W)));
            assertEquals(MemorySegment.NULL, Wchar.wcstok(str2, _T_wchar_t.allocateFrom(arena, " \t"), ptr2));
            t = Wchar.wcstok(MemorySegment.NULL, _T_wchar_t.allocateFrom(arena, "#,"), ptr1);
            assertEquals("c", _T_wchar_t.getString(str1.asSlice(index(t, str1) * W)));
            assertEquals(MemorySegment.NULL, Wchar.wcstok(MemorySegment.NULL, _T_wchar_t.allocateFrom(arena, "?"), ptr1));
            final var s2 = _T_wchar_t.allocateFrom(arena, ",");
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstok(str1, s2, ptr1.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstok(str1, s2, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstok(str1.asReadOnly(), s2, ptr1));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcstok(str1, str1, ptr1));
        }
    }

    // --------------------------------------------------------------------------------------------------- miscellaneous

    @Test
    void wcslenAndWmemset() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = _T_wchar_t.allocateFrom(arena, "abc");
            assertEquals(3L, Wchar.wcslen(s));
            assertEquals(0L, Wchar.wcslen(_T_wchar_t.allocateFrom(arena, "")));
            Wchar.wmemset(s, 'z', 2L);
            assertEquals("zzc", _T_wchar_t.getString(s));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemset(s, 'z', 5L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wmemset(s.asReadOnly(), 'z', 1L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcslen(s.asSlice(0L, W)));
        }
    }

    // ------------------------------------------------------------------------------------------------- java forms

    @Test
    void javaFormsOfFormattedOutputAndIo() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = tmpfile();
            try {
                assertEquals(6, Wchar.fwprintf(stream, "%d %ls", 42, _T_wchar_t.allocateFrom(arena, "abc")));
                assertTrue(Wchar.fputws("\nxy\n", stream) >= 0);
                assertTrue(Wchar.fputws(arena, "z", stream) >= 0);
                Stdio.rewind(stream);
                assertEquals("42 abc\n", Wchar.fgetws(arena, 16, stream));
                assertEquals("x", Wchar.fgetws(2, stream));
                assertEquals("y\n", Wchar.fgetws(16, stream));
                assertEquals("z", Wchar.fgetws(arena, 16, stream));
                assertNull(Wchar.fgetws(arena, 16, stream));
                assertNull(Wchar.fgetws(16, stream));
                assertThrows(IllegalArgumentException.class, () -> Wchar.fwprintf(stream, "%ls", "abc"));
            } finally {
                Stdio.fclose(stream);
            }
            // not invoked: wprintf would orient C's stdout
            assertThrows(IllegalArgumentException.class, () -> Wchar.wprintf("%ls", "abc"));
            assertThrows(NullPointerException.class, () -> Wchar.wprintf((String) null));
            assertThrows(NullPointerException.class, () -> Wchar.fgetws(arena, 2, null));
        }
    }

    @Test
    void javaFormsOfNumericConversion() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals(1.5d, Wchar.wcstod(arena, " 1.5x"));
            assertEquals(1.5d, Wchar.wcstod(" 1.5x"));
            assertEquals(1.5f, Wchar.wcstof(arena, " 1.5x"));
            assertEquals(1.5f, Wchar.wcstof(" 1.5x"));
            assertEquals(-31L, Wchar.wcstol(arena, "-0x1F!", 0));
            assertEquals(-31L, Wchar.wcstol("-0x1F!", 16));
            assertEquals(-31L, Wchar.wcstoll(arena, "-0x1F!", 0));
            assertEquals(-31L, Wchar.wcstoll("-0x1F!", 16));
            assertEquals(31L, Wchar.wcstoul(arena, "0x1F!", 0));
            assertEquals(31L, Wchar.wcstoul("1F", 16));
            assertEquals(-1L, Wchar.wcstoull(arena, "18446744073709551615", 10));
            assertEquals(0L, Wchar.wcstoull("x", 10));
            assertThrows(NullPointerException.class, () -> Wchar.wcstol((String) null, 10));
        }
    }

    @Test
    void javaFormsOfComparisonAndLength() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertTrue(Wchar.wcscmp(arena, "abc", "abd") < 0);
            assertEquals(0, Wchar.wcscmp("aé😀", "aé😀"));
            assertTrue(Wchar.wcscoll(arena, "abd", "abc") > 0);
            assertEquals(0, Wchar.wcscoll("x", "x"));
            assertEquals(0, Wchar.wcsncmp(arena, "abc", "abd", 2L));
            assertTrue(Wchar.wcsncmp("abc", "abd", 3L) < 0);
            assertEquals(3L, Wchar.wcslen(arena, "aé😀"));
            assertEquals(0L, Wchar.wcslen(""));
            final var abc = Wchar.wcsxfrm(arena, "abc");
            final var abd = Wchar.wcsxfrm("abd");
            assertEquals(Wchar.wcsxfrm(_T_wchar_t.allocateFrom(arena, "abc"), _T_wchar_t.allocateFrom(arena, "abc"), 0L),
                         Wchar.wcslen(abc));
            assertNotEquals(abc, abd);
            assertThrows(NullPointerException.class, () -> Wchar.wcscmp(arena, "a", null));
        }
    }

    @Test
    void javaFormsOfSearch() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals("bcabc", Wchar.wcschr(arena, "abcabc", 'b'));
            assertEquals("", Wchar.wcschr("abcabc", 0));
            assertNull(Wchar.wcschr("abcabc", 'z'));
            assertEquals("😀b", Wchar.wcschr("aé😀b", 0x1F600));
            assertEquals("bc", Wchar.wcsrchr(arena, "abcabc", 'b'));
            assertNull(Wchar.wcsrchr("abcabc", 'z'));
            assertEquals("cabc", Wchar.wcspbrk(arena, "abcabc", "xc"));
            assertNull(Wchar.wcspbrk("abcabc", "xy"));
            assertEquals("bcabc", Wchar.wcsstr(arena, "abcabc", "bca"));
            assertEquals("abcabc", Wchar.wcsstr("abcabc", ""));
            assertNull(Wchar.wcsstr("abcabc", "cc"));
            assertEquals(2L, Wchar.wcscspn(arena, "abcabc", "c"));
            assertEquals(6L, Wchar.wcscspn("abcabc", "x"));
            assertEquals(2L, Wchar.wcsspn(arena, "abcabc", "ba"));
            assertEquals(0L, Wchar.wcsspn("abcabc", "x"));
            assertThrows(NullPointerException.class, () -> Wchar.wcsstr(arena, null, "a"));
        }
    }

    // ------------------------------------------------------------------------------------------------- time conversion

    @Test
    void wcsftime() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            // tm_sec, tm_min, tm_hour, tm_mday, tm_mon, tm_year, tm_wday, tm_yday, tm_isdst; then platform members
            final var tm = arena.allocate(56L, 8L);
            tm.set(ValueLayout.JAVA_INT, 12L, 2);   // tm_mday
            tm.set(ValueLayout.JAVA_INT, 16L, 0);   // tm_mon
            tm.set(ValueLayout.JAVA_INT, 20L, 124); // tm_year
            final var s = arena.allocate(W * 16L);
            assertEquals("2024-01-02", Wchar.wcsftime(arena, 16L, "%Y-%m-%d", tm));
            assertEquals("2024-01-02", Wchar.wcsftime(16L, "%Y-%m-%d", tm));
            final var y = _T_wchar_t.allocateFrom(arena, "%Y");
            assertEquals(4L, Wchar.wcsftime(s, 16L, y, tm));
            assertEquals("2024", _T_wchar_t.getString(s));
            assertEquals(0L, Wchar.wcsftime(s, 4L, y, tm)); // does not fit
            assertNull(Wchar.wcsftime(arena, 4L, "%Y", tm)); // does not fit
            assertNull(Wchar.wcsftime(4L, "%Y", tm));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsftime(s, 17L, y, tm));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsftime(s.asReadOnly(), 16L, y, tm));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsftime(s, 16L, y, tm.asSlice(0L, 36L)));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsftime(s, 16L, y, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsftime(s, 16L, s, tm)); // overlap
        }
    }

    // ------------------------------------------------------------------------------------------ multibyte conversions

    @Test
    void btowcAndWctob() throws Throwable {
        assertEquals('A', Wchar.btowc('A'));
        assertEquals(_M_WEOF.VALUE, Wchar.btowc(-1)); // EOF
        assertEquals('A', Wchar.wctob('A'));
        assertEquals(-1, Wchar.wctob(_M_WEOF.VALUE)); // EOF
    }

    @Test
    void mbsinit() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertNotEquals(0, Wchar.mbsinit(MemorySegment.NULL));
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertNotEquals(0, Wchar.mbsinit(ps));
            assertNotEquals(0, Wchar.mbsinit(ps.asReadOnly())); // C only reads it
            assertThrows(IllegalArgumentException.class, () -> Wchar.mbsinit(arena.allocate(1L)));
        }
    }

    @Test
    void mbrtowcAndMbrlen() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var ps = arena.allocate(_T_mbstate_t.layout());
            final var pwc = arena.allocate(Handles.WCHAR_T);
            assertEquals(1L, Wchar.mbrtowc(pwc, arena.allocateFrom("A"), 4L, ps));
            assertEquals('A', pwc.get(ValueLayout.JAVA_INT, 0L));
            assertEquals(0L, Wchar.mbrtowc(pwc, arena.allocateFrom(""), 4L, ps));
            assertEquals(0L, Wchar.mbrtowc(MemorySegment.NULL, MemorySegment.NULL, 0L, ps));
            assertEquals(1L, Wchar.mbrlen(arena.allocateFrom("A"), 4L, MemorySegment.NULL));
            assertEquals(1L, Wchar.mbrlen(arena.allocateFrom("AB").asSlice(0L, 1L), 1L, ps));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.mbrlen(arena.allocateFrom("AB").asSlice(0L, 2L), 4L, ps));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.mbrtowc(pwc.asReadOnly(), arena.allocateFrom("A"), 4L, ps));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.mbrtowc(pwc, arena.allocateFrom("A"), 4L, ps.asReadOnly()));
            assertThrows(IllegalArgumentException.class,
                         () -> Wchar.mbrtowc(arena.allocate(1L), arena.allocateFrom("A"), 4L, ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.mbrlen(MemorySegment.NULL, -1L, ps));
        }
    }

    @Test
    void mbrtowcMultibyte() throws Throwable {
        assumeMultibyteLocale();
        try (var arena = Arena.ofConfined()) {
            final var ps = arena.allocate(_T_mbstate_t.layout());
            final var pwc = arena.allocate(Handles.WCHAR_T);
            final var e = arena.allocateFrom("é"); // C3 A9 00
            assertEquals(SIZE_MAX_1, Wchar.mbrtowc(pwc, e, 1L, ps)); // incomplete
            assertEquals(0, Wchar.mbsinit(ps));
            assertEquals(1L, Wchar.mbrtowc(pwc, e.asSlice(1L), 1L, ps));
            assertEquals(0xE9, pwc.get(ValueLayout.JAVA_INT, 0L));
            assertNotEquals(0, Wchar.mbsinit(ps));
            assertEquals(2L, Wchar.mbrlen(e, 4L, ps));
            assertEquals(SIZE_MAX, Wchar.mbrlen(arena.allocateFrom("é").asSlice(1L), 4L, ps)); // EILSEQ
        }
    }

    @Test
    void wcrtomb() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(16L);
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(1L, Wchar.wcrtomb(s, 'A', ps));
            assertEquals('A', s.get(ValueLayout.JAVA_BYTE, 0L));
            assertEquals(1L, Wchar.wcrtomb(MemorySegment.NULL, 'A', MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcrtomb(s.asReadOnly(), 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcrtomb(arena.allocate(3L), 'A', ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcrtomb(s, 'A', ps.asReadOnly()));
        }
    }

    @Test
    void wcrtombMultibyte() throws Throwable {
        assumeMultibyteLocale();
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(16L);
            assertEquals(4L, Wchar.wcrtomb(s, 0x1F600, MemorySegment.NULL));
            assertEquals((byte) 0xF0, s.get(ValueLayout.JAVA_BYTE, 0L));
            assertEquals(SIZE_MAX, Wchar.wcrtomb(s, 0xD800, MemorySegment.NULL)); // a surrogate: EILSEQ
        }
    }

    @Test
    void mbsrtowcs() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var string = arena.allocateFrom("abc");
            final var src = arena.allocate(ValueLayout.ADDRESS);
            src.set(ValueLayout.ADDRESS, 0L, string);
            assertEquals(3L, Wchar.mbsrtowcs(MemorySegment.NULL, src, 0L, MemorySegment.NULL));
            final var dst = arena.allocate(W * 4L);
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(2L, Wchar.mbsrtowcs(dst, src, 2L, ps));
            assertEquals(2L, src.get(ValueLayout.ADDRESS, 0L).address() - string.address());
            src.set(ValueLayout.ADDRESS, 0L, string);
            assertEquals(3L, Wchar.mbsrtowcs(dst, src, 4L, ps));
            assertEquals("abc", _T_wchar_t.getString(dst));
            assertEquals(MemorySegment.NULL, src.get(ValueLayout.ADDRESS, 0L));
            assertThrows(IllegalArgumentException.class, () -> Wchar.mbsrtowcs(dst, src, 4L, ps)); // *src is NULL
            src.set(ValueLayout.ADDRESS, 0L, string);
            assertThrows(IllegalArgumentException.class, () -> Wchar.mbsrtowcs(dst, src, 5L, ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.mbsrtowcs(dst.asReadOnly(), src, 4L, ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.mbsrtowcs(dst, src.asReadOnly(), 4L, ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.mbsrtowcs(dst, src, 4L, ps.asReadOnly()));
            assertEquals(3L, Wchar.mbsrtowcs(MemorySegment.NULL, src.asReadOnly(), 0L, ps)); // C does not write src
        }
    }

    @Test
    void wcsrtombs() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var string = _T_wchar_t.allocateFrom(arena, "abc");
            final var src = arena.allocate(ValueLayout.ADDRESS);
            src.set(ValueLayout.ADDRESS, 0L, string);
            assertEquals(3L, Wchar.wcsrtombs(MemorySegment.NULL, src, 0L, MemorySegment.NULL));
            final var dst = arena.allocate(4L);
            final var ps = arena.allocate(_T_mbstate_t.layout());
            assertEquals(3L, Wchar.wcsrtombs(dst, src, 4L, ps));
            assertEquals("abc", dst.getString(0L));
            assertEquals(MemorySegment.NULL, src.get(ValueLayout.ADDRESS, 0L));
            src.set(ValueLayout.ADDRESS, 0L, string);
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsrtombs(dst, src, 5L, ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsrtombs(dst.asReadOnly(), src, 4L, ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsrtombs(dst, src.asReadOnly(), 4L, ps));
            assertThrows(IllegalArgumentException.class, () -> Wchar.wcsrtombs(dst, MemorySegment.NULL, 4L, ps));
        }
    }

    @Test
    void wcsrtombsMultibyte() throws Throwable {
        assumeMultibyteLocale();
        try (var arena = Arena.ofConfined()) {
            final var src = arena.allocate(ValueLayout.ADDRESS);
            src.set(ValueLayout.ADDRESS, 0L, _T_wchar_t.allocateFrom(arena, "é中"));
            assertEquals(5L, Wchar.wcsrtombs(MemorySegment.NULL, src, 0L, MemorySegment.NULL));
        }
    }

    @Test
    void getStringKeepsLeadingFeffAndReplacesNonScalars() {
        org.junit.jupiter.api.Assumptions.assumeTrue(com.github.jinahya.ffmc.internal.Handles.WCHAR_T.byteSize() == 4L);
        try (var arena = java.lang.foreign.Arena.ofConfined()) {
            for (final var string : List.of("\uFEFFabc", "", "\u00E9\uD83D\uDE00\u4E2D")) {
                assertEquals(string, _T_wchar_t.getString(_T_wchar_t.allocateFrom(arena, string)));
            }
            final var s = arena.allocate(java.lang.foreign.ValueLayout.JAVA_INT, 4L);
            s.setAtIndex(java.lang.foreign.ValueLayout.JAVA_INT, 0L, 0xD800);
            s.setAtIndex(java.lang.foreign.ValueLayout.JAVA_INT, 1L, 0x110000);
            s.setAtIndex(java.lang.foreign.ValueLayout.JAVA_INT, 2L, 'a');
            assertEquals("\uFFFD\uFFFDa", _T_wchar_t.getString(s));
        }
    }
}
