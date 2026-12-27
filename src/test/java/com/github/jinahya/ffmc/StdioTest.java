package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.stdio.macro._M_EOF;
import com.github.jinahya.ffmc.stdio.macro._M_L_tmpnam;
import com.github.jinahya.ffmc.stdio.macro._M_SEEK_END;
import com.github.jinahya.ffmc.stdio.macro._M_SEEK_SET;
import com.github.jinahya.ffmc.stdio.macro._M__IOFBF;
import com.github.jinahya.ffmc.stdio.macro._M_stderr;
import com.github.jinahya.ffmc.stdio.macro._M_stdin;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import com.github.jinahya.ffmc.stdio.type._T_fpos_t;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StdioTest {

    @Test
    void rejectsInvalidScanDestinations() {
        try (var arena = Arena.ofConfined()) {
            final var value = arena.allocate(4L);
            for (final Object arg : new Object[]{1, "text", MemorySegment.NULL, MemorySegment.ofArray(new byte[4]),
                                                value.asReadOnly(), value.asSlice(0L, 0L)}) {
                // Empty input prevents a native write even if the check regresses.
                assertThrows(IllegalArgumentException.class, () -> Stdio.sscanf(arena, "", "%d", arg));
            }
        }
    }

    @Test
    void clearerrClearsErrorIndicator() throws Throwable {
        final var stderr = _M_stderr.value();
        Stdio.clearerr(stderr);
        assertEquals(0, Stdio.ferror(stderr));
    }

    @Test
    void clearerrRejectsNullStream() {
        assertThrows(NullPointerException.class, () -> Stdio.clearerr(null));
        assertThrows(IllegalArgumentException.class, () -> Stdio.clearerr(MemorySegment.NULL));
    }

    @Test
    void feofIsClearedByClearerr() throws Throwable {
        final var stdin = _M_stdin.value();
        Stdio.clearerr(stdin);
        assertEquals(0, Stdio.feof(stdin));
    }

    @Test
    void feofRejectsNullStream() {
        assertThrows(NullPointerException.class, () -> Stdio.feof(null));
        assertThrows(IllegalArgumentException.class, () -> Stdio.feof(MemorySegment.NULL));
    }

    @Test
    void fputsWritesToStderr() throws Throwable {
        System.err.flush();
        try (var arena = Arena.ofConfined()) {
            final var stderr = _M_stderr.value();
            assertTrue(Stdio.fputs(arena, "fputs to stderr\n", stderr) >= 0);
            assertEquals(0, Stdio.fflush(stderr));
            assertEquals(0, Stdio.ferror(stderr));
        }
    }

    @Test
    void fputsWritesSegmentToStderr() throws Throwable {
        System.err.flush();
        try (var arena = Arena.ofConfined()) {
            final var stderr = _M_stderr.value();
            assertTrue(Stdio.fputs(arena.allocateFrom("fputs segment to stderr\n"), stderr) >= 0);
            assertEquals(0, Stdio.fflush(stderr));
            assertEquals(0, Stdio.ferror(stderr));
        }
    }

    @Test
    void fputsRejectsNullString() {
        final var stderr = _M_stderr.value();
        assertThrows(NullPointerException.class, () -> Stdio.fputs((MemorySegment) null, stderr));
        assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(MemorySegment.NULL, stderr));
    }

    @Test
    void fputsRejectsUnterminatedString() {
        final var stderr = _M_stderr.value();
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("abc"); // 4 bytes: 'a', 'b', 'c', '\0'
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(s.asSlice(0L, 3L), stderr));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(s.asSlice(0L, 0L), stderr));
        }
    }

    @Test
    void fputsAcceptsReinterpretedPointer() throws Throwable {
        System.err.flush();
        final var stderr = _M_stderr.value();
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocateFrom("fputs reinterpreted pointer to stderr\n");
            final var pointer = MemorySegment.ofAddress(s.address()); // zero-length, as received from C
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputs(pointer, stderr));
            assertTrue(Stdio.fputs(pointer.reinterpret(Long.MAX_VALUE), stderr) >= 0);
            assertEquals(0, Stdio.fflush(stderr));
        }
    }

    @Test
    void fputsRejectsNullStream() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(NullPointerException.class, () -> Stdio.fputs(arena, "", null));
        }
    }

    // --------------------------------------------------------------------------------------------------------- files

    /**
     * Writes with each output function to a temporary file, and reads it back with each input function.
     */
    @Test
    void writeAndReadTmpfile() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = Stdio.tmpfile();
            assertNotEquals(MemorySegment.NULL, stream);
            try {
                assertEquals('a', Stdio.fputc('a', stream));
                assertEquals('b', Stdio.putc('b', stream));
                assertTrue(Stdio.fputs(arena, "cd\n", stream) >= 0);
                assertEquals(10, Stdio.fprintf(arena, stream, "%d %s %.1f\n", 42, "xy", 1.5)); // "42 xy 1.5\n"
                final var bytes = arena.allocateFrom(ValueLayout.JAVA_BYTE, (byte) 1, (byte) 2, (byte) 3);
                assertEquals(3L, Stdio.fwrite(bytes, 1L, 3L, stream));
                assertEquals(18L, Stdio.ftell(stream)); // 2 + 3 + 10 + 3
                assertEquals(0, Stdio.fflush(stream));

                Stdio.rewind(stream);
                assertEquals('a', Stdio.fgetc(stream));
                assertEquals('b', Stdio.getc(stream));
                assertEquals('x', Stdio.ungetc('x', stream));
                assertEquals('x', Stdio.fgetc(stream));
                final var line = arena.allocate(16L);
                assertEquals(line.address(), Stdio.fgets(line, 16, stream).address());
                assertEquals("cd\n", line.getString(0L));
                final var i = arena.allocate(ValueLayout.JAVA_INT);
                final var str = arena.allocate(8L);
                final var d = arena.allocate(ValueLayout.JAVA_DOUBLE);
                assertEquals(3, Stdio.fscanf(arena, stream, "%d %7s %lf\n", i, str, d));
                assertEquals(42, i.get(ValueLayout.JAVA_INT, 0L));
                assertEquals("xy", str.getString(0L));
                assertEquals(1.5, d.get(ValueLayout.JAVA_DOUBLE, 0L));
                final var read = arena.allocate(8L);
                assertEquals(3L, Stdio.fread(read, 1L, 8L, stream)); // short read: end-of-file
                assertArrayEquals(new byte[]{1, 2, 3}, read.asSlice(0L, 3L).toArray(ValueLayout.JAVA_BYTE));
                assertNotEquals(0, Stdio.feof(stream));
                assertEquals(_M_EOF.VALUE, Stdio.fgetc(stream));
                Stdio.clearerr(stream);
                assertEquals(0, Stdio.feof(stream));
            } finally {
                assertEquals(0, Stdio.fclose(stream));
            }
        }
    }

    @Test
    void seekAndPositions() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = Stdio.tmpfile();
            try {
                assertTrue(Stdio.fputs(arena, "0123456789", stream) >= 0);
                assertEquals(0, Stdio.fseek(stream, 3L, _M_SEEK_SET.VALUE));
                assertEquals(3L, Stdio.ftell(stream));
                final var pos = arena.allocate(_T_fpos_t.layout());
                assertEquals(0, Stdio.fgetpos(stream, pos));
                assertEquals('3', Stdio.fgetc(stream));
                assertEquals(0, Stdio.fseek(stream, -2L, _M_SEEK_END.VALUE));
                assertEquals('8', Stdio.fgetc(stream));
                assertEquals(0, Stdio.fsetpos(stream, pos));
                assertEquals('3', Stdio.fgetc(stream));
                assertThrows(IllegalArgumentException.class,
                             () -> Stdio.fgetpos(stream, pos.asSlice(0L, pos.byteSize() - 1L)));
            } finally {
                Stdio.fclose(stream);
            }
        }
    }

    @Test
    void fopenRenameRemove(@org.junit.jupiter.api.io.TempDir final Path dir) throws Throwable {
        final var a = dir.resolve("a.txt");
        final var b = dir.resolve("b.txt");
        try (var arena = Arena.ofConfined()) {
            final var stream = Stdio.fopen(arena, a.toString(), "w");
            assertNotEquals(MemorySegment.NULL, stream);
            assertEquals(5, Stdio.fprintf(arena, stream, "%s", "hello"));
            assertEquals(0, Stdio.fclose(stream));
            assertEquals("hello", Files.readString(a, StandardCharsets.UTF_8));

            assertEquals(0, Stdio.rename(arena, a.toString(), b.toString()));
            assertFalse(Files.exists(a));
            assertEquals(0, Stdio.remove(arena, b.toString()));
            assertFalse(Files.exists(b));

            assertEquals(MemorySegment.NULL, Stdio.fopen(arena, a.toString(), "r")); // no such file
            assertNotEquals(0, Stdio.remove(arena, a.toString()));
        }
    }

    @Test
    void freopenChangesFileOfStream(@org.junit.jupiter.api.io.TempDir final Path dir) throws Throwable {
        final var a = dir.resolve("a.txt");
        final var b = dir.resolve("b.txt");
        try (var arena = Arena.ofConfined()) {
            final var stream = Stdio.fopen(arena, a.toString(), "w");
            final var reopened = Stdio.freopen(arena, b.toString(), "w", stream);
            assertEquals(stream.address(), reopened.address());
            assertTrue(Stdio.fputs(arena, "b", reopened) >= 0);
            assertEquals(0, Stdio.fclose(reopened));
            assertEquals("", Files.readString(a));
            assertEquals("b", Files.readString(b));
        }
    }

    @Test
    void setvbufAndSetbuf() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = Stdio.tmpfile();
            try {
                final var buf = arena.allocate(64L);
                assertThrows(IllegalArgumentException.class,
                             () -> Stdio.setvbuf(stream, buf, _M__IOFBF.VALUE, 65L));
                assertEquals(0, Stdio.setvbuf(stream, buf, _M__IOFBF.VALUE, 64L));
            } finally {
                Stdio.fclose(stream); // before buf's arena closes
            }
            final var other = Stdio.tmpfile();
            try {
                assertThrows(IllegalArgumentException.class, () -> Stdio.setbuf(other, arena.allocate(1L)));
                Stdio.setbuf(other, MemorySegment.NULL); // unbuffered
                assertTrue(Stdio.fputs(arena, "x", other) >= 0);
            } finally {
                Stdio.fclose(other);
            }
        }
    }

    @Test
    void tmpnamGeneratesName() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(_M_L_tmpnam.value());
            final var name = Stdio.tmpnam(s);
            assertEquals(s.address(), name.address());
            assertFalse(s.getString(0L).isEmpty());
            assertThrows(IllegalArgumentException.class, () -> Stdio.tmpnam(s.asSlice(0L, 1L)));
        }
    }

    // -------------------------------------------------------------------------------------------------------- strings

    @Test
    void snprintfFormatsAndTruncates() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            // "ab=-7;z1099511627776"
            final var format = arena.allocateFrom("%s=%d;%c%lld");
            final var ab = arena.allocateFrom("ab");
            assertEquals(20, Stdio.snprintf(MemorySegment.NULL, 0L, format, ab, -7, 'z', 1L << 40));
            final var s = arena.allocate(8L);
            assertEquals(20, Stdio.snprintf(s, 8L, format, ab, -7, 'z', 1L << 40));
            assertEquals("ab=-7;z", s.getString(0L)); // truncated to n - 1 bytes
            assertEquals(4, Stdio.snprintf(s, 8L, arena.allocateFrom("%.2f"), 3.14159f));
            assertEquals("3.14", s.getString(0L));
            assertEquals(5, Stdio.snprintf(s, 8L, arena.allocateFrom("plain"))); // no variadic arguments
            assertEquals("plain", s.getString(0L));
            final var x = arena.allocateFrom("x");
            assertThrows(IllegalArgumentException.class, () -> Stdio.snprintf(s, 9L, x));
            assertThrows(IllegalArgumentException.class, () -> Stdio.snprintf(MemorySegment.NULL, 1L, x));
            assertThrows(IllegalArgumentException.class, () -> Stdio.snprintf(s, 8L, arena.allocateFrom("%d"), true));
        }
    }

    @Test
    void snprintfReturnsString() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals("ab=-7;z1099511627776", Stdio.snprintf(arena, "%s=%d;%c%lld", "ab", -7, 'z', 1L << 40));
            assertEquals("plain", Stdio.snprintf(arena, "plain"));
            assertEquals("", Stdio.snprintf(arena, ""));
            assertThrows(IllegalArgumentException.class, () -> Stdio.snprintf(arena, "%d", true));
        }
        assertEquals("3.14", Stdio.snprintf("%.2f", 3.14159));
        assertEquals("x".repeat(1000), Stdio.snprintf("%s", "x".repeat(1000)));
    }

    @Test
    void sprintfReturnsString() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            assertEquals("hello!", Stdio.sprintf(arena, "%s!", arena.allocateFrom("hello").asReadOnly()));
            assertEquals("42 xy", Stdio.sprintf(arena, "%d %s", 42, "xy"));
        }
        assertEquals("1.5", Stdio.sprintf("%.1f", 1.5));
        assertThrows(NullPointerException.class, () -> Stdio.sprintf((String) null));
    }

    @Test
    void sprintfRejectsTooSmallArray() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var s = arena.allocate(6L);
            final var hello = arena.allocateFrom("hello").asReadOnly();
            assertEquals(5, Stdio.sprintf(s, arena.allocateFrom("%s"), hello));
            assertEquals("hello", s.getString(0L));
            assertThrows(IllegalArgumentException.class, () -> Stdio.sprintf(s, arena.allocateFrom("%s!"), hello));
            assertEquals("hello", s.getString(0L)); // untouched
        }
    }

    @Test
    void sscanfConverts() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var i = arena.allocate(ValueLayout.JAVA_INT);
            final var l = arena.allocate(ValueLayout.JAVA_LONG);
            assertEquals(2, Stdio.sscanf(arena, "12 345678901234", "%d %lld", i, l));
            assertEquals(12, i.get(ValueLayout.JAVA_INT, 0L));
            assertEquals(345678901234L, l.get(ValueLayout.JAVA_LONG, 0L));
            assertEquals(_M_EOF.VALUE, Stdio.sscanf(arena, "", "%d", i));
        }
    }

    @Test
    void segmentStringsMustBeTerminated() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var unterminated = arena.allocateFrom("abc").asSlice(0L, 3L);
            final var ok = arena.allocateFrom("%d");
            final var i = arena.allocate(ValueLayout.JAVA_INT);
            assertThrows(IllegalArgumentException.class, () -> Stdio.sscanf(unterminated, ok, i));
            assertThrows(IllegalArgumentException.class, () -> Stdio.printf(unterminated));
            assertThrows(IllegalArgumentException.class, () -> Stdio.remove(unterminated));
            assertThrows(IllegalArgumentException.class, () -> Stdio.perror(unterminated));
            assertEquals(1, Stdio.sscanf(arena.allocateFrom("7"), ok, i));
            assertEquals(7, i.get(ValueLayout.JAVA_INT, 0L));
        }
    }

    // ---------------------------------------------------------------------------------------------- stdout, stderr

    @Test
    void writeToStdoutAndStderr() throws Throwable {
        System.out.flush();
        System.err.flush();
        try (var arena = Arena.ofConfined()) {
            assertEquals('[', Stdio.putchar('['));
            assertEquals(11, Stdio.printf(arena, "printf %s]\n", "ok"));
            assertTrue(Stdio.puts(arena.allocateFrom("puts segment")) >= 0);
            Stdio.perror(arena, "perror prefix");
            Stdio.perror(arena, null);
            assertEquals(0, Stdio.fflush(MemorySegment.NULL));
        }
    }

    // ---------------------------------------------------------------------------------------------------- java forms

    @Test
    void fgetsReturnsString() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = Stdio.tmpfile();
            try {
                assertTrue(Stdio.fputs("first\nsecond\nthird", stream) >= 0);
                Stdio.rewind(stream);
                assertEquals("first\n", Stdio.fgets(arena, 16, stream));
                assertEquals("sec", Stdio.fgets(arena, 4, stream)); // n - 1 characters
                assertEquals("ond\n", Stdio.fgets(16, stream));
                assertEquals("third", Stdio.fgets(16, stream)); // end-of-file, no newline
                assertNull(Stdio.fgets(16, stream));
                assertNull(Stdio.fgets(arena, 16, stream));
                assertThrows(NullPointerException.class, () -> Stdio.fgets(16, null));
            } finally {
                Stdio.fclose(stream);
            }
        }
    }

    @Test
    void fileFunctionsWithoutArena(@org.junit.jupiter.api.io.TempDir final Path dir) throws Throwable {
        final var a = dir.resolve("a.txt");
        final var b = dir.resolve("b.txt");
        final var c = dir.resolve("c.txt");
        final var stream = Stdio.fopen(a.toString(), "w");
        assertNotEquals(MemorySegment.NULL, stream);
        assertEquals(7, Stdio.fprintf(stream, "%s=%d", "ab", 1234));
        final var reopened = Stdio.freopen(b.toString(), "w", stream);
        assertEquals(stream.address(), reopened.address());
        assertTrue(Stdio.fputs("b", reopened) >= 0);
        assertEquals(0, Stdio.fclose(reopened));
        assertEquals("ab=1234", Files.readString(a));
        assertEquals("b", Files.readString(b));

        assertEquals(0, Stdio.rename(b.toString(), c.toString()));
        assertFalse(Files.exists(b));
        assertEquals("b", Files.readString(c));
        assertEquals(0, Stdio.remove(c.toString()));
        assertFalse(Files.exists(c));
        assertNotEquals(0, Stdio.remove(c.toString()));
        assertEquals(MemorySegment.NULL, Stdio.fopen(c.toString(), "r")); // no such file

        assertThrows(NullPointerException.class, () -> Stdio.fopen(null, "r"));
        assertThrows(NullPointerException.class, () -> Stdio.rename(a.toString(), null));
    }

    @Test
    void freopenWithNullFilenameChangesMode(@org.junit.jupiter.api.io.TempDir final Path dir) throws Throwable {
        final var a = dir.resolve("a.txt");
        Files.writeString(a, "abc");
        final var stream = Stdio.fopen(a.toString(), "r");
        assertNotEquals(MemorySegment.NULL, stream);
        final var reopened = Stdio.freopen(null, "r", stream);
        if (reopened.equals(MemorySegment.NULL)) {
            return; // C may refuse a mode change; the stream is then closed
        }
        try {
            assertEquals("abc", Stdio.fgets(8, reopened));
        } finally {
            Stdio.fclose(reopened);
        }
    }

    @Test
    void tmpnamReturnsString() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var name = Stdio.tmpnam(arena);
            assertNotNull(name);
            assertFalse(name.isEmpty());
        }
        final var name = Stdio.tmpnam();
        assertNotNull(name);
        assertFalse(name.isEmpty());
    }

    @Test
    void writeToStdoutAndStderrWithoutArena() throws Throwable {
        System.out.flush();
        System.err.flush();
        assertEquals(19, Stdio.printf("printf %s %d]\n", "no-arena", 1)); // "printf no-arena 1]\n"
        assertTrue(Stdio.puts("puts no-arena") >= 0);
        Stdio.perror("perror no-arena prefix");
        Stdio.perror((String) null);
        assertEquals(0, Stdio.fflush(MemorySegment.NULL));
        assertThrows(NullPointerException.class, () -> Stdio.puts((String) null));
        assertThrows(NullPointerException.class, () -> Stdio.printf((String) null));
    }

    // ------------------------------------------------------------------------------------------------------ arguments

    @Test
    void streamsMustNotBeNULL() {
        final var NULL = MemorySegment.NULL;
        try (var arena = Arena.ofConfined()) {
            final var buf = arena.allocate(16L);
            assertThrows(IllegalArgumentException.class, () -> Stdio.ferror(NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fclose(NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fgetc(NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.getc(NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fgets(buf, 16, NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fputc('a', NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.putc('a', NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.ungetc('a', NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fread(buf, 1L, 1L, NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fwrite(buf, 1L, 1L, NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fseek(NULL, 0L, 0));
            assertThrows(IllegalArgumentException.class, () -> Stdio.ftell(NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.rewind(NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fgetpos(NULL, buf));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fsetpos(NULL, buf));
            assertThrows(IllegalArgumentException.class, () -> Stdio.setbuf(NULL, NULL));
            assertThrows(IllegalArgumentException.class, () -> Stdio.setvbuf(NULL, NULL, 0, 0L));
            assertThrows(IllegalArgumentException.class, () -> Stdio.fscanf(arena, NULL, "x"));
        }
    }

    @Test
    void buffersMustBeLargeEnough() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var stream = Stdio.tmpfile();
            try {
                final var buf = arena.allocate(4L);
                assertThrows(IllegalArgumentException.class, () -> Stdio.fgets(buf, 5, stream));
                assertThrows(IllegalArgumentException.class, () -> Stdio.fgets(buf, 0, stream));
                assertThrows(IllegalArgumentException.class, () -> Stdio.fread(buf, 2L, 3L, stream));
                assertThrows(IllegalArgumentException.class, () -> Stdio.fwrite(buf, 5L, 1L, stream));
                assertThrows(IllegalArgumentException.class, () -> Stdio.fwrite(buf, -1L, 1L, stream));
                assertThrows(IllegalArgumentException.class,
                             () -> Stdio.fread(buf, Long.MAX_VALUE, 2L, stream)); // overflows
                assertThrows(IllegalArgumentException.class, () -> Stdio.fread(MemorySegment.NULL, 0L, 0L, stream));
                assertEquals(0L, Stdio.fwrite(buf, 0L, 0L, stream));
            } finally {
                Stdio.fclose(stream);
            }
        }
    }

    @Test
    void variadicArgumentsOfUnsupportedTypesAreRejected() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class, () -> Stdio.printf(arena, "%d", true));
            assertThrows(IllegalArgumentException.class, () -> Stdio.printf(arena, "%d", new Object()));
            assertThrows(NullPointerException.class, () -> Stdio.printf(arena, "%s", (Object) null));
        }
    }
}
