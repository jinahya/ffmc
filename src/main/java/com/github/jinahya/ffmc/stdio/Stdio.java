package com.github.jinahya.ffmc.stdio;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.internal.Segments;
import com.github.jinahya.ffmc.stddef.Stddef;
import com.github.jinahya.ffmc.stdio.function._F_clearerr;
import com.github.jinahya.ffmc.stdio.function._F_fclose;
import com.github.jinahya.ffmc.stdio.function._F_feof;
import com.github.jinahya.ffmc.stdio.function._F_ferror;
import com.github.jinahya.ffmc.stdio.function._F_fflush;
import com.github.jinahya.ffmc.stdio.function._F_fgetc;
import com.github.jinahya.ffmc.stdio.function._F_fgetpos;
import com.github.jinahya.ffmc.stdio.function._F_fgets;
import com.github.jinahya.ffmc.stdio.function._F_fopen;
import com.github.jinahya.ffmc.stdio.function._F_fprintf;
import com.github.jinahya.ffmc.stdio.function._F_fputc;
import com.github.jinahya.ffmc.stdio.function._F_fputs;
import com.github.jinahya.ffmc.stdio.function._F_fread;
import com.github.jinahya.ffmc.stdio.function._F_freopen;
import com.github.jinahya.ffmc.stdio.function._F_fscanf;
import com.github.jinahya.ffmc.stdio.function._F_fseek;
import com.github.jinahya.ffmc.stdio.function._F_fsetpos;
import com.github.jinahya.ffmc.stdio.function._F_ftell;
import com.github.jinahya.ffmc.stdio.function._F_fwrite;
import com.github.jinahya.ffmc.stdio.function._F_getc;
import com.github.jinahya.ffmc.stdio.function._F_getchar;
import com.github.jinahya.ffmc.stdio.function._F_perror;
import com.github.jinahya.ffmc.stdio.function._F_printf;
import com.github.jinahya.ffmc.stdio.function._F_putc;
import com.github.jinahya.ffmc.stdio.function._F_putchar;
import com.github.jinahya.ffmc.stdio.function._F_puts;
import com.github.jinahya.ffmc.stdio.function._F_remove;
import com.github.jinahya.ffmc.stdio.function._F_rename;
import com.github.jinahya.ffmc.stdio.function._F_rewind;
import com.github.jinahya.ffmc.stdio.function._F_scanf;
import com.github.jinahya.ffmc.stdio.function._F_setbuf;
import com.github.jinahya.ffmc.stdio.function._F_setvbuf;
import com.github.jinahya.ffmc.stdio.function._F_snprintf;
import com.github.jinahya.ffmc.stdio.function._F_sscanf;
import com.github.jinahya.ffmc.stdio.function._F_tmpfile;
import com.github.jinahya.ffmc.stdio.function._F_tmpnam;
import com.github.jinahya.ffmc.stdio.function._F_ungetc;

import org.jspecify.annotations.Nullable;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireScanfArgs;
import static com.github.jinahya.ffmc.internal.Segments.requireWritableBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireNonNULL;
import static com.github.jinahya.ffmc.internal.Segments.requireString;
import static com.github.jinahya.ffmc.internal.Segments.terminated;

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
         * Values of {@code <stdio.h>}, per C library known; see {@link com.github.jinahya.ffmc.internal.Libc}.
         * <p>
         * The values were taken by compiling against each library's {@code <stdio.h>}: glibc 2.43 (Ubuntu), musl
         * (Alpine), and macOS (libSystem). {@code sizeof(fpos_t)} was taken likewise, on aarch64: glibc 2.41 (Debian),
         * musl (Alpine), and macOS (arm64); its alignment is 8 on each.
         */
        private enum Values {

            GLIBC(8192, 4096, 16, 20, 238328, 16),

            MUSL(1024, 4096, 1000, 20, 10000, 16),

            DARWIN(1024, 1024, 20, 1024, 308915776, 8);

            Values(final int bufsiz, final int filenameMax, final int fopenMax, final int lTmpnam, final int tmpMax,
                   final int fposT) {
                this.bufsiz = bufsiz;
                this.filenameMax = filenameMax;
                this.fopenMax = fopenMax;
                this.lTmpnam = lTmpnam;
                this.tmpMax = tmpMax;
                this.fposT = fposT;
            }

            private final int bufsiz;

            private final int filenameMax;

            private final int fopenMax;

            private final int lTmpnam;

            private final int tmpMax;

            /**
             * {@code sizeof(fpos_t)}; a type, not a macro, kept here as it is known per C library as well.
             */
            private final int fposT;
        }

        private static final SymbolLookup LOOKUP = Linker.nativeLinker().defaultLookup();

        /**
         * The values of the C library of the current platform; empty if not known.
         */
        private static final Optional<Values> LIBC = Libc.current().map(l -> Values.valueOf(l.name()));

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

        private static Values libc(final String macro) {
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

    // ------------------------------------------------------------------------------------------------------- checks

    /**
     * Checks that the specified segment is a {@code FILE *}; i.e. neither {@code null} nor {@link MemorySegment#NULL}.
     *
     * @param stream the segment to check.
     * @return the {@code stream}.
     * @throws NullPointerException     if {@code stream} is {@code null}.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     */
    private static MemorySegment requireStream(final MemorySegment stream) {
        return requireNonNULL(stream, "stream");
    }

    /**
     * Returns a copy of the specified variadic arguments, with each {@link String} replaced by a native copy of it.
     *
     * @param arena an arena for allocating the copies.
     * @param args  the variadic arguments.
     * @return a copy of {@code args}.
     */
    private static Object[] varargs(final Arena arena, final Object[] args) {
        Objects.requireNonNull(args, "args is null");
        final var copy = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            copy[i] = args[i] instanceof String s ? arena.allocateFrom(s) : args[i];
        }
        return copy;
    }

    // ------------------------------------------------------------------------------------------------------ fpos_t

    /**
     * Returns the layout of {@code fpos_t}; the type of a file position for {@code fgetpos} and {@code fsetpos}.
     * <p>
     * {@code fpos_t} is opaque; allocate one with this layout, e.g. {@code arena.allocate(Stdio.fpos_t())}, and pass it
     * to {@link #fgetpos(MemorySegment, MemorySegment) fgetpos}.
     *
     * @return the layout of {@code fpos_t}; {@code 16} bytes on glibc and musl, {@code 8} on macOS; aligned to
     *         {@code 8} bytes.
     * @throws UnsupportedOperationException if the size is not known for the current platform.
     */
    public static MemoryLayout fpos_t() {
        return MemoryLayout.sequenceLayout(Macro.libc("fpos_t").fposT, ValueLayout.JAVA_BYTE)
                .withByteAlignment(Long.BYTES)
                .withName("fpos_t");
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

    private static int _fclose(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fclose.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Flushes and closes the specified stream using C's {@code fclose}.
     * <p>
     * The stream must not be used afterward, whether or not the call succeeds; a second {@code fclose} on it is
     * undefined behaviour in C, and may crash the JVM.
     *
     * @param stream a {@code FILE *} returned by {@link #fopen(Arena, String, String) fopen},
     *               {@link #freopen(Arena, String, String, MemorySegment) freopen}, or {@link #tmpfile() tmpfile}.
     * @return {@code 0} on success; {@code EOF} if an error was detected.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fclose(final MemorySegment stream) throws Throwable {
        return _fclose(requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Invokes C's {@code feof} with the specified stream.
     *
     * @param stream a segment holding a {@code FILE *}.
     * @return the result of {@code feof}.
     * @throws Throwable if the invocation fails.
     */
    private static int _feof(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_feof.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Tests the end-of-file indicator of the specified stream using C's {@code feof}.
     * <p>
     * The indicator is sticky: it stays set until {@link #clearerr(MemorySegment) clearerr}, {@code rewind}, or a
     * successful {@code fseek} or {@code fsetpos} on the stream.
     *
     * @param stream a {@code FILE *}, e.g. {@link Macro#stdin() stdin}; must not be {@link MemorySegment#NULL}.
     * @return non-zero if the end-of-file indicator of {@code stream} is set; {@code 0} otherwise.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int feof(final MemorySegment stream) throws Throwable {
        if (Objects.requireNonNull(stream, "stream is null").equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("stream is NULL");
        }
        return _feof(stream);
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
     * @param stream a {@code FILE *}, e.g. {@code stdout}; must not be {@link MemorySegment#NULL}.
     * @return non-zero if the error indicator of {@code stream} is set; {@code 0} otherwise.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int ferror(final MemorySegment stream) throws Throwable {
        if (Objects.requireNonNull(stream, "stream is null").equals(MemorySegment.NULL)) {
            throw new IllegalArgumentException("stream is NULL");
        }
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

    private static int _fgetc(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fgetc.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Reads the next character from the specified stream using C's {@code fgetc}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the character read, as an {@code unsigned char} converted to an {@code int}; or {@code EOF} at
     *         end-of-file, or on a read error; tell them apart with {@link #feof(MemorySegment) feof} and
     *         {@link #ferror(MemorySegment) ferror}.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fgetc(final MemorySegment stream) throws Throwable {
        return _fgetc(requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fgetpos(final MemorySegment stream, final MemorySegment pos) throws Throwable {
        final int result = (int) _F_fgetpos.HANDLE.invokeExact(stream, pos);
        return result;
    }

    /**
     * Stores the current file position of the specified stream into the specified {@code fpos_t} using C's
     * {@code fgetpos}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param pos    an {@code fpos_t}, e.g. {@code arena.allocate(Stdio.fpos_t())}; at least
     *               {@link #fpos_t() fpos_t()}{@code .byteSize()} bytes.
     * @return {@code 0} on success; non-zero on failure, with {@code errno} set.
     * @throws IllegalArgumentException      if {@code stream} or {@code pos} is {@link MemorySegment#NULL}, or
     *                                       {@code pos} is smaller than an {@code fpos_t}.
     * @throws UnsupportedOperationException if the size of {@code fpos_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fgetpos(final MemorySegment stream, final MemorySegment pos) throws Throwable {
        return _fgetpos(requireStream(stream), requireWritableBytes(pos, fpos_t().byteSize(), "pos"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _fgets(final MemorySegment s, final int n, final MemorySegment stream)
            throws Throwable {
        return (MemorySegment) _F_fgets.HANDLE.invokeExact(s, n, stream);
    }

    /**
     * Reads at most {@code n - 1} characters, up to and including a newline, from the specified stream into the
     * specified array using C's {@code fgets}; a null character is written after them.
     *
     * @param s      the array to read into; at least {@code n} bytes.
     * @param n      the size of the array; at least {@code 1}.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return a zero-length segment whose address is {@code s}'s on success; or {@link MemorySegment#NULL} if
     *         end-of-file was met before any character was read, or a read error occurred.
     * @throws IllegalArgumentException if {@code s} or {@code stream} is {@link MemorySegment#NULL}, {@code n} is less
     *                                  than {@code 1}, or {@code s} is smaller than {@code n} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static MemorySegment fgets(final MemorySegment s, final int n, final MemorySegment stream)
            throws Throwable {
        if (n < 1) {
            throw new IllegalArgumentException("n(" + n + ") < 1");
        }
        return _fgets(requireWritableBytes(s, n, "s"), n, requireStream(stream));
    }

    /**
     * Reads at most {@code n - 1} characters, up to and including a newline, from the specified stream using C's
     * {@code fgets}, and returns them as a string.
     * <p>
     * The array C reads into, of {@code n} bytes, is allocated in {@code arena}.
     *
     * @param arena  an arena for allocating the array of {@code n} bytes.
     * @param n      the size of the array, including the terminating null character.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the characters read, including the newline if any, decoded as UTF-8; or {@code null} if end-of-file was
     *         met before any character was read, or a read error occurred.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String fgets(final Arena arena, final int n, final MemorySegment stream)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(stream, "stream is null");
        final var s = arena.allocate(n);
        return Optional.of(_fgets(s, n, stream))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> s.getString(0L))
                .orElse(null);
    }

    /**
     * Reads at most {@code n - 1} characters, up to and including a newline, from the specified stream using C's
     * {@code fgets}, and returns them as a string.
     * <p>
     * The array C reads into, of {@code n} bytes, is allocated in a temporary arena, freed before this method
     * returns.
     *
     * @param n      the size of the array, including the terminating null character.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the characters read, including the newline if any, decoded as UTF-8; or {@code null} if end-of-file was
     *         met before any character was read, or a read error occurred.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String fgets(final int n, final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(stream, "stream is null");
        try (var arena = Arena.ofConfined()) {
            return fgets(arena, n, stream);
        }
    }

    // ----------------------------------------------------------------------------------------------------------- fopen

    private static MemorySegment _fopen(final MemorySegment filename, final MemorySegment mode) throws Throwable {
        return (MemorySegment) _F_fopen.HANDLE.invokeExact(filename, mode);
    }

    /**
     * Opens the file of the specified name using C's {@code fopen}.
     *
     * @param filename a segment holding the null-terminated name of the file.
     * @param mode     a segment holding the null-terminated mode; e.g. {@code "r"}, {@code "w"}, {@code "a+"}.
     * @return a zero-length segment whose address is the {@code FILE *} of the opened stream, to be closed with
     *         {@link #fclose(MemorySegment) fclose}; or {@link MemorySegment#NULL} on failure.
     * @throws IllegalArgumentException if {@code filename} or {@code mode} is {@link MemorySegment#NULL}, or has no
     *                                  null character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static MemorySegment fopen(final MemorySegment filename, final MemorySegment mode) throws Throwable {
        return _fopen(requireString(filename, "filename"), requireString(mode, "mode"));
    }

    /**
     * Opens the file of the specified name using C's {@code fopen}.
     *
     * @param arena    an arena for allocating the native copies of {@code filename} and {@code mode}.
     * @param filename the name of the file; encoded as UTF-8.
     * @param mode     the mode, e.g. {@code "r"}, {@code "w"}, {@code "a+"}; encoded as UTF-8.
     * @return a zero-length segment whose address is the {@code FILE *} of the opened stream, to be closed with
     *         {@link #fclose(MemorySegment) fclose}; or {@link MemorySegment#NULL} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment fopen(final Arena arena, final String filename, final String mode) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(filename, "filename is null");
        Objects.requireNonNull(mode, "mode is null");
        return _fopen(arena.allocateFrom(filename), arena.allocateFrom(mode));
    }

    /**
     * Opens the file of the specified name using C's {@code fopen}.
     * <p>
     * The name and the mode are copied into a temporary arena, freed before this method returns; the stream itself is
     * not of that arena.
     *
     * @param filename the name of the file; encoded as UTF-8.
     * @param mode     the mode, e.g. {@code "r"}, {@code "w"}, {@code "a+"}; encoded as UTF-8.
     * @return a zero-length segment whose address is the {@code FILE *} of the opened stream, to be closed with
     *         {@link #fclose(MemorySegment) fclose}; or {@link MemorySegment#NULL} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment fopen(final String filename, final String mode) throws Throwable {
        Objects.requireNonNull(filename, "filename is null");
        Objects.requireNonNull(mode, "mode is null");
        try (var arena = Arena.ofConfined()) {
            return fopen(arena, filename, mode);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fprintf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return (int) _F_fprintf.FUNCTION.invoke(List.of(stream, format), args);
    }

    /**
     * Writes output, under control of the specified format, to the specified stream using C's {@code fprintf}.
     * <p>
     * See {@link #printf(Arena, String, Object...) printf} for how {@code args} are passed. As in C, arguments that do
     * not match the conversion specifications of {@code format} are undefined behaviour, and may crash the JVM.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format a segment holding the null-terminated format.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes written, or a negative value on failure.
     * @throws IllegalArgumentException if {@code stream} or {@code format} is {@link MemorySegment#NULL},
     *                                  {@code format} has no null character within its bounds, or an argument is of an
     *                                  unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int fprintf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return _fprintf(requireStream(stream), requireString(format, "format"), Objects.requireNonNull(args));
    }

    /**
     * Writes output, under control of the specified format, to the specified stream using C's {@code fprintf}.
     * <p>
     * See {@link #printf(Arena, String, Object...) printf} for how {@code args} are passed.
     *
     * @param arena  an arena for allocating the native copies of {@code format}, and of {@link String} arguments.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes written, or a negative value on failure.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int fprintf(final Arena arena, final MemorySegment stream, final String format,
                              final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(stream, "stream is null");
        Objects.requireNonNull(format, "format is null");
        return _fprintf(stream, arena.allocateFrom(format), varargs(arena, args));
    }

    /**
     * Writes output, under control of the specified format, to the specified stream using C's {@code fprintf}.
     * <p>
     * See {@link #printf(Arena, String, Object...) printf} for how {@code args} are passed. The format, and
     * {@link String} arguments, are copied into a temporary arena, freed before this method returns.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes written, or a negative value on failure.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int fprintf(final MemorySegment stream, final String format, final Object... args)
            throws Throwable {
        Objects.requireNonNull(stream, "stream is null");
        Objects.requireNonNull(format, "format is null");
        try (var arena = Arena.ofConfined()) {
            return fprintf(arena, stream, format, args);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fputc(final int c, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_fputc.HANDLE.invokeExact(c, stream);
        return result;
    }

    /**
     * Writes the specified character to the specified stream using C's {@code fputc}.
     *
     * @param c      the character; converted to an {@code unsigned char} by C, i.e. only its low 8 bits are written.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the character written, or {@code EOF} on failure.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fputc(final int c, final MemorySegment stream) throws Throwable {
        return _fputc(c, requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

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
     * @throws Throwable if the invocation fails.
     */
    public static int fputs(final Arena arena, final String s, final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        Objects.requireNonNull(stream, "stream is null");
        return _fputs(arena.allocateFrom(s), stream);
    }

    /**
     * Writes the specified string to the specified stream using C's {@code fputs}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. No newline is appended; see
     * {@link #fputs(Arena, String, MemorySegment)} for buffering.
     *
     * @param s      the string to write; encoded as UTF-8.
     * @param stream a {@code FILE *}, e.g. {@link Macro#stderr() stderr}; must not be {@link MemorySegment#NULL}.
     * @return a non-negative value on success, or {@code EOF} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int fputs(final String s, final MemorySegment stream) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        Objects.requireNonNull(stream, "stream is null");
        try (var arena = Arena.ofConfined()) {
            return fputs(arena, s, stream);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _fread(final MemorySegment ptr, final long size, final long nmemb,
                               final MemorySegment stream)
            throws Throwable {
        final long result = (long) _F_fread.HANDLE.invokeExact(ptr, size, nmemb, stream);
        return result;
    }

    /**
     * Returns the number of bytes of {@code nmemb} elements of {@code size} bytes.
     *
     * @param size  the size of each element; checked with {@link Stddef#requireValidSize_t(long)}.
     * @param nmemb the number of elements; checked with {@link Stddef#requireValidSize_t(long)}.
     * @return {@code size * nmemb}.
     * @throws IllegalArgumentException if {@code size} or {@code nmemb} is not a valid {@code size_t}, or the product
     *                                  overflows a {@code long}.
     */
    private static long bytes(final long size, final long nmemb) {
        Stddef.requireValidSize_t(size);
        Stddef.requireValidSize_t(nmemb);
        try {
            return Math.multiplyExact(size, nmemb);
        } catch (final ArithmeticException ae) {
            throw new IllegalArgumentException("size(" + size + ") * nmemb(" + nmemb + ") overflows", ae);
        }
    }

    /**
     * Reads up to {@code nmemb} elements, of {@code size} bytes each, from the specified stream into the specified
     * array using C's {@code fread}.
     *
     * @param ptr    the array to read into; at least {@code size * nmemb} bytes.
     * @param size   the size of each element, in bytes.
     * @param nmemb  the number of elements.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the number of elements read; less than {@code nmemb} only at end-of-file, or on a read error.
     * @throws IllegalArgumentException if {@code ptr} or {@code stream} is {@link MemorySegment#NULL}, {@code size} or
     *                                  {@code nmemb} is not a valid {@code size_t}, or {@code ptr} is smaller than
     *                                  {@code size * nmemb} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static long fread(final MemorySegment ptr, final long size, final long nmemb, final MemorySegment stream)
            throws Throwable {
        return _fread(requireWritableBytes(ptr, bytes(size, nmemb), "ptr"), size, nmemb, requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _freopen(final MemorySegment filename, final MemorySegment mode,
                                          final MemorySegment stream)
            throws Throwable {
        return (MemorySegment) _F_freopen.HANDLE.invokeExact(filename, mode, stream);
    }

    /**
     * Opens the file of the specified name, or changes the mode of the specified stream, and associates the stream with
     * it, using C's {@code freopen}; the original file of the stream is closed first.
     *
     * @param filename a segment holding the null-terminated name of the file; or {@link MemorySegment#NULL} to change
     *                 the mode of {@code stream}'s current file.
     * @param mode     a segment holding the null-terminated mode.
     * @param stream   a {@code FILE *}, e.g. {@link Macro#stdout() stdout}; must not be {@link MemorySegment#NULL}.
     * @return a zero-length segment whose address is {@code stream}'s, or {@link MemorySegment#NULL} on failure.
     * @throws IllegalArgumentException if {@code mode} or {@code stream} is {@link MemorySegment#NULL}, or
     *                                  {@code filename} or {@code mode} has no null character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static MemorySegment freopen(final MemorySegment filename, final MemorySegment mode, final MemorySegment stream)
            throws Throwable {
        if (!Objects.requireNonNull(filename, "filename is null").equals(MemorySegment.NULL)) {
            requireString(filename, "filename");
        }
        return _freopen(filename, requireString(mode, "mode"), requireStream(stream));
    }

    /**
     * Opens the file of the specified name, or changes the mode of the specified stream, and associates the stream with
     * it, using C's {@code freopen}; the original file of the stream is closed first.
     *
     * @param arena    an arena for allocating the native copies of {@code filename} and {@code mode}.
     * @param filename the name of the file, encoded as UTF-8; or {@code null} to change the mode of {@code stream}'s
     *                 current file.
     * @param mode     the mode; encoded as UTF-8.
     * @param stream   a {@code FILE *}, e.g. {@link Macro#stdout() stdout}; must not be {@link MemorySegment#NULL}.
     * @return a zero-length segment whose address is {@code stream}'s, or {@link MemorySegment#NULL} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment freopen(final Arena arena, final @Nullable String filename, final String mode,
                                        final MemorySegment stream)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(mode, "mode is null");
        Objects.requireNonNull(stream, "stream is null");
        return _freopen(filename == null ? MemorySegment.NULL : arena.allocateFrom(filename),
                        arena.allocateFrom(mode), stream);
    }

    /**
     * Opens the file of the specified name, or changes the mode of the specified stream, and associates the stream with
     * it, using C's {@code freopen}; the original file of the stream is closed first.
     * <p>
     * The name and the mode are copied into a temporary arena, freed before this method returns.
     *
     * @param filename the name of the file, encoded as UTF-8; or {@code null} to change the mode of {@code stream}'s
     *                 current file.
     * @param mode     the mode; encoded as UTF-8.
     * @param stream   a {@code FILE *}, e.g. {@link Macro#stdout() stdout}; must not be {@link MemorySegment#NULL}.
     * @return a zero-length segment whose address is {@code stream}'s, or {@link MemorySegment#NULL} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment freopen(final @Nullable String filename, final String mode,
                                        final MemorySegment stream)
            throws Throwable {
        Objects.requireNonNull(mode, "mode is null");
        Objects.requireNonNull(stream, "stream is null");
        try (var arena = Arena.ofConfined()) {
            return freopen(arena, filename, mode, stream);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fscanf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return (int) _F_fscanf.FUNCTION.invoke(List.of(stream, format), args);
    }

    /**
     * Reads input from the specified stream, under control of the specified format, using C's {@code fscanf}.
     * <p>
     * See {@link #scanf(Arena, String, Object...) scanf} for how {@code args} are passed.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format a segment holding the null-terminated format.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code stream} or {@code format} is {@link MemorySegment#NULL},
     *                                  {@code format} has no null character within its bounds, or an argument is of an
     *                                  unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int fscanf(final MemorySegment stream, final MemorySegment format, final Object... args)
            throws Throwable {
        return _fscanf(requireStream(stream), requireString(format, "format"), requireScanfArgs(args));
    }

    /**
     * Reads input from the specified stream, under control of the specified format, using C's {@code fscanf}.
     * <p>
     * See {@link #scanf(Arena, String, Object...) scanf} for how {@code args} are passed.
     *
     * @param arena  an arena for allocating the native copy of {@code format}.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param format the format; encoded as UTF-8.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}, or an argument is of an
     *                                  unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int fscanf(final Arena arena, final MemorySegment stream, final String format,
                             final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        requireStream(stream);
        Objects.requireNonNull(format, "format is null");
        return _fscanf(stream, Segments.allocateString(arena, format), requireScanfArgs(args));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fseek(final MemorySegment stream, final long offset, final int whence) throws Throwable {
        final int result = (int) _F_fseek.HANDLE.invokeExact(stream, offset, whence);
        return result;
    }

    /**
     * Sets the file position of the specified stream using C's {@code fseek}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param offset the offset, in bytes for a binary stream, relative to {@code whence}; for a text stream, either
     *               {@code 0}, or a value returned by {@link #ftell(MemorySegment) ftell} with {@code SEEK_SET}.
     * @param whence {@link Macro#SEEK_SET() SEEK_SET}, {@link Macro#SEEK_CUR() SEEK_CUR}, or
     *               {@link Macro#SEEK_END() SEEK_END}.
     * @return {@code 0} on success; non-zero for a request that cannot be satisfied.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}, or {@code offset} does not fit
     *                                  in C's {@code long}.
     * @throws Throwable                if the invocation fails.
     */
    public static int fseek(final MemorySegment stream, final long offset, final int whence) throws Throwable {
        return _fseek(requireStream(stream), Handles.requireValidLong(offset, "offset"), whence);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _fsetpos(final MemorySegment stream, final MemorySegment pos) throws Throwable {
        final int result = (int) _F_fsetpos.HANDLE.invokeExact(stream, pos);
        return result;
    }

    /**
     * Sets the file position of the specified stream to the specified {@code fpos_t} using C's {@code fsetpos}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param pos    an {@code fpos_t} stored by {@link #fgetpos(MemorySegment, MemorySegment) fgetpos} on the same
     *               stream; at least {@link #fpos_t() fpos_t()}{@code .byteSize()} bytes.
     * @return {@code 0} on success; non-zero on failure, with {@code errno} set.
     * @throws IllegalArgumentException      if {@code stream} or {@code pos} is {@link MemorySegment#NULL}, or
     *                                       {@code pos} is smaller than an {@code fpos_t}.
     * @throws UnsupportedOperationException if the size of {@code fpos_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fsetpos(final MemorySegment stream, final MemorySegment pos) throws Throwable {
        return _fsetpos(requireStream(stream), requireBytes(pos, fpos_t().byteSize(), "pos"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _ftell(final MemorySegment stream) throws Throwable {
        final long result = (long) _F_ftell.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Returns the file position of the specified stream using C's {@code ftell}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the file position; the number of bytes from the beginning of the file for a binary stream. Or {@code -1L}
     *         on failure, with {@code errno} set.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static long ftell(final MemorySegment stream) throws Throwable {
        return _ftell(requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _fwrite(final MemorySegment ptr, final long size, final long nmemb,
                                final MemorySegment stream)
            throws Throwable {
        final long result = (long) _F_fwrite.HANDLE.invokeExact(ptr, size, nmemb, stream);
        return result;
    }

    /**
     * Writes {@code nmemb} elements, of {@code size} bytes each, from the specified array to the specified stream using
     * C's {@code fwrite}.
     *
     * @param ptr    the array to write from; at least {@code size * nmemb} bytes.
     * @param size   the size of each element, in bytes.
     * @param nmemb  the number of elements.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the number of elements written; less than {@code nmemb} only on a write error.
     * @throws IllegalArgumentException if {@code ptr} or {@code stream} is {@link MemorySegment#NULL}, {@code size} or
     *                                  {@code nmemb} is not a valid {@code size_t}, or {@code ptr} is smaller than
     *                                  {@code size * nmemb} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static long fwrite(final MemorySegment ptr, final long size, final long nmemb, final MemorySegment stream)
            throws Throwable {
        return _fwrite(requireBytes(ptr, bytes(size, nmemb), "ptr"), size, nmemb, requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _getc(final MemorySegment stream) throws Throwable {
        final int result = (int) _F_getc.HANDLE.invokeExact(stream);
        return result;
    }

    /**
     * Reads the next character from the specified stream using C's {@code getc}; the same as
     * {@link #fgetc(MemorySegment) fgetc}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the character read, as an {@code unsigned char} converted to an {@code int}; or {@code EOF} at
     *         end-of-file, or on a read error.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int getc(final MemorySegment stream) throws Throwable {
        return _getc(requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _getchar() throws Throwable {
        final int result = (int) _F_getchar.HANDLE.invokeExact();
        return result;
    }

    /**
     * Reads the next character from {@code stdin} using C's {@code getchar}.
     * <p>
     * C's {@code stdin} and {@link System#in} share the process's standard input but have separate buffers; input
     * buffered by one is not seen by the other.
     *
     * @return the character read, as an {@code unsigned char} converted to an {@code int}; or {@code EOF} at
     *         end-of-file, or on a read error.
     * @throws Throwable if the invocation fails.
     */
    public static int getchar() throws Throwable {
        return _getchar();
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static void _perror(final MemorySegment s) throws Throwable {
        _F_perror.HANDLE.invokeExact(s);
    }

    /**
     * Writes the specified prefix, if any, and the message of the current {@code errno} to {@code stderr} using C's
     * {@code perror}.
     * <p>
     * The {@code errno} read is C's, of the current thread; note that the JVM itself may change it between calls.
     *
     * @param s a segment holding the null-terminated prefix; or {@link MemorySegment#NULL}, or an empty string, for
     *          none.
     * @throws IllegalArgumentException if {@code s} has no null character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static void perror(final MemorySegment s) throws Throwable {
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireString(s, "s");
        }
        _perror(s);
    }

    /**
     * Writes the specified prefix, if any, and the message of the current {@code errno} to {@code stderr} using C's
     * {@code perror}.
     *
     * @param arena an arena for allocating the native copy of {@code s}.
     * @param s     the prefix, encoded as UTF-8; or {@code null}, or an empty string, for none.
     * @throws Throwable if the invocation fails.
     */
    public static void perror(final Arena arena, final @Nullable String s) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        _perror(s == null ? MemorySegment.NULL : arena.allocateFrom(s));
    }

    /**
     * Writes the specified prefix, if any, and the message of the current {@code errno} to {@code stderr} using C's
     * {@code perror}.
     * <p>
     * The prefix is copied into a temporary arena, freed before this method returns.
     *
     * @param s the prefix, encoded as UTF-8; or {@code null}, or an empty string, for none.
     * @throws Throwable if the invocation fails.
     */
    public static void perror(final @Nullable String s) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            perror(arena, s);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _printf(final MemorySegment format, final Object... args) throws Throwable {
        return (int) _F_printf.FUNCTION.invoke(List.of(format), args);
    }

    /**
     * Writes output, under control of the specified format, to {@code stdout} using C's {@code printf}.
     *
     * @param format a segment holding the null-terminated format.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes written, or a negative value on failure.
     * @throws IllegalArgumentException if {@code format} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds, or an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     * @see #printf(Arena, String, Object...)
     */
    static int printf(final MemorySegment format, final Object... args) throws Throwable {
        return _printf(requireString(format, "format"), Objects.requireNonNull(args));
    }

    /**
     * Writes output, under control of the specified format, to {@code stdout} using C's {@code printf}.
     * <p>
     * Each argument is passed as C's default argument promotions would pass it:
     * <ul>
     *   <li>{@link Integer}, {@link Short}, {@link Byte}, and {@link Character} as an {@code int}; for {@code %d},
     *   {@code %c}, ...</li>
     *   <li>{@link Long} as an 8-byte integer; for {@code %lld}, or {@code %ld} where {@code long} is 8 bytes.</li>
     *   <li>{@link Double} and {@link Float} as a {@code double}; for {@code %f}, {@code %g}, ...</li>
     *   <li>{@link MemorySegment} as a pointer; for {@code %s} (a null-terminated string), {@code %p}, ...</li>
     *   <li>{@link String} as a pointer to a native copy of it, allocated with {@code arena}; for {@code %s}.</li>
     * </ul>
     * As in C, arguments that do not match the conversion specifications of {@code format} are undefined behaviour,
     * and may crash the JVM. C's {@code stdout} and {@link System#out} have separate buffers; see
     * {@link #puts(Arena, String) puts}.
     *
     * @param arena  an arena for allocating the native copies of {@code format}, and of {@link String} arguments.
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes written, or a negative value on failure.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int printf(final Arena arena, final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        return _printf(arena.allocateFrom(format), varargs(arena, args));
    }

    /**
     * Writes output, under control of the specified format, to {@code stdout} using C's {@code printf}.
     * <p>
     * See {@link #printf(Arena, String, Object...) printf} for how {@code args} are passed. The format, and
     * {@link String} arguments, are copied into a temporary arena, freed before this method returns.
     *
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes written, or a negative value on failure.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int printf(final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(format, "format is null");
        try (var arena = Arena.ofConfined()) {
            return printf(arena, format, args);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _putc(final int c, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_putc.HANDLE.invokeExact(c, stream);
        return result;
    }

    /**
     * Writes the specified character to the specified stream using C's {@code putc}; the same as
     * {@link #fputc(int, MemorySegment) fputc}.
     *
     * @param c      the character; converted to an {@code unsigned char} by C.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the character written, or {@code EOF} on failure.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int putc(final int c, final MemorySegment stream) throws Throwable {
        return _putc(c, requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _putchar(final int c) throws Throwable {
        final int result = (int) _F_putchar.HANDLE.invokeExact(c);
        return result;
    }

    /**
     * Writes the specified character to {@code stdout} using C's {@code putchar}.
     *
     * @param c the character; converted to an {@code unsigned char} by C.
     * @return the character written, or {@code EOF} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int putchar(final int c) throws Throwable {
        return _putchar(c);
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
     * Writes the specified null-terminated string, followed by a newline, to {@code stdout} using C's {@code puts}.
     *
     * @param s a segment holding a null-terminated string; must not be {@link MemorySegment#NULL}.
     * @return a non-negative value on success, or {@code EOF} on failure.
     * @throws IllegalArgumentException if {@code s} is {@link MemorySegment#NULL}, or has no null character within its
     *                                  bounds.
     * @throws Throwable                if the invocation fails.
     * @see #puts(Arena, String)
     */
    static int puts(final MemorySegment s) throws Throwable {
        return _puts(requireString(s, "s"));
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

    /**
     * Writes the specified string, followed by a newline, to {@code stdout} using C's {@code puts}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #puts(Arena, String)} for mixing C's {@code stdout} with {@link System#out}.
     *
     * @param s the string to write; encoded as UTF-8.
     * @return a non-negative value on success, or {@code EOF} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int puts(final String s) throws Throwable {
        Objects.requireNonNull(s, "s is null");
        try (var arena = Arena.ofConfined()) {
            return puts(arena, s);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _remove(final MemorySegment filename) throws Throwable {
        final int result = (int) _F_remove.HANDLE.invokeExact(filename);
        return result;
    }

    /**
     * Removes the file of the specified name using C's {@code remove}.
     *
     * @param filename a segment holding the null-terminated name of the file.
     * @return {@code 0} on success; non-zero on failure.
     * @throws IllegalArgumentException if {@code filename} is {@link MemorySegment#NULL}, or has no null character
     *                                  within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static int remove(final MemorySegment filename) throws Throwable {
        return _remove(requireString(filename, "filename"));
    }

    /**
     * Removes the file of the specified name using C's {@code remove}.
     *
     * @param arena    an arena for allocating the native copy of {@code filename}.
     * @param filename the name of the file; encoded as UTF-8.
     * @return {@code 0} on success; non-zero on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int remove(final Arena arena, final String filename) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(filename, "filename is null");
        return _remove(arena.allocateFrom(filename));
    }

    /**
     * Removes the file of the specified name using C's {@code remove}.
     * <p>
     * The name is copied into a temporary arena, freed before this method returns.
     *
     * @param filename the name of the file; encoded as UTF-8.
     * @return {@code 0} on success; non-zero on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int remove(final String filename) throws Throwable {
        Objects.requireNonNull(filename, "filename is null");
        try (var arena = Arena.ofConfined()) {
            return remove(arena, filename);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _rename(final MemorySegment old, final MemorySegment new_) throws Throwable {
        final int result = (int) _F_rename.HANDLE.invokeExact(old, new_);
        return result;
    }

    /**
     * Renames the file of the specified old name to the specified new name using C's {@code rename}.
     * <p>
     * C's parameter {@code new} is named {@code new_} here, as {@code new} is a Java keyword.
     *
     * @param old  a segment holding the null-terminated old name of the file.
     * @param new_ a segment holding the null-terminated new name of the file.
     * @return {@code 0} on success; non-zero on failure.
     * @throws IllegalArgumentException if {@code old} or {@code new_} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static int rename(final MemorySegment old, final MemorySegment new_) throws Throwable {
        return _rename(requireString(old, "old"), requireString(new_, "new"));
    }

    /**
     * Renames the file of the specified old name to the specified new name using C's {@code rename}.
     * <p>
     * C's parameter {@code new} is named {@code new_} here, as {@code new} is a Java keyword.
     *
     * @param arena an arena for allocating the native copies of {@code old} and {@code new_}.
     * @param old   the old name of the file; encoded as UTF-8.
     * @param new_  the new name of the file; encoded as UTF-8.
     * @return {@code 0} on success; non-zero on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int rename(final Arena arena, final String old, final String new_) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(old, "old is null");
        Objects.requireNonNull(new_, "new is null");
        return _rename(arena.allocateFrom(old), arena.allocateFrom(new_));
    }

    /**
     * Renames the file of the specified old name to the specified new name using C's {@code rename}.
     * <p>
     * C's parameter {@code new} is named {@code new_} here, as {@code new} is a Java keyword. The names are copied into
     * a temporary arena, freed before this method returns.
     *
     * @param old  the old name of the file; encoded as UTF-8.
     * @param new_ the new name of the file; encoded as UTF-8.
     * @return {@code 0} on success; non-zero on failure.
     * @throws Throwable if the invocation fails.
     */
    public static int rename(final String old, final String new_) throws Throwable {
        Objects.requireNonNull(old, "old is null");
        Objects.requireNonNull(new_, "new is null");
        try (var arena = Arena.ofConfined()) {
            return rename(arena, old, new_);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static void _rewind(final MemorySegment stream) throws Throwable {
        _F_rewind.HANDLE.invokeExact(stream);
    }

    /**
     * Sets the file position of the specified stream to the beginning of the file, and clears its error indicator,
     * using C's {@code rewind}.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static void rewind(final MemorySegment stream) throws Throwable {
        _rewind(requireStream(stream));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _scanf(final MemorySegment format, final Object... args) throws Throwable {
        return (int) _F_scanf.FUNCTION.invoke(List.of(format), args);
    }

    /**
     * Reads input from {@code stdin}, under control of the specified format, using C's {@code scanf}.
     *
     * @param format a segment holding the null-terminated format.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code format} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds, or an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     * @see #scanf(Arena, String, Object...)
     */
    static int scanf(final MemorySegment format, final Object... args) throws Throwable {
        return _scanf(requireString(format, "format"), requireScanfArgs(args));
    }

    /**
     * Reads input from {@code stdin}, under control of the specified format, using C's {@code scanf}.
     * <p>
     * Each argument is a nonempty writable native {@link MemorySegment} pointing to where a converted input item is stored; e.g.
     * {@code arena.allocate(ValueLayout.JAVA_INT)} for {@code %d}. As in C, a pointer to an object too small for its
     * conversion, such as a {@code %s} without a maximum field width, is undefined behaviour, and may crash the JVM.
     * C's {@code stdin} and {@link System#in} have separate buffers.
     *
     * @param arena  an arena for allocating the native copy of {@code format}.
     * @param format the format; encoded as UTF-8.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if an input failure occurred before the first
     *         conversion.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int scanf(final Arena arena, final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        return _scanf(Segments.allocateString(arena, format), requireScanfArgs(args));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static void _setbuf(final MemorySegment stream, final MemorySegment buf) throws Throwable {
        _F_setbuf.HANDLE.invokeExact(stream, buf);
    }

    /**
     * Sets the buffer of the specified stream using C's {@code setbuf}; must be called before any other operation on
     * the stream.
     * <p>
     * C keeps using {@code buf} until the stream is closed; the memory of {@code buf} must stay alive until then, e.g.
     * it must not be of an arena closed earlier.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param buf    the buffer, of at least {@link Macro#BUFSIZ() BUFSIZ} bytes; or {@link MemorySegment#NULL} to make
     *               the stream unbuffered.
     * @throws IllegalArgumentException      if {@code stream} is {@link MemorySegment#NULL}, or {@code buf} is smaller
     *                                       than {@code BUFSIZ} bytes.
     * @throws UnsupportedOperationException if {@code buf} is not {@link MemorySegment#NULL}, and {@code BUFSIZ} is not
     *                                       known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static void setbuf(final MemorySegment stream, final MemorySegment buf) throws Throwable {
        requireStream(stream);
        if (!Objects.requireNonNull(buf, "buf is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(buf, Macro.BUFSIZ(), "buf");
        }
        _setbuf(stream, buf);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _setvbuf(final MemorySegment stream, final MemorySegment buf, final int mode, final long size)
            throws Throwable {
        final int result = (int) _F_setvbuf.HANDLE.invokeExact(stream, buf, mode, size);
        return result;
    }

    /**
     * Sets the buffering mode, and optionally the buffer, of the specified stream using C's {@code setvbuf}; must be
     * called before any other operation on the stream.
     * <p>
     * C keeps using {@code buf} until the stream is closed; the memory of {@code buf} must stay alive until then.
     *
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @param buf    the buffer, of at least {@code size} bytes; or {@link MemorySegment#NULL} for one allocated by C.
     * @param mode   {@link Macro#_IOFBF() _IOFBF}, {@link Macro#_IOLBF() _IOLBF}, or {@link Macro#_IONBF() _IONBF}.
     * @param size   the size of the buffer, in bytes.
     * @return {@code 0} on success; non-zero for an invalid {@code mode}, or a request that cannot be honoured.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}, {@code size} is not a valid
     *                                  {@code size_t}, or {@code buf} is smaller than {@code size} bytes.
     * @throws Throwable                if the invocation fails.
     */
    public static int setvbuf(final MemorySegment stream, final MemorySegment buf, final int mode, final long size)
            throws Throwable {
        requireStream(stream);
        Stddef.requireValidSize_t(size);
        if (!Objects.requireNonNull(buf, "buf is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(buf, size, "buf");
        }
        return _setvbuf(stream, buf, mode, size);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _snprintf(final MemorySegment s, final long n, final MemorySegment format,
                                 final Object... args)
            throws Throwable {
        // the fixed size_t argument must be of the carrier of size_t, as invokeWithArguments does not narrow
        final Object n_ = Stddef.size_t().carrier() == long.class ? (Object) n : (Object) (int) n;
        return (int) _F_snprintf.FUNCTION.invoke(List.of(s, n_, format), args);
    }

    /**
     * Writes output, under control of the specified format, into the specified array, of at most {@code n} bytes
     * including the terminating null character, using C's {@code snprintf}.
     *
     * @param s      the array to write into; at least {@code n} bytes. Or {@link MemorySegment#NULL} with an {@code n}
     *               of {@code 0}, to only count the bytes that would be written.
     * @param n      the maximum number of bytes to write, including the terminating null character.
     * @param format a segment holding the null-terminated format.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes that would have been written had {@code n} been large enough, not counting the
     *         terminating null character; or a negative value on an encoding error.
     * @throws IllegalArgumentException if {@code n} is not a valid {@code size_t}, {@code s} is smaller than {@code n}
     *                                  bytes, {@code format} is {@link MemorySegment#NULL} or has no null character
     *                                  within its bounds, or an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int snprintf(final MemorySegment s, final long n, final MemorySegment format, final Object... args)
            throws Throwable {
        checkSnprintf(s, n);
        return _snprintf(s, n, requireString(format, "format"), Objects.requireNonNull(args));
    }

    /**
     * Writes output, under control of the specified format, using C's {@code snprintf}, and returns it as a string.
     * <p>
     * See {@link #printf(Arena, String, Object...) printf} for how {@code args} are passed. C's {@code snprintf} is
     * called twice: once with a {@code NULL} array, and an {@code n} of {@code 0}, to count the bytes of the output; and
     * once with an array of that many bytes, plus one for the terminating null character, allocated in {@code arena}.
     *
     * @param arena  an arena for allocating the native copies of {@code format}, and of {@link String} arguments, and
     *               the array written into.
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the output, decoded as UTF-8; or {@code null} on an encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String snprintf(final Arena arena, final String format, final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        final var format_ = arena.allocateFrom(format);
        final var args_ = varargs(arena, args);
        final int length = _snprintf(MemorySegment.NULL, 0L, format_, args_);
        if (length < 0) {
            return null;
        }
        final var s = arena.allocate(length + 1L);
        if (_snprintf(s, s.byteSize(), format_, args_) < 0) {
            return null;
        }
        return s.getString(0L);
    }

    /**
     * Writes output, under control of the specified format, using C's {@code snprintf}, and returns it as a string.
     * <p>
     * See {@link #snprintf(Arena, String, Object...)}; the copies, and the array written into, are allocated in a
     * temporary arena, freed before this method returns.
     *
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the output, decoded as UTF-8; or {@code null} on an encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String snprintf(final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(format, "format is null");
        try (var arena = Arena.ofConfined()) {
            return snprintf(arena, format, args);
        }
    }

    private static void checkSnprintf(final MemorySegment s, final long n) {
        Stddef.requireValidSize_t(n);
        if (Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            if (n != 0L) {
                throw new IllegalArgumentException("s is NULL, and n(" + n + ") is not 0");
            }
        } else if (n == 0L) {
            requireBytes(s, 0L, "s"); // writes nothing
        } else {
            requireWritableBytes(s, n, "s");
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _sprintf(final MemorySegment s, final MemorySegment format, final Object... args)
            throws Throwable {
        // Reject insufficient space before touching the destination.
        final int length = _snprintf(MemorySegment.NULL, 0L, format, args);
        if (length < 0) {
            return length; // an encoding error, which sprintf would meet as well
        }
        if (s.byteSize() <= length) {
            throw new IllegalArgumentException(
                    "s has " + s.byteSize() + " byte(s); at least " + (length + 1L) + " required");
        }
        // The output can grow between passes, for example if a shared string changes.
        final int written = _snprintf(s, length + 1L, format, args);
        if (written > length) {
            throw new IllegalArgumentException("formatted output grew between passes");
        }
        return written;
    }

    /**
     * Writes output, under control of the specified format, into the specified array using two calls to {@code snprintf}.
     * <p>
     * C's {@code sprintf} has no bound; this method first counts the bytes to be written, with {@code snprintf}, and
     * rejects an {@code s} too small for them, rather than let C write past it.
     *
     * @param s      the array to write into; large enough for the output and its terminating null character.
     * @param format a segment holding the null-terminated format.
     * @param args   the arguments for {@code format}.
     * @return the number of bytes written, not counting the terminating null character; or a negative value on an
     *         encoding error.
     * @throws IllegalArgumentException if {@code s} or {@code format} is {@link MemorySegment#NULL}, {@code format} has
     *                                  no null character within its bounds, {@code s} is too small for the output, or
     *                                  an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int sprintf(final MemorySegment s, final MemorySegment format, final Object... args) throws Throwable {
        return _sprintf(requireWritableBytes(s, 0L, "s"), requireString(format, "format"),
                        Objects.requireNonNull(args));
    }

    /**
     * Writes output, under control of the specified format, using two calls to C's {@code snprintf}, and returns it as
     * a string.
     * <p>
     * See {@link #printf(Arena, String, Object...) printf} for how {@code args} are passed. C's {@code sprintf} has no
     * bound; this method first counts the bytes of the output, with {@code snprintf}, and then writes them, with
     * {@code snprintf}, into an array of that many bytes, plus one for the terminating null character, allocated in
     * {@code arena}.
     *
     * @param arena  an arena for allocating the native copies of {@code format}, and of {@link String} arguments, and
     *               the array written into.
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the output, decoded as UTF-8; or {@code null} on an encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String sprintf(final Arena arena, final String format, final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        final var format_ = arena.allocateFrom(format);
        final var args_ = varargs(arena, args);
        final int length = _snprintf(MemorySegment.NULL, 0L, format_, args_);
        if (length < 0) {
            return null;
        }
        final var s = arena.allocate(length + 1L);
        if (_snprintf(s, s.byteSize(), format_, args_) < 0) {
            return null;
        }
        return s.getString(0L);
    }

    /**
     * Writes output, under control of the specified format, using two calls to C's {@code snprintf}, and returns it as
     * a string.
     * <p>
     * See {@link #sprintf(Arena, String, Object...)}; the copies, and the array written into, are allocated in a
     * temporary arena, freed before this method returns.
     *
     * @param format the format; encoded as UTF-8.
     * @param args   the arguments for {@code format}.
     * @return the output, decoded as UTF-8; or {@code null} on an encoding error.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static @Nullable String sprintf(final String format, final Object... args) throws Throwable {
        Objects.requireNonNull(format, "format is null");
        try (var arena = Arena.ofConfined()) {
            return sprintf(arena, format, args);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _sscanf(final MemorySegment s, final MemorySegment format, final Object... args)
            throws Throwable {
        return (int) _F_sscanf.FUNCTION.invoke(List.of(s, format), args);
    }

    /**
     * Reads input from the specified string, under control of the specified format, using C's {@code sscanf}.
     * <p>
     * See {@link #scanf(Arena, String, Object...) scanf} for how {@code args} are passed.
     *
     * @param s      a segment holding the null-terminated input.
     * @param format a segment holding the null-terminated format.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if the end of {@code s} was met before the first
     *         conversion.
     * @throws IllegalArgumentException if {@code s} or {@code format} is {@link MemorySegment#NULL}, or has no null
     *                                  character within its bounds, or an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    static int sscanf(final MemorySegment s, final MemorySegment format, final Object... args) throws Throwable {
        return _sscanf(requireString(s, "s"), requireString(format, "format"), requireScanfArgs(args));
    }

    /**
     * Reads input from the specified string, under control of the specified format, using C's {@code sscanf}.
     * <p>
     * See {@link #scanf(Arena, String, Object...) scanf} for how {@code args} are passed.
     *
     * @param arena  an arena for allocating the native copies of {@code s} and {@code format}.
     * @param s      the input; encoded as UTF-8.
     * @param format the format; encoded as UTF-8.
     * @param args   the pointers to store the converted input into.
     * @return the number of input items assigned; or {@code EOF} if the end of {@code s} was met before the first
     *         conversion.
     * @throws IllegalArgumentException if an argument is of an unsupported type.
     * @throws Throwable                if the invocation fails.
     */
    public static int sscanf(final Arena arena, final String s, final String format, final Object... args)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(s, "s is null");
        Objects.requireNonNull(format, "format is null");
        return _sscanf(Segments.allocateString(arena, s), Segments.allocateString(arena, format), requireScanfArgs(args));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _tmpfile() throws Throwable {
        return (MemorySegment) _F_tmpfile.HANDLE.invokeExact();
    }

    /**
     * Creates a temporary binary file, opened for update ({@code "wb+"}), using C's {@code tmpfile}; the file is
     * removed when it is closed, or when the process ends.
     *
     * @return a zero-length segment whose address is the {@code FILE *} of the file, to be closed with
     *         {@link #fclose(MemorySegment) fclose}; or {@link MemorySegment#NULL} on failure.
     * @throws Throwable if the invocation fails.
     */
    public static MemorySegment tmpfile() throws Throwable {
        return _tmpfile();
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _tmpnam(final MemorySegment s) throws Throwable {
        return (MemorySegment) _F_tmpnam.HANDLE.invokeExact(s);
    }

    /**
     * Generates a file name, not the name of an existing file, using C's {@code tmpnam}.
     * <p>
     * Another process may create a file of the name between this call and its use; prefer {@link #tmpfile() tmpfile}.
     *
     * @param s the array to store the name into, of at least {@link Macro#L_tmpnam() L_tmpnam} bytes; or
     *          {@link MemorySegment#NULL} for C's internal static array, which the next call overwrites.
     * @return a zero-length segment whose address is that of the null-terminated name, or {@link MemorySegment#NULL} if
     *         no name could be generated.
     * @throws IllegalArgumentException      if {@code s} is smaller than {@code L_tmpnam} bytes.
     * @throws UnsupportedOperationException if {@code s} is not {@link MemorySegment#NULL}, and {@code L_tmpnam} is not
     *                                       known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static MemorySegment tmpnam(final MemorySegment s) throws Throwable {
        if (!Objects.requireNonNull(s, "s is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(s, Macro.L_tmpnam(), "s");
        }
        return _tmpnam(s);
    }

    /**
     * Generates a file name, not the name of an existing file, using C's {@code tmpnam}, and returns it as a string.
     * <p>
     * The array C stores the name into, of {@link Macro#L_tmpnam() L_tmpnam} bytes, is allocated in {@code arena}; C's
     * internal static array is not used. Another process may create a file of the name between this call and its use;
     * prefer {@link #tmpfile() tmpfile}.
     *
     * @param arena an arena for allocating the array of {@code L_tmpnam} bytes.
     * @return the name, decoded as UTF-8; or {@code null} if no name could be generated.
     * @throws UnsupportedOperationException if {@code L_tmpnam} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String tmpnam(final Arena arena) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        final var s = arena.allocate(Macro.L_tmpnam());
        return Optional.of(_tmpnam(s))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> s.getString(0L))
                .orElse(null);
    }

    /**
     * Generates a file name, not the name of an existing file, using C's {@code tmpnam}, and returns it as a string.
     * <p>
     * The array C stores the name into, of {@link Macro#L_tmpnam() L_tmpnam} bytes, is allocated in a temporary arena,
     * freed before this method returns; C's internal static array is not used. Another process may create a file of
     * the name between this call and its use; prefer {@link #tmpfile() tmpfile}.
     *
     * @return the name, decoded as UTF-8; or {@code null} if no name could be generated.
     * @throws UnsupportedOperationException if {@code L_tmpnam} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static @Nullable String tmpnam() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            return tmpnam(arena);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _ungetc(final int c, final MemorySegment stream) throws Throwable {
        final int result = (int) _F_ungetc.HANDLE.invokeExact(c, stream);
        return result;
    }

    /**
     * Pushes the specified character back onto the specified stream using C's {@code ungetc}; it is returned by the
     * next read. Only one character of pushback is guaranteed.
     *
     * @param c      the character; converted to an {@code unsigned char} by C. With {@code EOF}, nothing is pushed.
     * @param stream a {@code FILE *}; must not be {@link MemorySegment#NULL}.
     * @return the character pushed back, or {@code EOF} on failure.
     * @throws IllegalArgumentException if {@code stream} is {@link MemorySegment#NULL}.
     * @throws Throwable                if the invocation fails.
     */
    public static int ungetc(final int c, final MemorySegment stream) throws Throwable {
        return _ungetc(c, requireStream(stream));
    }

    private Stdio() {
        throw new AssertionError("instantiation is not allowed");
    }
}
