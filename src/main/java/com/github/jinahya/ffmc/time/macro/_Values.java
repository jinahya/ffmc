package com.github.jinahya.ffmc.time.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.lang.foreign.ValueLayout;
import java.util.Optional;

/**
 * Values for {@code <time.h>}, per C library known, of 64 bits; see {@link Libc}.
 * <p>
 * The values were taken by compiling a C program, printing the macros, {@code sizeof} of {@code time_t} and
 * {@code clock_t} and whether {@code (T)-1 < 0}, and {@code sizeof}, {@code _Alignof}, and {@code offsetof} of the
 * members of {@code struct tm} and {@code struct timespec}, against each library's headers, on aarch64: glibc 2.41
 * (Debian; {@code gcc:latest}, {@code -std=gnu23}), musl 1.2.6 (Alpine), and macOS (arm64, libSystem).
 * <table>
 *   <caption>Values per C library</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code CLOCKS_PER_SEC}</td><td>1000000</td><td>1000000</td><td>1000000</td></tr>
 *   <tr><td>{@code TIME_UTC}</td><td>1</td><td>1</td><td>1</td></tr>
 *   <tr><td>{@code TIME_MONOTONIC}, {@code TIME_ACTIVE}, {@code TIME_THREAD_ACTIVE}</td>
 *       <td colspan="3">not defined</td></tr>
 *   <tr><td>{@code time_t}</td><td colspan="3">8 bytes, signed</td></tr>
 *   <tr><td>{@code clock_t}</td><td>8 bytes, signed</td><td>8 bytes, signed</td><td>8 bytes, unsigned</td></tr>
 *   <tr><td>{@code struct tm}</td>
 *       <td colspan="3">56 bytes, aligned to 8; the nine {@code int} members in the order of the standard from 0,
 *       then {@code tm_gmtoff} at 40 and {@code tm_zone} at 48</td></tr>
 *   <tr><td>{@code struct timespec}</td>
 *       <td colspan="3">16 bytes, aligned to 8; {@code tv_sec} at 0, {@code tv_nsec} at 8</td></tr>
 *   <tr><td>{@code timespec_getres}</td><td>exported</td><td>not exported</td><td>not exported</td></tr>
 * </table>
 */
public enum _Values {

    GLIBC(1000000L, 1, true),

    MUSL(1000000L, 1, true),

    DARWIN(1000000L, 1, false);

    /**
     * The values of the C library of the current platform; empty if not known, or not of 64 bits (whose sizes were
     * not measured).
     */
    private static final Optional<_Values> CURRENT = Libc.current()
            .filter(l -> ValueLayout.ADDRESS.byteSize() == Long.BYTES)
            .map(l -> valueOf(l.name()));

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
     * @param what what is not known otherwise, for the message; e.g. {@code "struct tm"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }

    _Values(final long clocksPerSec, final int timeUtc, final boolean clockTSigned) {
        this.clocksPerSec = clocksPerSec;
        this.timeUtc = timeUtc;
        this.clockTSigned = clockTSigned;
    }

    /**
     * {@code CLOCKS_PER_SEC}.
     */
    public final long clocksPerSec;

    /**
     * {@code TIME_UTC}.
     */
    public final int timeUtc;

    /**
     * Whether {@code clock_t} is signed.
     */
    public final boolean clockTSigned;
}
