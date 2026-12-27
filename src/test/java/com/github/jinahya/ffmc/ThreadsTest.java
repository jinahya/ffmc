package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.threads.macro._M_ONCE_FLAG_INIT;
import com.github.jinahya.ffmc.threads.macro._M_TSS_DTOR_ITERATIONS;
import com.github.jinahya.ffmc.threads.macro._Values;
import com.github.jinahya.ffmc.time.macro._M_TIME_UTC;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import com.github.jinahya.ffmc.time.type._T_timespec;
import com.github.jinahya.ffmc.threads.type._T_cnd_t;
import com.github.jinahya.ffmc.threads.type._T_mtx_t;
import com.github.jinahya.ffmc.threads.type._T_once_flag;
import com.github.jinahya.ffmc.threads.type._T_thrd_t;
import com.github.jinahya.ffmc.threads.type._T_tss_t;
import com.github.jinahya.ffmc.threads.macro._M_mtx_plain;
import com.github.jinahya.ffmc.threads.macro._M_thrd_success;
import com.github.jinahya.ffmc.threads.macro._M_thrd_nomem;
import com.github.jinahya.ffmc.threads.macro._M_mtx_recursive;
import com.github.jinahya.ffmc.threads.macro._M_mtx_timed;
import com.github.jinahya.ffmc.threads.macro._M_thrd_timedout;
import com.github.jinahya.ffmc.threads.macro._M_thrd_busy;
import com.github.jinahya.ffmc.threads.macro._M_thrd_error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ThreadsTest {

    /**
     * Skips unless {@code <threads.h>} is known, and its functions are in the running C library; i.e. not on macOS.
     */
    private static void assumeThreads() {
        assumeTrue(_Values.CURRENT.isPresent(), "<threads.h> not known for this platform");
        assumeTrue(Handles.available("thrd_create"), "<threads.h> not in the running C library");
    }

    /**
     * Returns a new {@code struct timespec} of the {@code TIME_UTC}-based calendar time the specified milliseconds
     * from now.
     */
    private static MemorySegment fromNow(final Arena arena, final long millis) throws Throwable {
        final var ts = arena.allocate(_T_timespec.LAYOUT);
        assertEquals(_M_TIME_UTC.value(), Time.timespec_get(ts, _M_TIME_UTC.value()));
        final var sec = _T_timespec.handle("tv_sec");
        final var nsec = _T_timespec.handle("tv_nsec");
        final long nanos = (long) nsec.get(ts) + TimeUnit.MILLISECONDS.toNanos(millis);
        sec.set(ts, (long) sec.get(ts) + nanos / 1_000_000_000L);
        nsec.set(ts, nanos % 1_000_000_000L);
        return ts;
    }

    private static MemorySegment interval(final Arena arena, final long millis) {
        final var ts = arena.allocate(_T_timespec.LAYOUT);
        _T_timespec.handle("tv_sec").set(ts, millis / 1000L);
        _T_timespec.handle("tv_nsec").set(ts, TimeUnit.MILLISECONDS.toNanos(millis % 1000L));
        return ts;
    }

    private static MemorySegment mutex(final Arena arena, final int type) throws Throwable {
        final var mtx = arena.allocate(_T_mtx_t.layout());
        assertEquals(_M_thrd_success.value(), Threads.mtx_init(mtx, type));
        return mtx;
    }

    /**
     * Runs the specified task on a new platform thread, and waits for it.
     */
    private static void onAnotherThread(final ThrowingRunnable task) throws Throwable {
        final var failure = new AtomicReference<Throwable>();
        final var thread = Thread.ofPlatform().start(() -> {
            try {
                task.run();
            } catch (final Throwable t) {
                failure.set(t);
            }
        });
        thread.join();
        if (failure.get() != null) {
            throw failure.get();
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {

        void run() throws Throwable;
    }

    // ---------------------------------------------------------------------------------------------------- the values

    @Test
    void unknownPlatform() {
        assumeTrue(_Values.CURRENT.isEmpty());
        assertThrows(UnsupportedOperationException.class, _T_cnd_t::layout);
        assertThrows(UnsupportedOperationException.class, _T_mtx_t::layout);
        assertThrows(UnsupportedOperationException.class, _T_once_flag::layout);
        assertThrows(UnsupportedOperationException.class, _M_ONCE_FLAG_INIT::value);
        assertThrows(UnsupportedOperationException.class, _M_TSS_DTOR_ITERATIONS::value);
        assertThrows(UnsupportedOperationException.class, _M_thrd_success::value);
        assertThrows(UnsupportedOperationException.class, _M_mtx_plain::value);
        assertThrows(UnsupportedOperationException.class, Threads::thrd_current);
        try (var arena = Arena.ofConfined()) {
            final var segment = arena.allocate(64L);
            assertThrows(UnsupportedOperationException.class, () -> Threads.mtx_lock(segment));
            assertThrows(UnsupportedOperationException.class, () -> Threads.call_once(segment, () -> {
            }));
        }
    }

    @Test
    void darwinHasNoThreads() {
        assumeTrue(Libc.CURRENT.orElse(null) == Libc.DARWIN);
        assertTrue(_Values.CURRENT.isEmpty());
        assertFalse(Handles.available("thrd_create"));
        assertThrows(UnsatisfiedLinkError.class, Threads::thrd_yield);
    }

    @Test
    void values() {
        assumeTrue(_Values.CURRENT.isPresent());
        assertEquals(48L, _T_cnd_t.layout().byteSize());
        assertEquals(8L, _T_cnd_t.layout().byteAlignment());
        final var arm = System.getProperty("os.arch").equals("aarch64");
        assertEquals(Libc.CURRENT.orElseThrow() == Libc.GLIBC && arm ? 48L : 40L, _T_mtx_t.layout().byteSize());
        assertEquals(8L, _T_mtx_t.layout().byteAlignment());
        assertEquals(8L, _T_thrd_t.LAYOUT.byteSize());
        assertEquals(4L, _T_tss_t.LAYOUT.byteSize());
        assertEquals(4L, _T_once_flag.layout().byteSize());
        assertEquals(4L, _T_once_flag.layout().byteAlignment());
        assertEquals(4, _M_TSS_DTOR_ITERATIONS.value());
        final var init = _M_ONCE_FLAG_INIT.value();
        assertTrue(init.isReadOnly());
        assertEquals(4L, init.byteSize());
        assertEquals(0, init.get(ValueLayout.JAVA_INT_UNALIGNED, 0L));
        assertEquals(0, _M_thrd_success.value());
        assertEquals(1, _M_thrd_busy.value());
        assertEquals(2, _M_thrd_error.value());
        assertEquals(3, _M_thrd_nomem.value());
        assertEquals(4, _M_thrd_timedout.value());
        assertEquals(0, _M_mtx_plain.value());
        assertEquals(1, _M_mtx_recursive.value());
        assertEquals(2, _M_mtx_timed.value());
        try (var arena = Arena.ofConfined()) {
            final var flag = _T_once_flag.allocate(arena);
            assertEquals(4L, flag.byteSize());
            assertEquals(0, flag.get(ValueLayout.JAVA_INT, 0L));
        }
    }

    // ----------------------------------------------------------------------------------------------------- call_once

    @Test
    void call_once() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var flag = _T_once_flag.allocate(arena);
            final var count = new AtomicInteger();
            Threads.call_once(flag, count::incrementAndGet);
            Threads.call_once(flag, count::incrementAndGet);
            onAnotherThread(() -> Threads.call_once(flag, count::incrementAndGet));
            assertEquals(1, count.get());
        }
    }

    @Test
    void call_once_concurrently() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var flag = _T_once_flag.allocate(arena);
            final var count = new AtomicInteger();
            final var start = new CountDownLatch(1);
            final var failure = new AtomicReference<Throwable>();
            final List<Thread> threads = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                threads.add(Thread.ofPlatform().start(() -> {
                    try {
                        start.await();
                        Threads.call_once(flag, () -> {
                            count.incrementAndGet();
                            Thread.yield();
                        });
                        // the effective call completed before this returns
                        assertEquals(1, count.get());
                    } catch (final Throwable t) {
                        failure.set(t);
                    }
                }));
            }
            start.countDown();
            for (final var thread : threads) {
                thread.join();
            }
            if (failure.get() != null) {
                throw failure.get();
            }
            assertEquals(1, count.get());
        }
    }

    @Test
    void call_once_rethrows() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var flag = _T_once_flag.allocate(arena);
            final var thrown = new IllegalStateException("thrown");
            final var caught = assertThrows(IllegalStateException.class, () -> Threads.call_once(flag, () -> {
                throw thrown;
            }));
            assertSame(thrown, caught);
            // C considers the call complete
            final var called = new AtomicBoolean();
            Threads.call_once(flag, () -> called.set(true));
            assertFalse(called.get());
        }
    }

    @Test
    void call_once_cFunction() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var flag = _T_once_flag.allocate(arena);
            // void thrd_yield(void), a void (*)(void)
            Threads.call_once(flag, Handles.find("thrd_yield").orElseThrow());
            final var called = new AtomicBoolean();
            Threads.call_once(flag, () -> called.set(true));
            assertFalse(called.get());
        }
    }

    @Test
    void call_once_checks() {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var flag = _T_once_flag.allocate(arena);
            final var func = Handles.find("thrd_yield").orElseThrow();
            assertThrows(IllegalArgumentException.class, () -> Threads.call_once(MemorySegment.NULL, func));
            assertThrows(IllegalArgumentException.class, () -> Threads.call_once(flag, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.call_once(flag.asReadOnly(), func));
            assertThrows(IllegalArgumentException.class, () -> Threads.call_once(flag.asSlice(0L, 2L), func));
            assertThrows(IllegalArgumentException.class, () -> Threads.call_once(MemorySegment.NULL, () -> {
            }));
            assertThrows(IllegalArgumentException.class, () -> Threads.call_once(flag.asReadOnly(), () -> {
            }));
            assertThrows(NullPointerException.class, () -> Threads.call_once(flag, (Runnable) null));
        }
    }

    // ------------------------------------------------------------------------------------------------------- mutexes

    @Test
    void mtx_plain_() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var mtx = mutex(arena, _M_mtx_plain.value());
            try {
                assertEquals(_M_thrd_success.value(), Threads.mtx_lock(mtx));
                onAnotherThread(() -> assertEquals(_M_thrd_busy.value(), Threads.mtx_trylock(mtx)));
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                onAnotherThread(() -> {
                    assertEquals(_M_thrd_success.value(), Threads.mtx_trylock(mtx));
                    assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                });
                assertEquals(_M_thrd_success.value(), Threads.mtx_trylock(mtx));
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
            } finally {
                Threads.mtx_destroy(mtx);
            }
        }
    }

    @Test
    void mtx_recursive_() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var mtx = mutex(arena, _M_mtx_plain.value() | _M_mtx_recursive.value());
            try {
                assertEquals(_M_thrd_success.value(), Threads.mtx_lock(mtx));
                assertEquals(_M_thrd_success.value(), Threads.mtx_lock(mtx));
                assertEquals(_M_thrd_success.value(), Threads.mtx_trylock(mtx));
                onAnotherThread(() -> assertEquals(_M_thrd_busy.value(), Threads.mtx_trylock(mtx)));
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                onAnotherThread(() -> {
                    assertEquals(_M_thrd_success.value(), Threads.mtx_trylock(mtx));
                    assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                });
            } finally {
                Threads.mtx_destroy(mtx);
            }
        }
    }

    @Test
    void mtx_timedlock() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            for (final int type : new int[] {_M_mtx_timed.value(), _M_mtx_timed.value() | _M_mtx_recursive.value()}) {
                final var mtx = mutex(arena, type);
                try {
                    assertEquals(_M_thrd_success.value(), Threads.mtx_lock(mtx));
                    onAnotherThread(() -> {
                        final long start = System.nanoTime();
                        assertEquals(_M_thrd_timedout.value(), Threads.mtx_timedlock(mtx, fromNow(arena, 50L)));
                        assertTrue(System.nanoTime() - start >= TimeUnit.MILLISECONDS.toNanos(40L));
                    });
                    assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                    onAnotherThread(() -> {
                        assertEquals(_M_thrd_success.value(), Threads.mtx_timedlock(mtx, fromNow(arena, 1000L)));
                        assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                    });
                } finally {
                    Threads.mtx_destroy(mtx);
                }
            }
        }
    }

    @Test
    void mtx_checks() {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var mtx = arena.allocate(_T_mtx_t.layout());
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_init(mtx, -1));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_init(mtx, _M_mtx_timed.value() << 1));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_init(mtx, 8));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_init(MemorySegment.NULL, _M_mtx_plain.value()));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_init(mtx.asReadOnly(), _M_mtx_plain.value()));
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.mtx_init(mtx.asSlice(0L, mtx.byteSize() - 1L), _M_mtx_plain.value()));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_lock(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_trylock(mtx.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_unlock(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_destroy(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_timedlock(mtx, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_timedlock(mtx, arena.allocate(8L)));
        }
    }

    // ------------------------------------------------------------------------------------------- condition variables

    @Test
    void cnd_wait_signal() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var mtx = mutex(arena, _M_mtx_plain.value());
            final var cond = arena.allocate(_T_cnd_t.layout());
            assertEquals(_M_thrd_success.value(), Threads.cnd_init(cond));
            try {
                final var ready = new AtomicBoolean();
                assertEquals(_M_thrd_success.value(), Threads.mtx_lock(mtx));
                final var signaler = Thread.ofPlatform().start(() -> {
                    try {
                        Threads.mtx_lock(mtx);
                        ready.set(true);
                        Threads.cnd_signal(cond);
                        Threads.mtx_unlock(mtx);
                    } catch (final Throwable t) {
                        throw new RuntimeException(t);
                    }
                });
                while (!ready.get()) {
                    assertEquals(_M_thrd_success.value(), Threads.cnd_wait(cond, mtx));
                }
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                signaler.join();
                // nothing blocked
                assertEquals(_M_thrd_success.value(), Threads.cnd_signal(cond));
                assertEquals(_M_thrd_success.value(), Threads.cnd_broadcast(cond));
            } finally {
                Threads.cnd_destroy(cond);
                Threads.mtx_destroy(mtx);
            }
        }
    }

    @Test
    void cnd_broadcast() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var mtx = mutex(arena, _M_mtx_plain.value());
            final var cond = arena.allocate(_T_cnd_t.layout());
            assertEquals(_M_thrd_success.value(), Threads.cnd_init(cond));
            try {
                final var go = new AtomicBoolean();
                final var waiting = new CountDownLatch(3);
                final var woken = new AtomicInteger();
                final List<Thread> waiters = new ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    waiters.add(Thread.ofPlatform().start(() -> {
                        try {
                            Threads.mtx_lock(mtx);
                            waiting.countDown();
                            while (!go.get()) {
                                Threads.cnd_wait(cond, mtx);
                            }
                            woken.incrementAndGet();
                            Threads.mtx_unlock(mtx);
                        } catch (final Throwable t) {
                            throw new RuntimeException(t);
                        }
                    }));
                }
                waiting.await();
                assertEquals(_M_thrd_success.value(), Threads.mtx_lock(mtx));
                go.set(true);
                assertEquals(_M_thrd_success.value(), Threads.cnd_broadcast(cond));
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
                for (final var waiter : waiters) {
                    waiter.join();
                }
                assertEquals(3, woken.get());
            } finally {
                Threads.cnd_destroy(cond);
                Threads.mtx_destroy(mtx);
            }
        }
    }

    @Test
    void cnd_timedwait() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var mtx = mutex(arena, _M_mtx_plain.value());
            final var cond = arena.allocate(_T_cnd_t.layout());
            assertEquals(_M_thrd_success.value(), Threads.cnd_init(cond));
            try {
                assertEquals(_M_thrd_success.value(), Threads.mtx_lock(mtx));
                int result;
                final long start = System.nanoTime();
                do { // a spurious wakeup returns thrd_success
                    result = Threads.cnd_timedwait(cond, mtx, fromNow(arena, 50L));
                } while (result == _M_thrd_success.value() && System.nanoTime() - start < TimeUnit.SECONDS.toNanos(5L));
                assertEquals(_M_thrd_timedout.value(), result);
                // locked again
                assertEquals(_M_thrd_success.value(), Threads.mtx_unlock(mtx));
            } finally {
                Threads.cnd_destroy(cond);
                Threads.mtx_destroy(mtx);
            }
        }
    }

    @Test
    void cnd_checks() {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var cond = arena.allocate(_T_cnd_t.layout());
            final var mtx = arena.allocate(_T_mtx_t.layout());
            final var ts = arena.allocate(_T_timespec.LAYOUT);
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_init(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_init(cond.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_init(cond.asSlice(0L, 8L)));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_signal(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_broadcast(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_destroy(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_wait(cond, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_wait(MemorySegment.NULL, mtx));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_timedwait(cond, mtx, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_timedwait(cond, mtx.asReadOnly(), ts));
        }
    }

    // ------------------------------------------------------------------------------------------------------- threads

    @Test
    void thrd_create() throws Throwable {
        assumeThreads();
        final long main = Threads.thrd_current();
        assertNotEquals(0, Threads.thrd_equal(main, Threads.thrd_current()));
        try (var arena = Arena.ofConfined()) {
            final var thr = arena.allocate(_T_thrd_t.LAYOUT);
            final var res = arena.allocate(ValueLayout.JAVA_INT);
            final var arg = new AtomicLong();
            final var self = new AtomicLong();
            final var thread = new AtomicReference<Thread>();
            final var started = new java.util.concurrent.CountDownLatch(1);
            final var compared = new java.util.concurrent.CountDownLatch(1);
            final var failure = new AtomicReference<Throwable>();
            assertEquals(_M_thrd_success.value(), Threads.thrd_create(arena, thr, a -> {
                arg.set(a.address());
                thread.set(Thread.currentThread());
                try {
                    self.set(Threads.thrd_current());
                } catch (final Throwable t) {
                    failure.set(t);
                } finally {
                    started.countDown();
                }
                try {
                    // the identifiers are compared while this thread is alive
                    if (!compared.await(1L, java.util.concurrent.TimeUnit.MINUTES)) {
                        failure.compareAndSet(null, new AssertionError("not released"));
                    }
                } catch (final InterruptedException ie) {
                    failure.compareAndSet(null, ie);
                    Thread.currentThread().interrupt();
                }
                return 42;
            }, MemorySegment.ofAddress(31L)));
            final long t = thr.get(_T_thrd_t.LAYOUT, 0L);
            try {
                assertTrue(started.await(1L, java.util.concurrent.TimeUnit.MINUTES), "not started");
                assertNull(failure.get());
                assertNotEquals(0, Threads.thrd_equal(t, self.get()));
                assertEquals(0, Threads.thrd_equal(main, self.get()));
            } finally {
                compared.countDown();
                // joined even if an assertion failed; the arena, holding the upcall, closes after
                assertEquals(_M_thrd_success.value(), Threads.thrd_join(t, res));
            }
            assertNull(failure.get());
            assertEquals(42, res.get(ValueLayout.JAVA_INT, 0L));
            assertEquals(31L, arg.get());
            assertNotEquals(Thread.currentThread(), thread.get());
        }
    }

    @Test
    void thrd_create_throws() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var thr = arena.allocate(_T_thrd_t.LAYOUT);
            final var res = arena.allocate(ValueLayout.JAVA_INT);
            final var thrown = new IllegalStateException("thrown");
            final var caught = new AtomicReference<Throwable>();
            assertEquals(_M_thrd_success.value(), Threads.thrd_create(arena, thr, a -> {
                Thread.currentThread().setUncaughtExceptionHandler((t, e) -> {
                    caught.set(e);
                    throw new RuntimeException("discarded");
                });
                throw thrown;
            }, MemorySegment.NULL));
            assertEquals(_M_thrd_success.value(), Threads.thrd_join(thr.get(_T_thrd_t.LAYOUT, 0L), res));
            assertEquals(_M_thrd_error.value(), res.get(ValueLayout.JAVA_INT, 0L));
            assertSame(thrown, caught.get());
        }
    }

    /**
     * A function pointer of the type {@code thrd_start_t}, {@code int (*)(void *)}, which returns the low 32 bits of
     * its argument; in the global arena, as a detached thread may run it after a test ends.
     */
    private static final MemorySegment START;

    static {
        try {
            START = java.lang.foreign.Linker.nativeLinker().upcallStub(
                    java.lang.invoke.MethodHandles.lookup().findStatic(
                            ThreadsTest.class, "start",
                            java.lang.invoke.MethodType.methodType(int.class, MemorySegment.class)),
                    java.lang.foreign.FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS),
                    Arena.global());
        } catch (final ReflectiveOperationException roe) {
            throw new ExceptionInInitializerError(roe);
        }
    }

    private static int start(final MemorySegment arg) {
        return (int) arg.address();
    }

    /**
     * Creates threads with a function pointer of the exact type {@code thrd_start_t}. ({@code thrd_exit} is not
     * tested: calling it from a thread running Java code would end the thread under the JVM's frames.)
     */
    @Test
    void thrd_create_cFunction() throws Throwable {
        assumeThreads();
        final var func = START;
        try (var arena = Arena.ofConfined()) {
            final var thr = arena.allocate(_T_thrd_t.LAYOUT);
            final var res = arena.allocate(ValueLayout.JAVA_INT);
            assertEquals(_M_thrd_success.value(), Threads.thrd_create(thr, func, MemorySegment.ofAddress(42L)));
            assertEquals(_M_thrd_success.value(), Threads.thrd_join(thr.get(_T_thrd_t.LAYOUT, 0L), res));
            assertEquals(42, res.get(ValueLayout.JAVA_INT, 0L));
            // detached
            assertEquals(_M_thrd_success.value(), Threads.thrd_create(thr, func, MemorySegment.NULL));
            assertEquals(_M_thrd_success.value(), Threads.thrd_detach(thr.get(_T_thrd_t.LAYOUT, 0L)));
            // joined, without the result
            assertEquals(_M_thrd_success.value(), Threads.thrd_create(thr, func, MemorySegment.NULL));
            assertEquals(_M_thrd_success.value(), Threads.thrd_join(thr.get(_T_thrd_t.LAYOUT, 0L), MemorySegment.NULL));
        }
    }

    @Test
    void thrd_create_checks() {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var func = START; // never called
            final var thr = arena.allocate(_T_thrd_t.LAYOUT);
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.thrd_create(MemorySegment.NULL, func, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.thrd_create(thr, MemorySegment.NULL, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.thrd_create(thr.asReadOnly(), func, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.thrd_create(thr.asSlice(0L, 4L), func, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.thrd_create(arena, thr.asReadOnly(), a -> 0, MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.thrd_join(0L, arena.allocate(2L)));
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.thrd_join(0L, arena.allocate(ValueLayout.JAVA_INT).asReadOnly()));
        }
        final var closed = Arena.ofConfined();
        closed.close();
        try (var arena = Arena.ofConfined()) {
            final var thr = arena.allocate(_T_thrd_t.LAYOUT);
            assertThrows(IllegalStateException.class,
                         () -> Threads.thrd_create(closed, thr, a -> 0, MemorySegment.NULL));
        }
    }

    @Test
    void thrd_sleep() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var duration = interval(arena, 20L);
            long start = System.nanoTime();
            assertEquals(0, Threads.thrd_sleep(duration, MemorySegment.NULL));
            assertTrue(System.nanoTime() - start >= TimeUnit.MILLISECONDS.toNanos(19L));
            final var remaining = arena.allocate(_T_timespec.LAYOUT);
            start = System.nanoTime();
            assertEquals(0, Threads.thrd_sleep(duration, remaining));
            assertTrue(System.nanoTime() - start >= TimeUnit.MILLISECONDS.toNanos(19L));
            // the same object
            assertEquals(0, Threads.thrd_sleep(duration, duration));
            assertThrows(IllegalArgumentException.class, () -> Threads.thrd_sleep(MemorySegment.NULL, remaining));
            assertThrows(IllegalArgumentException.class, () -> Threads.thrd_sleep(arena.allocate(8L), remaining));
            assertThrows(IllegalArgumentException.class, () -> Threads.thrd_sleep(duration, remaining.asReadOnly()));
            assertThrows(IllegalArgumentException.class, () -> Threads.thrd_sleep(duration, arena.allocate(8L)));
        }
    }

    @Test
    void thrd_yield() throws Throwable {
        assumeThreads();
        Threads.thrd_yield();
    }

    // ---------------------------------------------------------------------------------------- thread-specific storage

    @Test
    void tss() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var key = arena.allocate(_T_tss_t.LAYOUT);
            assertEquals(_M_thrd_success.value(), Threads.tss_create(key, MemorySegment.NULL));
            final int k = key.get(_T_tss_t.LAYOUT, 0L);
            try {
                assertEquals(MemorySegment.NULL, Threads.tss_get(k));
                final var value = arena.allocate(16L);
                assertEquals(_M_thrd_success.value(), Threads.tss_set(k, value));
                assertEquals(value.address(), Threads.tss_get(k).address());
                onAnotherThread(() -> {
                    assertEquals(MemorySegment.NULL, Threads.tss_get(k));
                    assertEquals(_M_thrd_success.value(), Threads.tss_set(k, MemorySegment.ofAddress(1L)));
                    assertEquals(1L, Threads.tss_get(k).address());
                    assertEquals(_M_thrd_success.value(), Threads.tss_set(k, MemorySegment.NULL));
                });
                assertEquals(value.address(), Threads.tss_get(k).address());
                assertEquals(_M_thrd_success.value(), Threads.tss_set(k, MemorySegment.NULL));
            } finally {
                Threads.tss_delete(k);
            }
        }
    }

    @Test
    void tss_dtor() throws Throwable {
        assumeThreads();
        try (var arena = Arena.ofShared()) {
            final var key = arena.allocate(_T_tss_t.LAYOUT);
            final var destroyed = new AtomicLong();
            final var thrown = new IllegalStateException("thrown");
            final var caught = new AtomicReference<Throwable>();
            assertEquals(_M_thrd_success.value(), Threads.tss_create(arena, key, v -> {
                destroyed.set(v.address());
                Thread.currentThread().setUncaughtExceptionHandler((t, e) -> caught.set(e));
                throw thrown;
            }));
            final int k = key.get(_T_tss_t.LAYOUT, 0L);
            try {
                final var thr = arena.allocate(_T_thrd_t.LAYOUT);
                assertEquals(_M_thrd_success.value(), Threads.thrd_create(arena, thr, a -> {
                    try {
                        return Threads.tss_set(k, MemorySegment.ofAddress(17L));
                    } catch (final Throwable t) {
                        throw new RuntimeException(t);
                    }
                }, MemorySegment.NULL));
                final var res = arena.allocate(ValueLayout.JAVA_INT);
                assertEquals(_M_thrd_success.value(), Threads.thrd_join(thr.get(_T_thrd_t.LAYOUT, 0L), res));
                assertEquals(_M_thrd_success.value(), res.get(ValueLayout.JAVA_INT, 0L));
                assertEquals(17L, destroyed.get());
                assertSame(thrown, caught.get());
            } finally {
                Threads.tss_delete(k);
            }
        }
    }

    @Test
    void tss_checks() {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var key = arena.allocate(_T_tss_t.LAYOUT);
            final var none = MemorySegment.NULL;
            assertThrows(IllegalArgumentException.class, () -> Threads.tss_create(MemorySegment.NULL, none));
            assertThrows(IllegalArgumentException.class, () -> Threads.tss_create(key.asReadOnly(), none));
            assertThrows(IllegalArgumentException.class, () -> Threads.tss_create(arena.allocate(2L), none));
            assertThrows(IllegalArgumentException.class, () -> Threads.tss_create(arena, key.asReadOnly(), v -> {
            }));
            assertThrows(NullPointerException.class, () -> Threads.tss_create(key, null));
            assertThrows(NullPointerException.class, () -> Threads.tss_set(0, null));
        }
    }

    @Test
    void misalignedObjectsAreRejected() {
        assumeThreads();
        try (var arena = Arena.ofConfined()) {
            final var mtx = arena.allocate(_T_mtx_t.layout().byteSize() + 8L, 8L).asSlice(1L, _T_mtx_t.layout().byteSize());
            assertThrows(IllegalArgumentException.class, () -> Threads.mtx_init(mtx, _M_mtx_plain.value()));
            final var cond = arena.allocate(_T_cnd_t.layout().byteSize() + 8L, 8L)
                    .asSlice(4L, _T_cnd_t.layout().byteSize());
            assertThrows(IllegalArgumentException.class, () -> Threads.cnd_init(cond));
            final var flag = arena.allocate(8L, 4L).asSlice(1L, _T_once_flag.layout().byteSize());
            assertThrows(IllegalArgumentException.class,
                         () -> Threads.call_once(flag, Handles.find("thrd_yield").orElseThrow()));
        }
    }
}
