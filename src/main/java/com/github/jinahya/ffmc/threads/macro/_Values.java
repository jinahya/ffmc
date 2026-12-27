package com.github.jinahya.ffmc.threads.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.lang.foreign.ValueLayout;
import java.util.Locale;
import java.util.Optional;

/**
 * Values for {@code <threads.h>}, per C library and architecture known, of 64 bits; see {@link Libc}.
 * <p>
 * The values were taken by compiling a C program, printing {@code sizeof} and {@code _Alignof} of {@code cnd_t},
 * {@code mtx_t}, {@code thrd_t}, {@code tss_t}, and {@code once_flag}, the enumeration constants, the bytes of a
 * {@code once_flag} initialized with {@code ONCE_FLAG_INIT}, and {@code TSS_DTOR_ITERATIONS}, against each library's
 * headers, on aarch64 and x86_64: glibc 2.41 (Debian; {@code gcc:latest}, {@code -std=c23}) and musl 1.2.6 (Alpine).
 * macOS has no {@code <threads.h>}, and its C library exports none of its functions.
 * <table>
 *   <caption>Values per C library</caption>
 *   <tr><th></th><th>glibc, aarch64</th><th>glibc, x86_64</th><th>musl, aarch64</th><th>musl, x86_64</th></tr>
 *   <tr><td>{@code cnd_t}</td><td colspan="4">48 bytes, aligned to 8</td></tr>
 *   <tr><td>{@code mtx_t}</td><td>48 bytes, aligned to 8</td><td colspan="3">40 bytes, aligned to 8</td></tr>
 *   <tr><td>{@code thrd_t}</td>
 *       <td colspan="2">{@code unsigned long}; 8 bytes</td>
 *       <td colspan="2">{@code struct __pthread *}; 8 bytes</td></tr>
 *   <tr><td>{@code tss_t}</td><td colspan="4">{@code unsigned int}; 4 bytes</td></tr>
 *   <tr><td>{@code once_flag}</td><td colspan="4">4 bytes, aligned to 4</td></tr>
 *   <tr><td>{@code ONCE_FLAG_INIT}</td><td colspan="4">{@code 00 00 00 00}</td></tr>
 *   <tr><td>{@code TSS_DTOR_ITERATIONS}</td><td colspan="4">4</td></tr>
 *   <tr><td>{@code thrd_success}, {@code thrd_busy}, {@code thrd_error}, {@code thrd_nomem}, {@code thrd_timedout}</td>
 *       <td colspan="4">0, 1, 2, 3, 4</td></tr>
 *   <tr><td>{@code mtx_plain}, {@code mtx_recursive}, {@code mtx_timed}</td><td colspan="4">0, 1, 2</td></tr>
 * </table>
 */
public enum _Values {

    GLIBC_AARCH64(48L, 48L),

    GLIBC_X86_64(48L, 40L),

    MUSL_AARCH64(48L, 40L),

    MUSL_X86_64(48L, 40L);

    /**
     * The values of the C library and the architecture of the current platform; empty if not known, or not of 64 bits.
     */
    private static final Optional<_Values> CURRENT;

    static {
        final var arch = switch (System.getProperty("os.arch", "").toLowerCase(Locale.ROOT)) {
            case "aarch64", "arm64" -> "AARCH64";
            case "amd64", "x86_64" -> "X86_64";
            default -> null;
        };
        CURRENT = Libc.current()
                .filter(l -> l != Libc.DARWIN && arch != null && ValueLayout.ADDRESS.byteSize() == Long.BYTES)
                .map(l -> valueOf(l.name() + '_' + arch));
    }

    /**
     * Returns the values of the C library of the current platform.
     *
     * @return the values of the C library of the current platform; empty if not known.
     */
    public static Optional<_Values> current() {
        return CURRENT;
    }

    /**
     * Returns the values of the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "mtx_t"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }

    _Values(final long cndT, final long mtxT) {
        this.cndT = cndT;
        this.mtxT = mtxT;
    }

    /**
     * {@code sizeof(cnd_t)}; aligned to {@code 8}.
     */
    public final long cndT;

    /**
     * {@code sizeof(mtx_t)}; aligned to {@code 8}.
     */
    public final long mtxT;

    // the values below are the same on each C library known

    /**
     * {@code sizeof(once_flag)}, and its alignment; {@code ONCE_FLAG_INIT} is all zero bytes.
     */
    public final long onceFlag = 4L;

    /**
     * {@code TSS_DTOR_ITERATIONS}.
     */
    public final int tssDtorIterations = 4;

    /**
     * {@code thrd_success}.
     */
    public final int thrdSuccess = 0;

    /**
     * {@code thrd_busy}.
     */
    public final int thrdBusy = 1;

    /**
     * {@code thrd_error}.
     */
    public final int thrdError = 2;

    /**
     * {@code thrd_nomem}.
     */
    public final int thrdNomem = 3;

    /**
     * {@code thrd_timedout}.
     */
    public final int thrdTimedout = 4;

    /**
     * {@code mtx_plain}.
     */
    public final int mtxPlain = 0;

    /**
     * {@code mtx_recursive}.
     */
    public final int mtxRecursive = 1;

    /**
     * {@code mtx_timed}.
     */
    public final int mtxTimed = 2;
}
