package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.time.macro._M_CLOCKS_PER_SEC;
import com.github.jinahya.ffmc.time.macro._M_TIME_UTC;
import com.github.jinahya.ffmc.time.type._T_tm;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.time.Instant;
import com.github.jinahya.ffmc.time.type._T_time_t;
import com.github.jinahya.ffmc.time.type._T_clock_t;
import com.github.jinahya.ffmc.time.type._T_timespec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SuppressWarnings("deprecation")
class TimeTest {

    private static int get(final MemorySegment tm, final String name) {
        return (int) _T_tm.handle(name).get(tm);
    }

    private static void set(final MemorySegment tm, final String name, final int value) {
        _T_tm.handle(name).set(tm, value);
    }

    private static MemorySegment timer(final Arena arena, final long value) {
        return arena.allocateFrom(_T_time_t.LAYOUT, value);
    }

    /**
     * 2001-07-04T00:00:01Z, a Wednesday.
     */
    private static final long JULY_4_2001 = 994204801L;

    // ---------------------------------------------------------------------------------------------- macros and types

    @Test
    void macros() {
        assertEquals(1000000L, _M_CLOCKS_PER_SEC.value());
        assertEquals(1, _M_TIME_UTC.value());
    }

    @Test
    void layouts() {
        assertEquals(8L, _T_time_t.LAYOUT.byteSize());
        assertEquals(8L, _T_clock_t.LAYOUT.byteSize());
        assertEquals(56L, _T_tm.LAYOUT.byteSize());
        assertEquals(8L, _T_tm.LAYOUT.byteAlignment());
        assertEquals(20L, _T_tm.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tm_year")));
        assertEquals(32L, _T_tm.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tm_isdst")));
        assertEquals(40L, _T_tm.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tm_gmtoff")));
        assertEquals(48L, _T_tm.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tm_zone")));
        assertEquals(16L, _T_timespec.LAYOUT.byteSize());
        assertEquals(8L, _T_timespec.LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tv_nsec")));
        assertThrows(IllegalArgumentException.class, () -> _T_tm.handle("tm_nope"));
        assertThrows(IllegalArgumentException.class, () -> _T_timespec.handle("tv_nope"));
    }

    // -------------------------------------------------------------------------------------------- time manipulation

    @Test
    void clock() throws Throwable {
        final long c = Time.clock();
        assertNotEquals(-1L, c);
        assertTrue(c >= 0L);
    }

    @Test
    void difftime() throws Throwable {
        assertEquals(10.0d, Time.difftime(20L, 10L));
        assertEquals(-10.0d, Time.difftime(10L, 20L));
    }

    @Test
    void time() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final long before = Instant.now().getEpochSecond();
            final long t = Time.time(MemorySegment.NULL);
            final var timer = arena.allocate(_T_time_t.LAYOUT);
            final long u = Time.time(timer);
            final long after = Instant.now().getEpochSecond();
            assertTrue(before <= t && t <= u && u <= after);
            assertEquals(u, timer.get(_T_time_t.LAYOUT, 0L));
            assertThrows(IllegalArgumentException.class, () -> Time.time(arena.allocate(4L))); // too small
            assertThrows(IllegalArgumentException.class, () -> Time.time(timer.asReadOnly()));
        }
    }

    @Test
    void timegm() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var tm = arena.allocate(_T_tm.LAYOUT);
            set(tm, "tm_year", 2001 - 1900);
            set(tm, "tm_mon", 7 - 1);
            set(tm, "tm_mday", 4);
            set(tm, "tm_sec", 1);
            set(tm, "tm_wday", 7); // ignored
            assertEquals(JULY_4_2001, Time.timegm(tm));
            assertEquals(3, get(tm, "tm_wday"));
            assertEquals(184, get(tm, "tm_yday"));
            // not restricted to the normal ranges; normalized
            set(tm, "tm_sec", 61);
            assertEquals(JULY_4_2001 + 60L, Time.timegm(tm));
            assertEquals(1, get(tm, "tm_min"));
            assertEquals(1, get(tm, "tm_sec"));
            assertThrows(IllegalArgumentException.class, () -> Time.timegm(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Time.timegm(arena.allocate(36L))); // C's members only
            assertThrows(IllegalArgumentException.class, () -> Time.timegm(tm.asReadOnly()));
        }
    }

    @Test
    void mktimeRoundTripsLocaltime() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var timer = timer(arena, JULY_4_2001);
            final var buf = arena.allocate(_T_tm.LAYOUT);
            assertEquals(buf.address(), Time.localtime_r(timer, buf).address());
            final var copy = arena.allocate(_T_tm.LAYOUT).copyFrom(buf);
            assertEquals(JULY_4_2001, Time.mktime(copy));
            for (final var name : _T_tm.MEMBERS) {
                assertEquals(get(buf, name), get(copy, name), name);
            }
            assertThrows(IllegalArgumentException.class, () -> Time.mktime(copy.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Time.mktime(MemorySegment.NULL));
        }
    }

    @Test
    void timespec_get() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var ts = arena.allocate(_T_timespec.LAYOUT);
            final long before = Instant.now().getEpochSecond();
            assertEquals(_M_TIME_UTC.value(), Time.timespec_get(ts, _M_TIME_UTC.value()));
            final long sec = (long) _T_timespec.handle("tv_sec").get(ts);
            final long nsec = (long) _T_timespec.handle("tv_nsec").get(ts);
            assertTrue(before <= sec && sec <= Instant.now().getEpochSecond());
            assertTrue(0L <= nsec && nsec <= 999_999_999L);
            assertEquals(0, Time.timespec_get(ts, 12345)); // unsupported
            assertThrows(IllegalArgumentException.class, () -> Time.timespec_get(MemorySegment.NULL, 1));
            assertThrows(IllegalArgumentException.class, () -> Time.timespec_get(arena.allocate(8L), 1));
            assertThrows(IllegalArgumentException.class, () -> Time.timespec_get(ts.asReadOnly(), 1));
        }
    }

    @Test
    void timespec_getres() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var ts = arena.allocate(_T_timespec.LAYOUT);
            assertThrows(IllegalArgumentException.class, () -> Time.timespec_getres(arena.allocate(8L), 1));
            assertThrows(IllegalArgumentException.class, () -> Time.timespec_getres(ts.asReadOnly(), 1));
            assumeTrue(Handles.available("timespec_getres"));
            assertEquals(_M_TIME_UTC.value(), Time.timespec_getres(ts, _M_TIME_UTC.value()));
            final long sec = (long) _T_timespec.handle("tv_sec").get(ts);
            final long nsec = (long) _T_timespec.handle("tv_nsec").get(ts);
            assertTrue(sec > 0L || nsec > 0L);
            assertEquals(_M_TIME_UTC.value(), Time.timespec_getres(MemorySegment.NULL, _M_TIME_UTC.value()));
        }
    }

    // ----------------------------------------------------------------------------------------------- time conversion

    @Test
    void gmtime() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var tm = Time.gmtime(timer(arena, JULY_4_2001));
            assertEquals(_T_tm.LAYOUT.byteSize(), tm.byteSize());
            assertEquals(101, get(tm, "tm_year"));
            assertEquals(6, get(tm, "tm_mon"));
            assertEquals(4, get(tm, "tm_mday"));
            assertEquals(1, get(tm, "tm_sec"));
            assertEquals(3, get(tm, "tm_wday"));
            assertEquals(0, get(tm, "tm_isdst"));
            assertThrows(IllegalArgumentException.class, () -> Time.gmtime(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Time.gmtime(arena.allocate(4L)));
        }
    }

    @Test
    void gmtime_r() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var timer = timer(arena, 0L);
            final var buf = arena.allocate(_T_tm.LAYOUT);
            assertEquals(buf.address(), Time.gmtime_r(timer, buf).address());
            assertEquals(70, get(buf, "tm_year"));
            assertEquals(0, get(buf, "tm_yday"));
            assertEquals(4, get(buf, "tm_wday")); // Thursday
            assertEquals(0L, Time.timegm(buf));
            assertThrows(IllegalArgumentException.class, () -> Time.gmtime_r(timer, arena.allocate(36L)));
            assertThrows(IllegalArgumentException.class, () -> Time.gmtime_r(timer, buf.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Time.gmtime_r(MemorySegment.NULL, buf));
        }
    }

    @Test
    void localtime() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var timer = timer(arena, JULY_4_2001);
            final var tm = Time.localtime(timer);
            assertEquals(_T_tm.LAYOUT.byteSize(), tm.byteSize());
            final var copy = arena.allocate(_T_tm.LAYOUT).copyFrom(tm);
            assertEquals(JULY_4_2001, Time.mktime(copy));
            final var buf = arena.allocate(_T_tm.LAYOUT);
            Time.localtime_r(timer, buf);
            assertEquals(get(buf, "tm_hour"), get(copy, "tm_hour"));
            assertThrows(IllegalArgumentException.class, () -> Time.localtime(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Time.localtime_r(timer, buf.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Time.localtime_r(timer, MemorySegment.NULL));
        }
    }

    @Test
    void asctime() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var tm = arena.allocate(_T_tm.LAYOUT);
            // Sun Sep 16 01:03:52 1973, the example of the standard
            set(tm, "tm_year", 73);
            set(tm, "tm_mon", 8);
            set(tm, "tm_mday", 16);
            set(tm, "tm_hour", 1);
            set(tm, "tm_min", 3);
            set(tm, "tm_sec", 52);
            set(tm, "tm_wday", 0);
            set(tm, "tm_yday", 258);
            assertEquals("Sun Sep 16 01:03:52 1973\n", Time.asctime(tm).getString(0L));
            assertEquals("Sun Sep 16 01:03:52 1973\n", Time.asctime(tm.asReadOnly()).getString(0L));
            assertEquals("Sun Sep 16 01:03:52 1973\n", Time.asctime(arena, tm));
            final var heap = MemorySegment.ofArray(new long[(int) (_T_tm.LAYOUT.byteSize() / Long.BYTES)]);
            heap.copyFrom(tm);
            assertEquals("Sun Sep 16 01:03:52 1973\n", Time.asctime(arena, heap));
            assertThrows(NullPointerException.class, () -> Time.asctime(null, tm));
            assertThrows(NullPointerException.class, () -> Time.asctime(arena, null));
            set(tm, "tm_mon", 12);
            assertThrows(IllegalArgumentException.class, () -> Time.asctime(tm));
            set(tm, "tm_mon", 8);
            set(tm, "tm_year", 10000 - 1900);
            assertThrows(IllegalArgumentException.class, () -> Time.asctime(tm));
            set(tm, "tm_year", 999 - 1900);
            assertThrows(IllegalArgumentException.class, () -> Time.asctime(tm));
            assertThrows(IllegalArgumentException.class, () -> Time.asctime(MemorySegment.NULL));
        }
    }

    @Test
    void ctime() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var timer = timer(arena, JULY_4_2001);
            final var s = Time.ctime(timer).getString(0L);
            final var buf = arena.allocate(_T_tm.LAYOUT);
            Time.localtime_r(timer, buf);
            assertEquals(Time.asctime(buf).getString(0L), s);
            assertTrue(s.endsWith(" 2001\n"), s);
            assertEquals(s, Time.ctime(arena, JULY_4_2001));
            assertEquals(s, Time.ctime(JULY_4_2001));
            assertThrows(NullPointerException.class, () -> Time.ctime(null, JULY_4_2001));
            assertThrows(IllegalArgumentException.class, () -> Time.ctime(MemorySegment.NULL));
        }
    }

    @Test
    void strftime() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var tm = arena.allocate(_T_tm.LAYOUT);
            Time.gmtime_r(timer(arena, JULY_4_2001), tm);
            final var s = arena.allocate(64L);
            assertEquals(19L, Time.strftime(s, 64L, arena.allocateFrom("%Y-%m-%dT%H:%M:%S"), tm));
            assertEquals("2001-07-04T00:00:01", s.getString(0L));
            assertEquals(9L, Time.strftime(s, 64L, arena.allocateFrom("%A"), tm));
            assertEquals("Wednesday", s.getString(0L));
            assertEquals(19L, Time.strftime(s, 20L, arena.allocateFrom("%Y-%m-%dT%H:%M:%S"), tm)); // fits
            assertEquals(0L, Time.strftime(s, 19L, arena.allocateFrom("%Y-%m-%dT%H:%M:%S"), tm)); // does not
            assertEquals(0L, Time.strftime(s, 1L, arena.allocateFrom(""), tm));
            // String forms
            assertEquals("2001-07-04T00:00:01", Time.strftime(arena, 64L, "%Y-%m-%dT%H:%M:%S", tm));
            assertEquals("Wednesday", Time.strftime(64L, "%A", tm));
            assertEquals("2001-07-04T00:00:01", Time.strftime(20L, "%Y-%m-%dT%H:%M:%S", tm)); // fits with its null
            assertNull(Time.strftime(arena, 19L, "%Y-%m-%dT%H:%M:%S", tm)); // does not
            assertNull(Time.strftime(1L, "", tm));
            assertThrows(NullPointerException.class, () -> Time.strftime(null, 64L, "%Y", tm));
            assertThrows(NullPointerException.class, () -> Time.strftime(arena, 64L, null, tm));
            assertThrows(NullPointerException.class, () -> Time.strftime(64L, "%Y", null));
            // MemorySegment overload
            assertEquals(4L, Time.strftime(s, 64L, arena.allocateFrom("%Y"), tm));
            assertEquals("2001", s.getString(0L));
            // checks
            final var y = arena.allocateFrom("%Y");
            assertThrows(IllegalArgumentException.class, () -> Time.strftime(s, 65L, y, tm));
            assertThrows(IllegalArgumentException.class, () -> Time.strftime(s, -1L, y, tm));
            assertThrows(IllegalArgumentException.class, () -> Time.strftime(s.asReadOnly(), 64L, y, tm));
            assertThrows(IllegalArgumentException.class,
                         () -> Time.strftime(MemorySegment.NULL, 0L, arena.allocateFrom(""), tm));
            assertThrows(IllegalArgumentException.class,
                         () -> Time.strftime(s, 64L, arena.allocateFrom("%Y"), arena.allocate(36L)));
            assertThrows(IllegalArgumentException.class,
                         () -> Time.strftime(s, 64L, arena.allocateFrom("%Y").asSlice(0L, 2L), tm)); // unterminated
            final var shared = arena.allocate(64L);
            shared.setString(32L, "%Y");
            assertThrows(IllegalArgumentException.class,
                         () -> Time.strftime(shared, 64L, shared.asSlice(32L), tm)); // overlap
            assertEquals(4L, Time.strftime(shared, 32L, shared.asSlice(32L), tm)); // adjacent
            assertEquals("2001", shared.getString(0L));
        }
    }
}
