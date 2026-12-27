package com.github.jinahya.ffmc.time;

import com.github.jinahya.ffmc.stddef.Stddef;
import com.github.jinahya.ffmc.time.function._F_asctime;
import com.github.jinahya.ffmc.time.function._F_clock;
import com.github.jinahya.ffmc.time.function._F_ctime;
import com.github.jinahya.ffmc.time.function._F_difftime;
import com.github.jinahya.ffmc.time.function._F_gmtime;
import com.github.jinahya.ffmc.time.function._F_gmtime_r;
import com.github.jinahya.ffmc.time.function._F_localtime;
import com.github.jinahya.ffmc.time.function._F_localtime_r;
import com.github.jinahya.ffmc.time.function._F_mktime;
import com.github.jinahya.ffmc.time.function._F_strftime;
import com.github.jinahya.ffmc.time.function._F_time;
import com.github.jinahya.ffmc.time.function._F_timegm;
import com.github.jinahya.ffmc.time.function._F_timespec_get;
import com.github.jinahya.ffmc.time.function._F_timespec_getres;
import com.github.jinahya.ffmc.time.macro._Values;
import com.github.jinahya.ffmc.time.type._T_clock_t;
import com.github.jinahya.ffmc.time.type._T_time_t;
import com.github.jinahya.ffmc.time.type._T_timespec;
import com.github.jinahya.ffmc.time.type._T_tm;
import org.jspecify.annotations.Nullable;

import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Objects;
import java.util.Optional;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireString;

/**
 * Functions from {@code <time.h>}.
 * <p>
 * The layouts of {@code time_t}, {@code clock_t}, {@code struct tm}, and {@code struct timespec}, and the values of the
 * macros, are known for 64-bit glibc, musl, and macOS, where they were measured (see each method); on other platforms,
 * the methods needing them throw an {@link UnsupportedOperationException}. Allocate a structure with its layout, e.g.
 * {@code arena.allocate(Time.tm())}, and access its members with {@link #tmHandle(String)} and
 * {@link #timespecHandle(String)}.
 * <p>
 * {@code gmtime}, {@code localtime}, {@code asctime}, and {@code ctime} return pointers to static objects of the C
 * library, which a later call of any of them (from any thread) may overwrite; they are neither reentrant nor
 * thread-safe. Prefer {@link #gmtime_r(MemorySegment, MemorySegment) gmtime_r},
 * {@link #localtime_r(MemorySegment, MemorySegment) localtime_r}, and
 * {@link #strftime(Arena, long, String, MemorySegment) strftime}.
 *
 * @see Macro
 */
public final class Time {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <time.h>}.
     * <p>
     * Not included are {@code NULL} ({@link MemorySegment#NULL}); {@code __STDC_VERSION_TIME_H__}; and the optional
     * time bases {@code TIME_MONOTONIC}, {@code TIME_ACTIVE}, and {@code TIME_THREAD_ACTIVE}, which none of glibc 2.41,
     * musl 1.2.6, and macOS defines.
     */
    public static final class Macro {

        /**
         * Returns the value of {@code CLOCKS_PER_SEC}; the number per second of the value returned by
         * {@link Time#clock() clock}.
         *
         * @return the value of {@code CLOCKS_PER_SEC}; {@code 1000000} on glibc, musl, and macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static long CLOCKS_PER_SEC() {
            return _Values.require("CLOCKS_PER_SEC").clocksPerSec;
        }

        /**
         * Returns the value of {@code TIME_UTC}; the time base of the calendar time, for
         * {@link Time#timespec_get(MemorySegment, int) timespec_get} and
         * {@link Time#timespec_getres(MemorySegment, int) timespec_getres}.
         *
         * @return the value of {@code TIME_UTC}; {@code 1} on glibc, musl, and macOS.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int TIME_UTC() {
            return _Values.require("TIME_UTC").timeUtc;
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // ---------------------------------------------------------------------------------------------------------- types

    /**
     * Returns the layout of {@code time_t}; a real type capable of representing calendar times.
     *
     * @return the layout of {@code time_t}; a signed 8-byte integer on 64-bit glibc, musl, and macOS.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static ValueLayout.OfLong time_t() {
        _Values.require("time_t");
        return _T_time_t.LAYOUT;
    }

    /**
     * Returns the layout of {@code clock_t}; a real type capable of representing processor times.
     * <p>
     * {@code clock_t} is {@code long} on glibc and musl, and {@code unsigned long} on macOS; of 8 bytes on each. Its
     * values from {@link #clock() clock} are non-negative in practice; {@code (clock_t)(-1)} is {@code -1L}.
     *
     * @return the layout of {@code clock_t}; an 8-byte integer on 64-bit glibc, musl, and macOS.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static ValueLayout.OfLong clock_t() {
        _Values.require("clock_t");
        return _T_clock_t.LAYOUT;
    }

    /**
     * Returns the layout of {@code struct tm}; the components of a calendar time, called the broken-down time.
     * <p>
     * C requires the {@code int} members {@code tm_sec}, {@code tm_min}, {@code tm_hour}, {@code tm_mday},
     * {@code tm_mon}, {@code tm_year}, {@code tm_wday}, {@code tm_yday}, and {@code tm_isdst}, in any order. On 64-bit
     * glibc, musl, and macOS they are in that order, at offsets {@code 0} to {@code 32}, followed by two extensions:
     * {@code long tm_gmtoff} (the offset from UTC in seconds) at {@code 40} and {@code const char *tm_zone} (the
     * abbreviation of the time zone, or {@code NULL}) at {@code 48}; {@code 56} bytes in all, aligned to {@code 8}, as
     * measured with {@code offsetof}, {@code sizeof}, and {@code _Alignof}.
     * <p>
     * {@code tm_zone} is read by {@code strftime}'s {@code %Z} on some C libraries; leave it {@code NULL} (as
     * {@link Arena#allocate(MemoryLayout)} does), or as set by C.
     *
     * @return the layout of {@code struct tm}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     * @see #tmHandle(String)
     */
    public static StructLayout tm() {
        _Values.require("struct tm");
        return _T_tm.LAYOUT;
    }

    /**
     * Returns the layout of {@code struct timespec}; an interval in seconds and nanoseconds.
     * <p>
     * On 64-bit glibc, musl, and macOS: {@code time_t tv_sec} at {@code 0} and {@code long tv_nsec} at {@code 8};
     * {@code 16} bytes in all, aligned to {@code 8}, as measured with {@code offsetof}, {@code sizeof}, and
     * {@code _Alignof}.
     *
     * @return the layout of {@code struct timespec}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     * @see #timespecHandle(String)
     */
    public static StructLayout timespec() {
        _Values.require("struct timespec");
        return _T_timespec.LAYOUT;
    }

    /**
     * Returns a handle of the specified member of {@link #tm() struct tm}, whose only coordinate is the segment of the
     * structure; e.g. {@code (int) Time.tmHandle("tm_year").get(tm)}.
     *
     * @param name the name of the member; e.g. {@code "tm_year"}, or {@code "tm_gmtoff"}.
     * @return a handle of the member, of coordinate {@code (MemorySegment)}.
     * @throws IllegalArgumentException      if {@code tm} has no member of {@code name}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static VarHandle tmHandle(final String name) {
        return member(tm(), Objects.requireNonNull(name, "name is null"));
    }

    /**
     * Returns a handle of the specified member of {@link #timespec() struct timespec}, whose only coordinate is the
     * segment of the structure; e.g. {@code (long) Time.timespecHandle("tv_nsec").get(ts)}.
     *
     * @param name the name of the member; {@code "tv_sec"} or {@code "tv_nsec"}.
     * @return a handle of the member, of coordinate {@code (MemorySegment)}.
     * @throws IllegalArgumentException      if {@code timespec} has no member of {@code name}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static VarHandle timespecHandle(final String name) {
        return member(timespec(), Objects.requireNonNull(name, "name is null"));
    }

    private static VarHandle member(final StructLayout layout, final String name) {
        final VarHandle handle;
        try {
            handle = layout.varHandle(MemoryLayout.PathElement.groupElement(name));
        } catch (final IllegalArgumentException iae) {
            throw new IllegalArgumentException(layout.name().orElse("struct") + " has no member " + name, iae);
        }
        return MethodHandles.insertCoordinates(handle, 1, 0L);
    }

    // --------------------------------------------------------------------------------------------------------- checks

    /**
     * Checks that the specified segment, which C writes to, is large enough and not read-only.
     *
     * @param segment the segment to check.
     * @param n       the number of bytes C writes.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     */
    private static MemorySegment requireWritableBytes(final MemorySegment segment, final long n, final String name) {
        if (requireBytes(segment, n, name).isReadOnly()) {
            throw new IllegalArgumentException(name + " is read-only");
        }
        return segment;
    }

    /**
     * Checks that the specified segment holds a {@code time_t}.
     */
    private static MemorySegment requireTime_t(final MemorySegment timer) {
        return requireBytes(timer, _T_time_t.LAYOUT.byteSize(), "timer");
    }

    /**
     * Checks that the specified segment holds a {@code struct tm}.
     */
    private static MemorySegment requireTm(final MemorySegment tm, final String name) {
        return requireBytes(tm, _T_tm.LAYOUT.byteSize(), name);
    }

    /**
     * Checks that the specified ranges of native memory do not overlap; heap segments are not checked, as they cannot
     * be passed to C.
     */
    private static void requireDisjoint(final MemorySegment a, final long aSize, final String aName,
                                        final MemorySegment b, final long bSize, final String bName) {
        if (!a.isNative() || !b.isNative() || aSize == 0L || bSize == 0L) {
            return;
        }
        final long aStart = a.address();
        final long bStart = b.address();
        if (aStart < bStart + bSize && bStart < aStart + aSize) {
            throw new IllegalArgumentException(aName + " and " + bName + " overlap");
        }
    }

    // ------------------------------------------------------------------------------------- 7.29.2 time manipulation

    private static long _clock() throws Throwable {
        return (long) _F_clock.HANDLE.invokeExact();
    }

    /**
     * Determines the processor time used using C's {@code clock}.
     * <p>
     * Divide the result by {@link Macro#CLOCKS_PER_SEC() CLOCKS_PER_SEC} for seconds.
     *
     * @return the best approximation of the processor time used by the program since the beginning of an
     *         implementation-defined era related to its invocation; {@code -1L} ({@code (clock_t)(-1)}) if not
     *         available.
     * @throws UnsupportedOperationException if {@code clock_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long clock() throws Throwable {
        _Values.require("clock_t");
        return _clock();
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _difftime(final long time1, final long time0) throws Throwable {
        return (double) _F_difftime.HANDLE.invokeExact(time1, time0);
    }

    /**
     * Computes the difference between two calendar times, {@code time1 - time0}, using C's {@code difftime}.
     *
     * @param time1 a calendar time.
     * @param time0 another calendar time.
     * @return the difference, in seconds.
     * @throws UnsupportedOperationException if {@code time_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static double difftime(final long time1, final long time0) throws Throwable {
        _Values.require("time_t");
        return _difftime(time1, time0);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _mktime(final MemorySegment timeptr) throws Throwable {
        return (long) _F_mktime.HANDLE.invokeExact(timeptr);
    }

    /**
     * Converts the specified broken-down time, expressed as local time, into a calendar time using C's
     * {@code mktime}.
     * <p>
     * The original values of {@code tm_wday} and {@code tm_yday} are ignored, and the others are not restricted to
     * their normal ranges. A positive or zero {@code tm_isdst} has the conversion performed as if Daylight Saving Time
     * is, or is not, in effect; a negative one has {@code mktime} determine it. On success, the members are set to the
     * values {@link #localtime(MemorySegment) localtime} would return for the result.
     *
     * @param timeptr a {@link #tm() struct tm}; read and written.
     * @return the calendar time; or {@code -1L} if it cannot be represented, in which case {@code tm_wday} is not
     *         changed.
     * @throws IllegalArgumentException      if {@code timeptr} is {@link MemorySegment#NULL}, smaller than
     *                                       {@code struct tm}, or read-only.
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long mktime(final MemorySegment timeptr) throws Throwable {
        requireWritableBytes(timeptr, tm().byteSize(), "timeptr");
        return _mktime(timeptr);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _timegm(final MemorySegment timeptr) throws Throwable {
        return (long) _F_timegm.HANDLE.invokeExact(timeptr);
    }

    /**
     * Converts the specified broken-down time, expressed as UTC, into a calendar time using C's {@code timegm}; new in
     * C23, and long an extension of glibc, musl, and macOS.
     * <p>
     * The original values of {@code tm_wday} and {@code tm_yday} are ignored, and the others are not restricted to
     * their normal ranges. On success, {@code tm_wday} and {@code tm_yday} are set, and the other members are set to
     * represent the calendar time within their normal ranges.
     *
     * @param timeptr a {@link #tm() struct tm}; read and written.
     * @return the calendar time; or {@code -1L} if it cannot be represented, in which case {@code tm_wday} is not
     *         changed.
     * @throws IllegalArgumentException      if {@code timeptr} is {@link MemorySegment#NULL}, smaller than
     *                                       {@code struct tm}, or read-only.
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C
     *                                       library has no {@code timegm}.
     */
    public static long timegm(final MemorySegment timeptr) throws Throwable {
        requireWritableBytes(timeptr, tm().byteSize(), "timeptr");
        return _timegm(timeptr);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _time(final MemorySegment timer) throws Throwable {
        return (long) _F_time.HANDLE.invokeExact(timer);
    }

    /**
     * Determines the current calendar time using C's {@code time}.
     * <p>
     * The encoding is unspecified by C; on glibc, musl, and macOS, it is the number of seconds since the Epoch
     * (1970-01-01T00:00:00Z), as {@link java.time.Instant#getEpochSecond()}.
     *
     * @param timer a {@link #time_t() time_t} to which the result is also assigned; or {@link MemorySegment#NULL}.
     * @return the current calendar time; or {@code -1L} if not available.
     * @throws IllegalArgumentException      if {@code timer} is neither {@link MemorySegment#NULL} nor a writable
     *                                       segment of at least a {@code time_t}.
     * @throws UnsupportedOperationException if {@code time_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static long time(final MemorySegment timer) throws Throwable {
        Objects.requireNonNull(timer, "timer is null");
        final long size = time_t().byteSize();
        if (!timer.equals(MemorySegment.NULL)) {
            requireWritableBytes(timer, size, "timer");
        }
        return _time(timer);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _timespec_get(final MemorySegment ts, final int base) throws Throwable {
        return (int) _F_timespec_get.HANDLE.invokeExact(ts, base);
    }

    /**
     * Sets the specified interval to hold the current calendar time based on the specified time base using C's
     * {@code timespec_get}.
     * <p>
     * With {@link Macro#TIME_UTC() TIME_UTC}, {@code tv_sec} is set to the number of seconds since an
     * implementation-defined epoch (the Epoch, on glibc, musl, and macOS), and {@code tv_nsec} to the integral
     * number of nanoseconds, rounded to the resolution of the system clock.
     *
     * @param ts   a {@link #timespec() struct timespec}; written.
     * @param base the time base; e.g. {@link Macro#TIME_UTC() TIME_UTC}.
     * @return {@code base} if successful; {@code 0} otherwise, e.g. for an unsupported {@code base}.
     * @throws IllegalArgumentException      if {@code ts} is {@link MemorySegment#NULL}, smaller than
     *                                       {@code struct timespec}, or read-only.
     * @throws UnsupportedOperationException if {@code struct timespec} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int timespec_get(final MemorySegment ts, final int base) throws Throwable {
        requireWritableBytes(ts, timespec().byteSize(), "ts");
        return _timespec_get(ts, base);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _timespec_getres(final MemorySegment ts, final int base) throws Throwable {
        return (int) _F_timespec_getres.HANDLE.invokeExact(ts, base);
    }

    /**
     * Stores the resolution of the time provided by {@link #timespec_get(MemorySegment, int) timespec_get} for the
     * specified time base into the specified interval using C's {@code timespec_getres}; new in C23.
     * <p>
     * Of the C libraries known, only glibc (2.34 and later) exports {@code timespec_getres}; musl 1.2.6 and macOS do
     * not.
     *
     * @param ts   a {@link #timespec() struct timespec}, written if {@code base} is supported; or
     *             {@link MemorySegment#NULL}.
     * @param base the time base; e.g. {@link Macro#TIME_UTC() TIME_UTC}.
     * @return {@code base} if it is supported by {@code timespec_get}; {@code 0} otherwise.
     * @throws IllegalArgumentException      if {@code ts} is neither {@link MemorySegment#NULL} nor a writable segment
     *                                       of at least a {@code struct timespec}.
     * @throws UnsupportedOperationException if {@code struct timespec} is not known for the current platform.
     * @throws Throwable                     if the invocation fails; e.g. an {@link UnsatisfiedLinkError} if the C
     *                                       library has no {@code timespec_getres}.
     */
    public static int timespec_getres(final MemorySegment ts, final int base) throws Throwable {
        Objects.requireNonNull(ts, "ts is null");
        final long size = timespec().byteSize();
        if (!ts.equals(MemorySegment.NULL)) {
            requireWritableBytes(ts, size, "ts");
        }
        return _timespec_getres(ts, base);
    }

    // --------------------------------------------------------------------------------------- 7.29.3 time conversion

    private static MemorySegment _asctime(final MemorySegment timeptr) throws Throwable {
        return (MemorySegment) _F_asctime.HANDLE.invokeExact(timeptr);
    }

    /**
     * Checks that the members of the specified {@code struct tm} are within their normal ranges, and that the year is
     * within {@code [1000, 9999]}; as {@code asctime} requires.
     */
    private static void requireNormal(final MemorySegment timeptr) {
        final int[] min = {0, 0, 0, 1, 0, 1000 - 1900, 0, 0};
        final int[] max = {60, 59, 23, 31, 11, 9999 - 1900, 6, 365};
        for (int i = 0; i < min.length; i++) {
            final var name = _T_tm.MEMBERS[i];
            final int value = timeptr.get(ValueLayout.JAVA_INT,
                                          _T_tm.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement(name)));
            if (value < min[i] || value > max[i]) {
                throw new IllegalArgumentException(
                        "timeptr->" + name + "(" + value + ") is not in [" + min[i] + ", " + max[i] + "]");
            }
        }
    }

    /**
     * Converts the specified broken-down time into a string, in the form {@code "Sun Sep 16 01:03:52 1973\n"}, using
     * C's {@code asctime}.
     * <p>
     * The string is in static storage, which a later call of {@code asctime} or {@code ctime}, from any thread, may
     * overwrite.
     *
     * @param timeptr a {@link #tm() struct tm} whose members are within their normal ranges, and whose year
     *                ({@code 1900 + tm_year}) is within {@code [1000, 9999]}; read only.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the string.
     * @throws IllegalArgumentException      if {@code timeptr} is {@link MemorySegment#NULL}, or smaller than
     *                                       {@code struct tm}; or if a member is out of its normal range, or the year
     *                                       out of {@code [1000, 9999]} (undefined behaviour in C).
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     * @deprecated {@code asctime} is obsolescent and declared {@code [[deprecated]]} in C23: it is not thread-safe, and
     *         undefined for years outside {@code [1000, 9999]}. Use
     *         {@link #strftime(Arena, long, String, MemorySegment) strftime} instead, e.g. with
     *         {@code "%a %b %e %H:%M:%S %Y\n"}.
     */
    @Deprecated
    public static MemorySegment asctime(final MemorySegment timeptr) throws Throwable {
        tm();
        requireTm(timeptr, "timeptr");
        requireNormal(timeptr);
        return _asctime(timeptr);
    }

    /**
     * Converts the specified broken-down time into a string, in the form {@code "Sun Sep 16 01:03:52 1973\n"}, using
     * C's {@code asctime}.
     * <p>
     * The first {@code sizeof(struct tm)} bytes of {@code timeptr} are copied into {@code arena}, so {@code timeptr}
     * may also be a heap segment; and C's string, in static storage, is copied into the returned string, so a later
     * call of {@code asctime} or {@code ctime} does not change it. The members of {@code timeptr} should be within
     * their normal ranges, and its year within {@code [1000, 9999]}, which is not checked.
     *
     * @param arena   an arena for allocating the native copy of {@code timeptr}.
     * @param timeptr a {@link #tm() struct tm}; read only.
     * @return the string; or {@code null} if C's {@code asctime} returns a null pointer.
     * @throws Throwable if the invocation fails.
     * @deprecated {@code asctime} is obsolescent and declared {@code [[deprecated]]} in C23: it is not thread-safe, and
     *         undefined for years outside {@code [1000, 9999]}. Use
     *         {@link #strftime(Arena, long, String, MemorySegment) strftime} instead, e.g. with
     *         {@code "%a %b %e %H:%M:%S %Y\n"}.
     */
    @Deprecated
    public static @Nullable String asctime(final Arena arena, final MemorySegment timeptr) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(timeptr, "timeptr is null");
        final var copy = arena.allocate(tm());
        MemorySegment.copy(timeptr, 0L, copy, 0L, copy.byteSize());
        return Optional.of(_asctime(copy))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> v.getString(0L))
                .orElse(null);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _ctime(final MemorySegment timer) throws Throwable {
        return (MemorySegment) _F_ctime.HANDLE.invokeExact(timer);
    }

    /**
     * Converts the specified calendar time to local time in the form of a string using C's {@code ctime}; equivalent
     * to {@code asctime(localtime(timer))}.
     * <p>
     * The string is in static storage, which a later call of {@code asctime} or {@code ctime}, from any thread, may
     * overwrite; and {@code ctime} overwrites the static {@code struct tm} of {@code localtime}.
     *
     * @param timer a {@link #time_t() time_t}; read only. The local year of the time should be within
     *              {@code [1000, 9999]}, which is not checked.
     * @return a segment, readable with {@link MemorySegment#getString(long) getString(0)}, holding the string; or
     *         {@link MemorySegment#NULL} if the time cannot be converted (e.g. on glibc for a year beyond what
     *         {@code int} represents).
     * @throws IllegalArgumentException      if {@code timer} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code time_t}.
     * @throws UnsupportedOperationException if {@code time_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     * @deprecated {@code ctime} is obsolescent and declared {@code [[deprecated]]} in C23: it is not thread-safe, and
     *         undefined for years outside {@code [1000, 9999]}. Use
     *         {@link #localtime_r(MemorySegment, MemorySegment) localtime_r} and
     *         {@link #strftime(Arena, long, String, MemorySegment) strftime} instead.
     */
    @Deprecated
    public static MemorySegment ctime(final MemorySegment timer) throws Throwable {
        time_t();
        return _ctime(requireTime_t(timer));
    }

    /**
     * Converts the specified calendar time to local time in the form of a string using C's {@code ctime}; equivalent
     * to {@code asctime(localtime(timer))}.
     * <p>
     * {@code timer} is stored, as a {@link #time_t() time_t}, in {@code arena}; and C's string, in static storage, is
     * copied into the returned string, so a later call of {@code asctime} or {@code ctime} does not change it.
     * {@code ctime} overwrites the static {@code struct tm} of {@code localtime}. The local year of the time should be
     * within {@code [1000, 9999]}, which is not checked.
     *
     * @param arena an arena for allocating the native {@code time_t} holding {@code timer}.
     * @param timer the calendar time; e.g. the seconds since the epoch on glibc, musl, and macOS.
     * @return the string; or {@code null} if the time cannot be converted.
     * @throws UnsupportedOperationException if {@code time_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     * @deprecated {@code ctime} is obsolescent and declared {@code [[deprecated]]} in C23: it is not thread-safe, and
     *         undefined for years outside {@code [1000, 9999]}. Use
     *         {@link #localtime_r(MemorySegment, MemorySegment) localtime_r} and
     *         {@link #strftime(Arena, long, String, MemorySegment) strftime} instead.
     */
    @Deprecated
    public static @Nullable String ctime(final Arena arena, final long timer) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        return Optional.of(_ctime(arena.allocateFrom(time_t(), timer)))
                .filter(v -> !v.equals(MemorySegment.NULL))
                .map(v -> v.getString(0L))
                .orElse(null);
    }

    /**
     * Converts the specified calendar time to local time in the form of a string using C's {@code ctime}; equivalent
     * to {@code asctime(localtime(timer))}.
     * <p>
     * {@code timer} is stored in a temporary arena, freed before this method returns. See
     * {@link #ctime(Arena, long)}.
     *
     * @param timer the calendar time; e.g. the seconds since the epoch on glibc, musl, and macOS.
     * @return the string; or {@code null} if the time cannot be converted.
     * @throws UnsupportedOperationException if {@code time_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     * @deprecated {@code ctime} is obsolescent and declared {@code [[deprecated]]} in C23: it is not thread-safe, and
     *         undefined for years outside {@code [1000, 9999]}. Use
     *         {@link #localtime_r(MemorySegment, MemorySegment) localtime_r} and
     *         {@link #strftime(Arena, long, String, MemorySegment) strftime} instead.
     */
    @Deprecated
    public static @Nullable String ctime(final long timer) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            return ctime(arena, timer);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _gmtime(final MemorySegment timer) throws Throwable {
        return (MemorySegment) _F_gmtime.HANDLE.invokeExact(timer);
    }

    /**
     * Converts the specified calendar time into a broken-down time, expressed as UTC, using C's {@code gmtime}.
     * <p>
     * The result is in static storage, which a later call of {@code gmtime} or {@code localtime} (on some C libraries,
     * the same object for both), from any thread, may overwrite; copy it, or use
     * {@link #gmtime_r(MemorySegment, MemorySegment) gmtime_r} instead.
     *
     * @param timer a {@link #time_t() time_t}; read only.
     * @return a segment of {@link #tm() struct tm}'s size, holding the broken-down time; or {@link MemorySegment#NULL}
     *         if the time cannot be converted to UTC.
     * @throws IllegalArgumentException      if {@code timer} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code time_t}.
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static MemorySegment gmtime(final MemorySegment timer) throws Throwable {
        tm();
        return _gmtime(requireTime_t(timer));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _gmtime_r(final MemorySegment timer, final MemorySegment buf) throws Throwable {
        return (MemorySegment) _F_gmtime_r.HANDLE.invokeExact(timer, buf);
    }

    /**
     * Converts the specified calendar time into a broken-down time, expressed as UTC, placed into the specified
     * buffer, using C's {@code gmtime_r}; new in C23, and long in POSIX.
     *
     * @param timer a {@link #time_t() time_t}; read only.
     * @param buf   a {@link #tm() struct tm}; written.
     * @return a zero-length segment at {@code buf}; or {@link MemorySegment#NULL} if the time cannot be converted to
     *         UTC.
     * @throws IllegalArgumentException      if {@code timer} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code time_t}; or if {@code buf} is {@link MemorySegment#NULL}, smaller
     *                                       than {@code struct tm}, or read-only.
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static MemorySegment gmtime_r(final MemorySegment timer, final MemorySegment buf) throws Throwable {
        final long size = tm().byteSize();
        requireTime_t(timer);
        requireWritableBytes(buf, size, "buf");
        return _gmtime_r(timer, buf);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _localtime(final MemorySegment timer) throws Throwable {
        return (MemorySegment) _F_localtime.HANDLE.invokeExact(timer);
    }

    /**
     * Converts the specified calendar time into a broken-down time, expressed as local time, using C's
     * {@code localtime}.
     * <p>
     * The local time zone is the C library's (e.g. from the {@code TZ} environment variable), not
     * {@link java.util.TimeZone#getDefault()}. The result is in static storage, which a later call of {@code gmtime},
     * {@code localtime}, or {@code ctime}, from any thread, may overwrite; copy it, or use
     * {@link #localtime_r(MemorySegment, MemorySegment) localtime_r} instead.
     *
     * @param timer a {@link #time_t() time_t}; read only.
     * @return a segment of {@link #tm() struct tm}'s size, holding the broken-down time; or {@link MemorySegment#NULL}
     *         if the time cannot be converted to local time.
     * @throws IllegalArgumentException      if {@code timer} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code time_t}.
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static MemorySegment localtime(final MemorySegment timer) throws Throwable {
        tm();
        return _localtime(requireTime_t(timer));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static MemorySegment _localtime_r(final MemorySegment timer, final MemorySegment buf) throws Throwable {
        return (MemorySegment) _F_localtime_r.HANDLE.invokeExact(timer, buf);
    }

    /**
     * Converts the specified calendar time into a broken-down time, expressed as local time, placed into the specified
     * buffer, using C's {@code localtime_r}; new in C23, and long in POSIX.
     *
     * @param timer a {@link #time_t() time_t}; read only.
     * @param buf   a {@link #tm() struct tm}; written.
     * @return a zero-length segment at {@code buf}; or {@link MemorySegment#NULL} if the time cannot be converted to
     *         local time.
     * @throws IllegalArgumentException      if {@code timer} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code time_t}; or if {@code buf} is {@link MemorySegment#NULL}, smaller
     *                                       than {@code struct tm}, or read-only.
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static MemorySegment localtime_r(final MemorySegment timer, final MemorySegment buf) throws Throwable {
        final long size = tm().byteSize();
        requireTime_t(timer);
        requireWritableBytes(buf, size, "buf");
        return _localtime_r(timer, buf);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _strftime(final MemorySegment s, final long maxsize, final MemorySegment format,
                                  final MemorySegment timeptr)
            throws Throwable {
        assert maxsize >= 0L && Long.compareUnsigned(maxsize, Stddef.MAX_SIZE_T) <= 0;
        return (long) _F_strftime.HANDLE.invokeExact(s, maxsize, format, timeptr);
    }

    /**
     * Places characters into the specified array, as controlled by the specified format, using C's
     * {@code strftime}.
     * <p>
     * This is the overload for a format already in native memory; see
     * {@link #strftime(Arena, long, String, MemorySegment)}.
     *
     * @param s       the destination; at least {@code maxsize} bytes; written.
     * @param maxsize the maximum number of bytes, including the terminating null character, to place into {@code s}.
     * @param format  a segment holding a null-terminated format; not overlapping the first {@code maxsize} bytes of
     *                {@code s}.
     * @param timeptr a {@link #tm() struct tm}; read only.
     * @return the number of bytes placed into {@code s}, not including the terminating null character, if the result
     *         with its terminating null character fits in {@code maxsize} bytes; {@code 0} otherwise, in which case the
     *         contents of {@code s} are indeterminate.
     * @throws IllegalArgumentException      if {@code maxsize} is negative or greater than {@link Stddef#MAX_SIZE_T};
     *                                       if {@code s} is {@link MemorySegment#NULL}, smaller than {@code maxsize}
     *                                       bytes, or read-only; if {@code format} is {@link MemorySegment#NULL}, or
     *                                       has no null character within its bounds; if {@code timeptr} is
     *                                       {@link MemorySegment#NULL}, or smaller than {@code struct tm}; or if
     *                                       {@code s} overlaps {@code format} or {@code timeptr}.
     * @throws UnsupportedOperationException if {@code struct tm} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    static long strftime(final MemorySegment s, final long maxsize, final MemorySegment format,
                         final MemorySegment timeptr)
            throws Throwable {
        final long size = tm().byteSize();
        Stddef.requireValidSize_t(maxsize);
        requireWritableBytes(s, maxsize, "s");
        requireString(format, "format");
        requireTm(timeptr, "timeptr");
        long length = 0L;
        while (format.get(ValueLayout.JAVA_BYTE, length) != 0) {
            length++;
        }
        requireDisjoint(s, maxsize, "s", format, length + 1L, "format");
        requireDisjoint(s, maxsize, "s", timeptr, size, "timeptr");
        return _strftime(s, maxsize, format, timeptr);
    }

    /**
     * Formats the specified broken-down time, as controlled by the specified format, into a string using C's
     * {@code strftime}.
     * <p>
     * Each conversion specifier (e.g. {@code %Y}) of {@code format} is replaced as C describes, using the
     * {@code LC_TIME} category of the C library's current locale ({@code "C"} unless changed with {@code setlocale})
     * and members of {@code timeptr}; other characters are copied unchanged. A conversion specifier C does not
     * describe is undefined behaviour, and is not checked. E.g., with {@code "%Y-%m-%dT%H:%M:%S"},
     * {@code "1970-01-01T00:00:00"} for the {@link #gmtime_r(MemorySegment, MemorySegment) gmtime_r} of {@code 0}.
     * <p>
     * A destination of {@code maxsize} bytes is allocated in {@code arena}; C cannot tell the needed size in advance.
     *
     * @param arena   an arena for allocating the native copy of {@code format} and the destination.
     * @param maxsize the maximum number of bytes, including the terminating null character, to place into the
     *                destination.
     * @param format  the format; encoded as UTF-8.
     * @param timeptr a {@link #tm() struct tm}; read only.
     * @return the formatted string; or {@code null} if {@code strftime} returns {@code 0}, i.e. if the result with its
     *         terminating null character does not fit in {@code maxsize} bytes, or if the result is empty.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strftime(final Arena arena, final long maxsize, final String format,
                                            final MemorySegment timeptr)
            throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(timeptr, "timeptr is null");
        final var s = arena.allocate(maxsize);
        if (_strftime(s, maxsize, arena.allocateFrom(format), timeptr) == 0L) {
            return null;
        }
        return s.getString(0L);
    }

    /**
     * Formats the specified broken-down time, as controlled by the specified format, into a string using C's
     * {@code strftime}.
     * <p>
     * The format and the destination are allocated in a temporary arena, freed before this method returns. See
     * {@link #strftime(Arena, long, String, MemorySegment)}.
     *
     * @param maxsize the maximum number of bytes, including the terminating null character, to place into the
     *                destination.
     * @param format  the format; encoded as UTF-8.
     * @param timeptr a {@link #tm() struct tm}; read only.
     * @return the formatted string; or {@code null} if {@code strftime} returns {@code 0}, i.e. if the result with its
     *         terminating null character does not fit in {@code maxsize} bytes, or if the result is empty.
     * @throws Throwable if the invocation fails.
     */
    public static @Nullable String strftime(final long maxsize, final String format, final MemorySegment timeptr)
            throws Throwable {
        Objects.requireNonNull(format, "format is null");
        Objects.requireNonNull(timeptr, "timeptr is null");
        try (var arena = Arena.ofConfined()) {
            return strftime(arena, maxsize, format, timeptr);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private Time() {
        throw new AssertionError("instantiation is not allowed");
    }
}
