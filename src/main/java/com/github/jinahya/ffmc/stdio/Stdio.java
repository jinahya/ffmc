package com.github.jinahya.ffmc.stdio;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Functions from {@code <stdio.h>}.
 *
 * @see Macro
 */
public final class Stdio {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <stdio.h>}.
     * <p>
     * Macros are expanded by the C preprocessor and have no symbols of their own; each method here evaluates what the
     * macro expands to on the current platform. The values are known for glibc, musl, and macOS; on other platforms,
     * methods of platform-dependent values throw an {@link UnsupportedOperationException}, and methods of the standard
     * streams use their {@code fallback}s.
     * <p>
     * Not included are {@code NULL} ({@link MemorySegment#NULL}), and the optional Annex K macros ({@code L_tmpnam_s},
     * {@code TMP_MAX_S}).
     */
    public static final class Macro {

        /**
         * C libraries whose {@code <stdio.h>} values are known.
         * <p>
         * The values were taken by compiling against each library's {@code <stdio.h>}: glibc 2.43 (Ubuntu), musl
         * (Alpine), and macOS (libSystem).
         */
        private enum Libc {

            GLIBC(8192, 4096, 16, 20, 238328),

            MUSL(1024, 4096, 1000, 20, 10000),

            DARWIN(1024, 1024, 20, 1024, 308915776);

            Libc(final int bufsiz, final int filenameMax, final int fopenMax, final int lTmpnam, final int tmpMax) {
                this.bufsiz = bufsiz;
                this.filenameMax = filenameMax;
                this.fopenMax = fopenMax;
                this.lTmpnam = lTmpnam;
                this.tmpMax = tmpMax;
            }

            private final int bufsiz;

            private final int filenameMax;

            private final int fopenMax;

            private final int lTmpnam;

            private final int tmpMax;
        }

        private static final SymbolLookup LOOKUP = Linker.nativeLinker().defaultLookup();

        /**
         * The C library of the current platform; empty if not known.
         */
        private static final Optional<Libc> LIBC;

        static {
            final var os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            if (os.startsWith("mac") || os.startsWith("darwin")) {
                LIBC = Optional.of(Libc.DARWIN);
            } else if (os.startsWith("linux")) {
                // glibc exports gnu_get_libc_version; musl does not
                LIBC = Optional.of(LOOKUP.find("gnu_get_libc_version").isPresent() ? Libc.GLIBC : Libc.MUSL);
            } else {
                LIBC = Optional.empty();
            }
        }

        /**
         * Returns the global variable, of the first found name, whose value is a {@code FILE *}.
         *
         * @param names candidate names of the variable.
         * @return the address of the variable (a {@code FILE **}); empty if none found.
         */
        private static Optional<MemorySegment> variable(final String... names) {
            for (final var name : names) {
                final var symbol = LOOKUP.find(name);
                if (symbol.isPresent()) {
                    return symbol.map(s -> s.reinterpret(ValueLayout.ADDRESS.byteSize())); // size it to be read
                }
            }
            return Optional.empty();
        }

        /**
         * The global variable behind the {@code stdin} macro; {@code extern FILE *stdin} on glibc/musl, and
         * {@code extern FILE *__stdinp} on macOS/FreeBSD. Note that this is the address of the variable (a
         * {@code FILE **}), not the stream itself.
         */
        private static final Optional<MemorySegment> STDIN = variable("stdin", "__stdinp");

        /**
         * The global variable behind the {@code stdout} macro; {@code extern FILE *stdout} on glibc/musl, and
         * {@code extern FILE *__stdoutp} on macOS/FreeBSD. Note that this is the address of the variable (a
         * {@code FILE **}), not the stream itself.
         */
        private static final Optional<MemorySegment> STDOUT = variable("stdout", "__stdoutp");

        /**
         * The global variable behind the {@code stderr} macro; {@code extern FILE *stderr} on glibc/musl, and
         * {@code extern FILE *__stderrp} on macOS/FreeBSD. Note that this is the address of the variable (a
         * {@code FILE **}), not the stream itself.
         */
        private static final Optional<MemorySegment> STDERR = variable("stderr", "__stderrp");

        // ------------------------------------------------------------------------------------------------- end-of-file

        /**
         * Returns the value of {@code EOF}; a negative integer returned by several functions to indicate end-of-file,
         * or an error.
         *
         * @return the value of {@code EOF}; {@code -1} on glibc, musl, and macOS.
         */
        public static int EOF() {
            return -1;
        }

        // ------------------------------------------------------------------------------------------------------ fseek

        /**
         * Returns the value of {@code SEEK_SET}; an argument for {@code fseek} to seek relative to the beginning of the
         * file.
         *
         * @return the value of {@code SEEK_SET}; {@code 0} on glibc, musl, and macOS.
         */
        public static int SEEK_SET() {
            return 0;
        }

        /**
         * Returns the value of {@code SEEK_CUR}; an argument for {@code fseek} to seek relative to the current
         * position.
         *
         * @return the value of {@code SEEK_CUR}; {@code 1} on glibc, musl, and macOS.
         */
        public static int SEEK_CUR() {
            return 1;
        }

        /**
         * Returns the value of {@code SEEK_END}; an argument for {@code fseek} to seek relative to the end of the
         * file.
         *
         * @return the value of {@code SEEK_END}; {@code 2} on glibc, musl, and macOS.
         */
        public static int SEEK_END() {
            return 2;
        }

        // ---------------------------------------------------------------------------------------------------- setvbuf

        /**
         * Returns the value of {@code _IOFBF}; an argument for {@code setvbuf} to make a stream fully buffered.
         *
         * @return the value of {@code _IOFBF}; {@code 0} on glibc, musl, and macOS.
         */
        public static int _IOFBF() {
            return 0;
        }

        /**
         * Returns the value of {@code _IOLBF}; an argument for {@code setvbuf} to make a stream line buffered.
         *
         * @return the value of {@code _IOLBF}; {@code 1} on glibc, musl, and macOS.
         */
        public static int _IOLBF() {
            return 1;
        }

        /**
         * Returns the value of {@code _IONBF}; an argument for {@code setvbuf} to make a stream unbuffered.
         *
         * @return the value of {@code _IONBF}; {@code 2} on glibc, musl, and macOS.
         */
        public static int _IONBF() {
            return 2;
        }

        // --------------------------------------------------------------------------------------------------- platform

        private static Libc libc(final String macro) {
            return LIBC.orElseThrow(
                    () -> new UnsupportedOperationException(macro + " is not known for this platform"));
        }

        /**
         * Returns the value of {@code BUFSIZ}; the size of the buffer used by {@code setbuf}.
         *
         * @return the value of {@code BUFSIZ}; {@code 8192} on glibc, {@code 1024} on musl and macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int BUFSIZ() {
            return libc("BUFSIZ").bufsiz;
        }

        /**
         * Returns the value of {@code FILENAME_MAX}; the size of a {@code char} array large enough to hold the longest
         * file name the implementation guarantees can be opened.
         *
         * @return the value of {@code FILENAME_MAX}; {@code 4096} on glibc and musl, {@code 1024} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FILENAME_MAX() {
            return libc("FILENAME_MAX").filenameMax;
        }

        /**
         * Returns the value of {@code FOPEN_MAX}; the minimum number of files the implementation guarantees can be open
         * simultaneously.
         *
         * @return the value of {@code FOPEN_MAX}; {@code 16} on glibc, {@code 1000} on musl, {@code 20} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FOPEN_MAX() {
            return libc("FOPEN_MAX").fopenMax;
        }

        /**
         * Returns the value of {@code L_tmpnam}; the size of a {@code char} array large enough to hold a file name
         * generated by {@code tmpnam}.
         *
         * @return the value of {@code L_tmpnam}; {@code 20} on glibc and musl, {@code 1024} on macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int L_tmpnam() {
            return libc("L_tmpnam").lTmpnam;
        }

        /**
         * Returns the value of {@code TMP_MAX}; the minimum number of unique file names {@code tmpnam} can generate.
         *
         * @return the value of {@code TMP_MAX}; {@code 238328} on glibc, {@code 10000} on musl, {@code 308915776} on
         *         macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int TMP_MAX() {
            return libc("TMP_MAX").tmpMax;
        }

        // ---------------------------------------------------------------------------------------------------- streams

        private static MemorySegment stream(final Optional<MemorySegment> variable,
                                            final Supplier<? extends MemorySegment> fallback) {
            Objects.requireNonNull(fallback, "fallback is null");
            return variable
                    .<MemorySegment>map(s -> s.get(ValueLayout.ADDRESS, 0L))
                    .orElseGet(() -> {
                        final MemorySegment stream = Objects.requireNonNull(fallback.get(), "fallback supplied null");
                        if (stream.equals(MemorySegment.NULL)) {
                            throw new IllegalArgumentException("fallback supplied NULL");
                        }
                        return stream;
                    });
        }

        private static Supplier<MemorySegment> unresolved(final String name) {
            return () -> {
                throw new UnsatisfiedLinkError("unresolved symbol: " + name);
            };
        }

        /**
         * Returns the value of C's {@code stdin}, or the value of the specified supplier when the platform's
         * {@code stdin} variable is not known.
         *
         * @param fallback a supplier of the {@code FILE *} of {@code stdin}; used only when the platform's
         *                 {@code stdin} variable is not known.
         * @return a segment whose address is the {@code FILE *} of {@code stdin}.
         * @throws NullPointerException     if {@code fallback} is {@code null}, or it supplied {@code null}.
         * @throws IllegalArgumentException if {@code fallback} supplied {@link MemorySegment#NULL}.
         * @see #stdout(Supplier)
         */
        public static MemorySegment stdin(final Supplier<? extends MemorySegment> fallback) {
            return stream(STDIN, fallback);
        }

        /**
         * Returns the value of C's {@code stdin}; a {@code FILE *}.
         *
         * @return a zero-length segment whose address is the {@code FILE *} of {@code stdin}.
         * @throws UnsatisfiedLinkError if the platform's {@code stdin} variable is not known.
         * @see #stdin(Supplier)
         */
        public static MemorySegment stdin() {
            return stdin(unresolved("stdin"));
        }

        /**
         * Returns the value of C's {@code stdout}, or the value of the specified supplier when the platform's
         * {@code stdout} variable is not known.
         * <p>
         * {@code stdout} is a macro, not a function; this method reads the platform-specific global variable behind it,
         * which is {@code stdout} on glibc/musl, and {@code __stdoutp} on macOS/FreeBSD. On other platforms (e.g.
         * Windows, where {@code stdout} is {@code __acrt_iob_func(1)}), the {@code fallback} is used. Neither the value
         * nor the {@code fallback}'s result is cached, so a {@code freopen} on {@code stdout} is honoured.
         *
         * @param fallback a supplier of the {@code FILE *} of {@code stdout}; used only when the platform's
         *                 {@code stdout} variable is not known.
         * @return a segment whose address is the {@code FILE *} of {@code stdout}.
         * @throws NullPointerException     if {@code fallback} is {@code null}, or it supplied {@code null}.
         * @throws IllegalArgumentException if {@code fallback} supplied {@link MemorySegment#NULL}.
         */
        public static MemorySegment stdout(final Supplier<? extends MemorySegment> fallback) {
            return stream(STDOUT, fallback);
        }

        /**
         * Returns the value of C's {@code stdout}; a {@code FILE *}.
         *
         * @return a zero-length segment whose address is the {@code FILE *} of {@code stdout}.
         * @throws UnsatisfiedLinkError if the platform's {@code stdout} variable is not known.
         * @see #stdout(Supplier)
         */
        public static MemorySegment stdout() {
            return stdout(unresolved("stdout"));
        }

        /**
         * Returns the value of C's {@code stderr}, or the value of the specified supplier when the platform's
         * {@code stderr} variable is not known.
         *
         * @param fallback a supplier of the {@code FILE *} of {@code stderr}; used only when the platform's
         *                 {@code stderr} variable is not known.
         * @return a segment whose address is the {@code FILE *} of {@code stderr}.
         * @throws NullPointerException     if {@code fallback} is {@code null}, or it supplied {@code null}.
         * @throws IllegalArgumentException if {@code fallback} supplied {@link MemorySegment#NULL}.
         * @see #stdout(Supplier)
         */
        public static MemorySegment stderr(final Supplier<? extends MemorySegment> fallback) {
            return stream(STDERR, fallback);
        }

        /**
         * Returns the value of C's {@code stderr}; a {@code FILE *}.
         *
         * @return a zero-length segment whose address is the {@code FILE *} of {@code stderr}.
         * @throws UnsatisfiedLinkError if the platform's {@code stderr} variable is not known.
         * @see #stderr(Supplier)
         */
        public static MemorySegment stderr() {
            return stderr(unresolved("stderr"));
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code clearerr} with the specified stream.
     *
     * @param stream a segment holding a {@code FILE *}.
     * @throws Throwable if the invocation fails.
     */
    private static void _clearerr(final MemorySegment stream) throws Throwable {
        _F_clearerr.HANDLE.invokeExact(stream);
    }

    /**
     * Clears the end-of-file and error indicators of the specified stream using C's {@code clearerr}.
     * <p>
     * The indicators are sticky; this is how a caller resets the indicator that {@link #ferror(MemorySegment) ferror}
     * tests.
     *
     * @param stream a {@code FILE *}, e.g. {@link Macro#stdout() stdout}; must not be {@link MemorySegment#NULL}.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static void clearerr(final MemorySegment stream) throws Throwable {
        if (Objects.requireNonNull(stream, "stream is null").equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("stream is NULL");
        }
        _clearerr(stream);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code ferror} with the specified stream.
     *
     * @param stream a segment holding a {@code FILE *}.
     * @return the result of {@code ferror}.
     * @throws Throwable if the invocation fails.
     */
    private static int _ferror(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_ferror.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Tests the error indicator of the specified stream using C's {@code ferror}.
     * <p>
     * The indicator is sticky: it stays set until {@code clearerr} or {@code rewind} is called on the stream.
     *
     * @param stream a {@code FILE *}, e.g. {@code stdout}.
     * @return non-zero if the error indicator of {@code stream} is set; {@code 0} otherwise.
     * @throws Throwable if the invocation fails.
     */
    public static int ferror(final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(stream, "stream is null");
        return _ferror(stream);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code fflush} with the specified stream.
     *
     * @param stream a segment holding a {@code FILE *}, or {@link MemorySegment#NULL} for all output streams.
     * @return the result of {@code fflush}.
     * @throws Throwable if the invocation fails.
     */
    private static int _fflush(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fflush.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Flushes the specified stream using C's {@code fflush}.
     * <p>
     * Pass {@link MemorySegment#NULL} to flush all output streams, which includes {@code stdout}; this is the standard
     * {@code fflush(NULL)} idiom and requires no lookup of the platform-specific {@code stdout}.
     *
     * @param stream a {@code FILE *}, or {@link MemorySegment#NULL} for all output streams.
     * @return {@code 0} on success; {@code EOF} if a write error occurred.
     * @throws Throwable if the invocation fails.
     */
    public static int fflush(final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(stream, "stream is null");
        return _fflush(stream);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Tests whether the specified segment has a null character within its bounds.
     *
     * @param s the segment to test.
     * @return {@code true} if a byte of {@code s} is {@code 0}; {@code false} otherwise.
     */
    private static boolean terminated(final MemorySegment s) {
        final long size = s.byteSize();
        for (long i = 0L; i < size; i++) {
            if (s.get(ValueLayout.JAVA_BYTE, i) == 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Invokes C's {@code fputs} with the specified null-terminated string and stream.
     *
     * @param s      a segment holding a null-terminated string.
     * @param stream a segment holding a {@code FILE *}.
     * @return the result of {@code fputs}.
     * @throws Throwable if the invocation fails.
     */
    private static int _fputs(final MemorySegment s, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fputs.HANDLE.invokeExact(s, stream);
        return result;
    }

    /**
     * Writes the specified null-terminated string to the specified stream using C's {@code fputs}.
     * <p>
     * This is the overload for a string already in native memory; see {@link #fputs(Arena, String, MemorySegment)} for
     * one taking a Java {@link String}. No newline is appended.
     *
     * <p>
     * The terminating null character of {@code s} must lie within {@code s}'s bounds, so that {@code fputs} never reads
     * past them. A pointer received from C is a zero-length segment, whose bounds hold nothing; give it its size with
     * {@link MemorySegment#reinterpret(long)} first, e.g. {@code reinterpret(Long.MAX_VALUE)} when the size is not
     * known and the string is trusted to be terminated.
     *
     * @param s      a segment holding a null-terminated string; must not be {@link MemorySegment#NULL}.
     * @param stream a {@code FILE *}, e.g. {@link Macro#stderr() stderr}; must not be {@link MemorySegment#NULL}.
     * @return a non-negative value on success, or {@code EOF} on failure.
     * @throws IllegalArgumentException if {@code s} or {@code stream} is {@link MemorySegment#NULL}, or {@code s} has
     *                                  no null character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static int fputs(final MemorySegment s, final MemorySegment stream) throws Throwable {
        if (Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("s is NULL");
        }
        if (!terminated(s)) {
            throw new IllegalArgumentException("s has no null character within its " + s.byteSize() + " byte(s)");
        }
        if (Objects.requireNonNull(stream, "stream is null").equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("stream is NULL");
        }
        return _fputs(s, stream);
    }

    /**
     * Writes the specified string to the specified stream using C's {@code fputs}.
     * <p>
     * Unlike {@link #puts(Arena, String) puts}, no newline is appended. As with {@code puts}, a buffered stream may
     * report success having only copied into its buffer; call {@link #fflush(MemorySegment) fflush} and
     * {@link #ferror(MemorySegment) ferror} on the stream to learn whether the actual write succeeded.
     *
     * @param arena  an arena for allocating the native copy of {@code s}.
     * @param s      the string to write; encoded as UTF-8.
     * @param stream a {@code FILE *}, e.g. {@link Macro#stderr() stderr}; must not be {@link MemorySegment#NULL}.
     * @return a non-negative value on success, or {@code EOF} on failure.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fputs(final Arena arena, final String s, final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        if (Objects.requireNonNull(stream, "stream is null").equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("stream is NULL");
        }
        return _fputs(arena.allocateFrom(s), stream); // allocateFrom always terminates
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code puts} with the specified null-terminated string.
     *
     * @param s a segment holding a null-terminated string.
     * @return the result of {@code puts}.
     * @throws Throwable if the invocation fails.
     */
    private static int _puts(final MemorySegment s) throws Throwable {
        final int result = (int) _F_puts.HANDLE.invokeExact(s);
        return result;
    }

    /**
     * Writes the specified string, followed by a newline, to {@code stdout} using C's {@code puts}.
     * <p>
     * C's {@code stdout} and {@link System#out} share the process's standard output but have separate buffers; when
     * mixing the two, flush {@link System#out} before, and call {@link #fflush(MemorySegment) fflush(NULL)} after. With
     * a buffered {@code stdout}, a failure of the actual write may surface only at flush time.
     *
     * @param arena an arena for allocating the native copy of {@code s}.
     * @param s     the string to write; encoded as UTF-8.
     * @return a non-negative value on success, or {@code EOF} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int puts(final Arena arena, final String s) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        return _puts(arena.allocateFrom(s));
    }

    private Stdio() {
        throw new AssertionError("instantiation is not allowed");
    }
}
