package com.github.jinahya.ffmc.threads;

import com.github.jinahya.ffmc.threads.function._F_call_once;
import com.github.jinahya.ffmc.threads.function._F_cnd_broadcast;
import com.github.jinahya.ffmc.threads.function._F_cnd_destroy;
import com.github.jinahya.ffmc.threads.function._F_cnd_init;
import com.github.jinahya.ffmc.threads.function._F_cnd_signal;
import com.github.jinahya.ffmc.threads.function._F_cnd_timedwait;
import com.github.jinahya.ffmc.threads.function._F_cnd_wait;
import com.github.jinahya.ffmc.threads.function._F_mtx_destroy;
import com.github.jinahya.ffmc.threads.function._F_mtx_init;
import com.github.jinahya.ffmc.threads.function._F_mtx_lock;
import com.github.jinahya.ffmc.threads.function._F_mtx_timedlock;
import com.github.jinahya.ffmc.threads.function._F_mtx_trylock;
import com.github.jinahya.ffmc.threads.function._F_mtx_unlock;
import com.github.jinahya.ffmc.threads.function._F_thrd_create;
import com.github.jinahya.ffmc.threads.function._F_thrd_current;
import com.github.jinahya.ffmc.threads.function._F_thrd_detach;
import com.github.jinahya.ffmc.threads.function._F_thrd_equal;
import com.github.jinahya.ffmc.threads.function._F_thrd_exit;
import com.github.jinahya.ffmc.threads.function._F_thrd_join;
import com.github.jinahya.ffmc.threads.function._F_thrd_sleep;
import com.github.jinahya.ffmc.threads.function._F_thrd_yield;
import com.github.jinahya.ffmc.threads.function._F_tss_create;
import com.github.jinahya.ffmc.threads.function._F_tss_delete;
import com.github.jinahya.ffmc.threads.function._F_tss_get;
import com.github.jinahya.ffmc.threads.function._F_tss_set;
import com.github.jinahya.ffmc.threads.macro._Values;
import com.github.jinahya.ffmc.time.Time;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireNonNULL;
import static com.github.jinahya.ffmc.internal.Segments.requireWritableBytes;

/**
 * Functions from {@code <threads.h>}; and {@code call_once}, which C23 declares in {@code <stdlib.h>} too.
 * <p>
 * The layouts of {@code cnd_t}, {@code mtx_t}, {@code thrd_t}, {@code tss_t}, and {@code once_flag}, and the values of
 * the macros and the enumeration constants, are known for 64-bit glibc and musl, on aarch64 and x86_64, where they were
 * measured (see {@link _Values}); on other platforms, the methods needing them throw an
 * {@link UnsupportedOperationException}. macOS has no {@code <threads.h>}: its C library exports none of these
 * functions, and each method throws an {@link UnsupportedOperationException} or an {@link UnsatisfiedLinkError} there.
 * glibc exports them from {@code libc.so.6} since 2.34; earlier (since 2.28), from {@code libpthread.so.0}, which the
 * native linker's default lookup may not find.
 * <p>
 * Allocate an object with its layout, e.g. {@code arena.allocate(Threads.mtx_t())}, and initialize it with C (e.g.
 * {@link #mtx_init(MemorySegment, int) mtx_init}); {@code cnd_t} and {@code mtx_t} are opaque. A {@code thrd_t} is a
 * Java {@code long}, and a {@code tss_t} a Java {@code int}; e.g.
 * {@code thrd_join(thr.get(Threads.thrd_t(), 0L), res)}.
 * <p>
 * The C library's threads are the operating system's threads; so are the JVM's platform threads, but not virtual
 * threads. A mutex is owned by, and a thread-specific storage value belongs to, the carrier thread a virtual thread
 * happens to be mounted on, which may change between two calls: call these functions on platform threads only.
 * <p>
 * The overloads taking a Java function ({@link #call_once(MemorySegment, Runnable) call_once},
 * {@link #thrd_create(Arena, MemorySegment, ToIntFunction, MemorySegment) thrd_create}, and
 * {@link #tss_create(Arena, MemorySegment, Consumer) tss_create}) pass C an upcall stub, which never lets an exception
 * out, as one let out of an upcall would crash the JVM; see each method for what becomes of it, and for how long the
 * stub must live.
 *
 * @see Macro
 * @see Constant
 */
public final class Threads {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <threads.h>}.
     * <p>
     * Not included are {@code __STDC_NO_THREADS__} (defined by neither glibc 2.41 nor musl 1.2.6), and the
     * {@code thread_local} of C11 (a keyword in C23).
     */
    public static final class Macro {

        /**
         * Returns the value of {@code ONCE_FLAG_INIT}, as the bytes of a {@link #once_flag() once_flag} initialized
         * with it; for {@link Threads#call_once(MemorySegment, MemorySegment) call_once}, e.g.
         * {@code flag.copyFrom(Threads.Macro.ONCE_FLAG_INIT())}. See also
         * {@link Threads#once_flag(SegmentAllocator)}.
         *
         * @return a new read-only heap segment of {@link #once_flag() once_flag}{@code ().byteSize()} bytes; all
         *         {@code 0} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static MemorySegment ONCE_FLAG_INIT() {
            return MemorySegment.ofArray(new byte[Math.toIntExact(_Values.require("ONCE_FLAG_INIT").onceFlag)])
                    .asReadOnly();
        }

        /**
         * Returns the value of {@code TSS_DTOR_ITERATIONS}; the maximum number of times that destructors of
         * thread-specific storage will be called when a thread terminates.
         *
         * @return the value of {@code TSS_DTOR_ITERATIONS}; {@code 4} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int TSS_DTOR_ITERATIONS() {
            return _Values.require("TSS_DTOR_ITERATIONS").tssDtorIterations;
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    /**
     * Enumeration constants from {@code <threads.h>}: the types of mutexes for
     * {@link Threads#mtx_init(MemorySegment, int) mtx_init}, and the results of the functions.
     */
    public static final class Constant {

        /**
         * Returns the value of {@code mtx_plain}, which is passed to {@link Threads#mtx_init(MemorySegment, int)
         * mtx_init} to create a mutex that does not support timeout.
         *
         * @return the value of {@code mtx_plain}; {@code 0} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int mtx_plain() {
            return _Values.require("mtx_plain").mtxPlain;
        }

        /**
         * Returns the value of {@code mtx_recursive}, which is passed, or'ed with {@link #mtx_plain()} or
         * {@link #mtx_timed()}, to {@link Threads#mtx_init(MemorySegment, int) mtx_init} to create a mutex that
         * supports recursive locking.
         *
         * @return the value of {@code mtx_recursive}; {@code 1} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int mtx_recursive() {
            return _Values.require("mtx_recursive").mtxRecursive;
        }

        /**
         * Returns the value of {@code mtx_timed}, which is passed to {@link Threads#mtx_init(MemorySegment, int)
         * mtx_init} to create a mutex that supports timeout.
         *
         * @return the value of {@code mtx_timed}; {@code 2} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int mtx_timed() {
            return _Values.require("mtx_timed").mtxTimed;
        }

        /**
         * Returns the value of {@code thrd_timedout}, which is returned by a timed wait function to indicate that the
         * time specified in the call was reached without acquiring the requested resource.
         *
         * @return the value of {@code thrd_timedout}; {@code 4} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int thrd_timedout() {
            return _Values.require("thrd_timedout").thrdTimedout;
        }

        /**
         * Returns the value of {@code thrd_success}, which is returned by a function to indicate that the requested
         * operation succeeded.
         *
         * @return the value of {@code thrd_success}; {@code 0} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int thrd_success() {
            return _Values.require("thrd_success").thrdSuccess;
        }

        /**
         * Returns the value of {@code thrd_busy}, which is returned by a function to indicate that the requested
         * operation failed because a resource requested by a test and return function is already in use.
         *
         * @return the value of {@code thrd_busy}; {@code 1} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int thrd_busy() {
            return _Values.require("thrd_busy").thrdBusy;
        }

        /**
         * Returns the value of {@code thrd_error}, which is returned by a function to indicate that the requested
         * operation failed.
         *
         * @return the value of {@code thrd_error}; {@code 2} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int thrd_error() {
            return _Values.require("thrd_error").thrdError;
        }

        /**
         * Returns the value of {@code thrd_nomem}, which is returned by a function to indicate that the requested
         * operation failed because it was unable to allocate memory.
         *
         * @return the value of {@code thrd_nomem}; {@code 3} on glibc and musl.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int thrd_nomem() {
            return _Values.require("thrd_nomem").thrdNomem;
        }

        private Constant() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // ---------------------------------------------------------------------------------------------------------- types

    /**
     * Returns the layout of {@code cnd_t}; an opaque object that holds an identifier for a condition variable.
     *
     * @return the layout of {@code cnd_t}; {@code 48} bytes on glibc and musl, aligned to {@code 8}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout cnd_t() {
        return opaque(_Values.require("cnd_t").cndT, Long.BYTES, "cnd_t");
    }

    /**
     * Returns the layout of {@code mtx_t}; an opaque object that holds an identifier for a mutex.
     *
     * @return the layout of {@code mtx_t}; {@code 48} bytes on glibc on aarch64, {@code 40} on glibc on x86_64 and on
     *         musl; aligned to {@code 8}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout mtx_t() {
        return opaque(_Values.require("mtx_t").mtxT, Long.BYTES, "mtx_t");
    }

    /**
     * Returns the layout of {@code thrd_t}; an identifier for a thread, which the methods here take and return as a
     * {@code long}.
     *
     * @return the layout of {@code thrd_t}; an 8-byte integer ({@code unsigned long} on glibc, a pointer on musl).
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static ValueLayout.OfLong thrd_t() {
        _Values.require("thrd_t");
        return ValueLayout.JAVA_LONG.withName("thrd_t");
    }

    /**
     * Returns the layout of {@code tss_t}; an identifier for a thread-specific storage pointer, which the methods here
     * take as an {@code int}.
     *
     * @return the layout of {@code tss_t}; a 4-byte integer ({@code unsigned int} on glibc and musl).
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static ValueLayout.OfInt tss_t() {
        _Values.require("tss_t");
        return ValueLayout.JAVA_INT.withName("tss_t");
    }

    /**
     * Returns the layout of {@code once_flag}; an opaque object that holds a flag for use by
     * {@link #call_once(MemorySegment, MemorySegment) call_once}, which must be initialized with
     * {@link Macro#ONCE_FLAG_INIT() ONCE_FLAG_INIT}; see {@link #once_flag(SegmentAllocator)}.
     *
     * @return the layout of {@code once_flag}; {@code 4} bytes on glibc and musl, aligned to {@code 4}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout once_flag() {
        final long size = _Values.require("once_flag").onceFlag;
        return opaque(size, size, "once_flag");
    }

    /**
     * Allocates a {@link #once_flag() once_flag} initialized with {@link Macro#ONCE_FLAG_INIT() ONCE_FLAG_INIT}, as
     * {@code once_flag flag = ONCE_FLAG_INIT;} does in C.
     *
     * @param allocator the allocator; e.g. an {@link Arena}.
     * @return a new {@code once_flag}, initialized.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemorySegment once_flag(final SegmentAllocator allocator) {
        Objects.requireNonNull(allocator, "allocator is null");
        return allocator.allocate(once_flag()).copyFrom(Macro.ONCE_FLAG_INIT());
    }

    private static MemoryLayout opaque(final long size, final long alignment, final String name) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    // --------------------------------------------------------------------------------------------------------- checks

    private static MemorySegment requireCnd(final MemorySegment cond) {
        return requireWritableObject(cond, cnd_t(), "cond");
    }

    private static MemorySegment requireMtx(final MemorySegment mtx) {
        return requireWritableObject(mtx, mtx_t(), "mtx");
    }

    private static MemorySegment requireTimespec(final MemorySegment ts, final String name) {
        return requireAligned(requireBytes(ts, Time.timespec().byteSize(), name), Time.timespec(), name);
    }

    /**
     * Checks that the specified segment, which C writes, can hold an object of the specified layout: not
     * {@link MemorySegment#NULL}, large enough, not read-only, and aligned; a misaligned synchronization object may
     * fault, or fail atomic operations.
     *
     * @param segment the segment to check.
     * @param layout  the layout of the object.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     */
    private static MemorySegment requireWritableObject(final MemorySegment segment, final MemoryLayout layout,
                                                       final String name) {
        return requireAligned(requireWritableBytes(segment, layout.byteSize(), name), layout, name);
    }

    private static MemorySegment requireAligned(final MemorySegment segment, final MemoryLayout layout,
                                                final String name) {
        if (segment.address() % layout.byteAlignment() != 0L) {
            throw new IllegalArgumentException(
                    name + "(" + segment + ") is not aligned to " + layout.byteAlignment() + " bytes");
        }
        return segment;
    }

    /**
     * Checks that a {@code thrd_t} or a {@code tss_t} is passed by value as measured; i.e. the platform is known.
     */
    private static void requireKnown(final String what) {
        _Values.require(what);
    }

    /**
     * Checks that the specified arena is alive.
     *
     * @param arena the arena to check.
     * @return the {@code arena}.
     * @throws NullPointerException  if {@code arena} is {@code null}.
     * @throws IllegalStateException if {@code arena} is already closed.
     */
    private static Arena requireAlive(final Arena arena) {
        Objects.requireNonNull(arena, "arena is null");
        if (!arena.scope().isAlive()) {
            throw new IllegalStateException("arena is already closed");
        }
        return arena;
    }

    // -------------------------------------------------------------------------------------------------------- upcalls

    /**
     * Passes the specified throwable, thrown by a Java function called back from C on the current thread, to the
     * current thread's uncaught exception handler; whatever the handler throws is discarded, as an exception let out
     * of an upcall would crash the JVM.
     *
     * @param t the throwable.
     */
    @SuppressWarnings({"java:S1181", "java:S108"})
    private static void uncaught(final Throwable t) {
        try {
            final var thread = Thread.currentThread();
            thread.getUncaughtExceptionHandler().uncaughtException(thread, t);
        } catch (final Throwable discarded) {
            // discarded; see above
        }
    }

    /**
     * Java functions called back from C, which never let an exception out.
     */
    private static final class Upcalls {

        private static final MethodHandle START;

        private static final MethodHandle DESTROY;

        private static final MethodHandle RUN;

        static {
            final var lookup = MethodHandles.lookup();
            try {
                START = lookup.findStatic(
                        Upcalls.class, "start",
                        MethodType.methodType(int.class, ToIntFunction.class, int.class, MemorySegment.class));
                DESTROY = lookup.findStatic(
                        Upcalls.class, "destroy",
                        MethodType.methodType(void.class, Consumer.class, MemorySegment.class));
                RUN = lookup.findVirtual(Once.class, "run", MethodType.methodType(void.class));
            } catch (final ReflectiveOperationException roe) {
                throw new ExceptionInInitializerError(roe);
            }
        }

        /**
         * Applies the specified function, of a thread's start, to the specified argument.
         *
         * @param func  the function.
         * @param error the value of {@code thrd_error}, returned if {@code func} throws.
         * @param arg   the argument.
         * @return the result of {@code func}; or {@code error} if {@code func} throws, after passing what it threw to
         *         the current thread's uncaught exception handler.
         */
        @SuppressWarnings({"unchecked", "java:S1181"})
        private static int start(final ToIntFunction<?> func, final int error, final MemorySegment arg) {
            try {
                return ((ToIntFunction<? super MemorySegment>) func).applyAsInt(arg);
            } catch (final Throwable t) {
                uncaught(t);
                return error;
            }
        }

        /**
         * Accepts the specified value, of a thread-specific storage, with the specified destructor.
         *
         * @param dtor the destructor.
         * @param val  the value.
         */
        @SuppressWarnings({"unchecked", "java:S1181"})
        private static void destroy(final Consumer<?> dtor, final MemorySegment val) {
            try {
                ((Consumer<? super MemorySegment>) dtor).accept(val);
            } catch (final Throwable t) {
                uncaught(t);
            }
        }

        private Upcalls() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    /**
     * A runnable called back from {@code call_once}, which must not throw; its failure is kept, to be rethrown after
     * the call.
     */
    private static final class Once {

        private Once(final Runnable delegate) {
            super();
            this.delegate = delegate;
        }

        @SuppressWarnings("java:S1181")
        private void run() {
            try {
                delegate.run();
            } catch (final Throwable t) {
                failure = t;
            }
        }

        private void rethrowIfFailed() throws Throwable {
            if (failure != null) {
                throw failure;
            }
        }

        private final Runnable delegate;

        private Throwable failure;
    }

    // ------------------------------------------------------------------------------- 7.28.2 initialization functions

    private static void _call_once(final MemorySegment flag, final MemorySegment func) throws Throwable {
        _F_call_once.HANDLE.invokeExact(flag, func);
    }

    /**
     * Calls the specified C function exactly once for the specified flag, the first time this is called with the
     * flag, using C's {@code call_once}.
     * <p>
     * Completion of the effective call synchronizes with all later calls with the same flag; a concurrent call with
     * the same flag blocks until the effective call completes. Calling {@code call_once} with the same flag from
     * within {@code func} deadlocks.
     *
     * @param flag a {@link #once_flag() once_flag}, initialized with {@link Macro#ONCE_FLAG_INIT() ONCE_FLAG_INIT};
     *             e.g. {@link #once_flag(SegmentAllocator)}; written.
     * @param func a pointer to a C function {@code void (*)(void)}; must not be {@link MemorySegment#NULL}.
     * @throws IllegalArgumentException      if {@code flag} or {@code func} is {@link MemorySegment#NULL}, or
     *                                       {@code flag} is smaller than a {@code once_flag}, or read-only.
     * @throws UnsupportedOperationException if {@code once_flag} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code call_once} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     * @see #call_once(MemorySegment, Runnable)
     */
    public static void call_once(final MemorySegment flag, final MemorySegment func) throws Throwable {
        requireWritableObject(flag, once_flag(), "flag");
        _call_once(flag, requireNonNULL(func, "func"));
    }

    /**
     * Runs the specified runnable exactly once for the specified flag, the first time this is called with the flag,
     * using C's {@code call_once}.
     * <p>
     * The runnable is called back from C, through an upcall stub, on the current thread; the stub is freed when this
     * method returns. An exception thrown by the runnable would terminate the JVM, were it let out of the upcall;
     * instead, it is caught, and rethrown once {@code call_once} returns. C then considers the call complete: the flag
     * is set, and no later call with it runs anything.
     * <p>
     * Completion of the effective call synchronizes with all later calls with the same flag; a concurrent call with
     * the same flag blocks until the effective call completes. Calling {@code call_once} with the same flag from
     * within {@code func} deadlocks.
     *
     * @param flag a {@link #once_flag() once_flag}, initialized with {@link Macro#ONCE_FLAG_INIT() ONCE_FLAG_INIT};
     *             e.g. {@link #once_flag(SegmentAllocator)}; written.
     * @param func the runnable.
     * @throws IllegalArgumentException      if {@code flag} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code once_flag}, or read-only.
     * @throws UnsupportedOperationException if {@code once_flag} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code call_once} is not in the running C library.
     * @throws Throwable                     if the invocation fails, or what {@code func} threw.
     */
    public static void call_once(final MemorySegment flag, final Runnable func) throws Throwable {
        Objects.requireNonNull(func, "func is null");
        requireWritableObject(flag, once_flag(), "flag");
        final var once = new Once(func);
        try (var arena = Arena.ofConfined()) {
            final var stub = Linker.nativeLinker().upcallStub(
                    Upcalls.RUN.bindTo(once),
                    FunctionDescriptor.ofVoid(),
                    arena
            );
            _call_once(flag, stub);
        }
        once.rethrowIfFailed();
    }

    // -------------------------------------------------------------------------- 7.28.3 condition variable functions

    private static int _cnd_broadcast(final MemorySegment cond) throws Throwable {
        return (int) _F_cnd_broadcast.HANDLE.invokeExact(cond);
    }

    /**
     * Unblocks all the threads that are blocked on the specified condition variable at the time of the call using C's
     * {@code cnd_broadcast}; does nothing if no threads are blocked on it.
     *
     * @param cond a {@link #cnd_t() cnd_t}, initialized with {@link #cnd_init(MemorySegment) cnd_init}.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code cond} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code cnd_t}, or read-only.
     * @throws UnsupportedOperationException if {@code cnd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code cnd_broadcast} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int cnd_broadcast(final MemorySegment cond) throws Throwable {
        return _cnd_broadcast(requireCnd(cond));
    }

    private static void _cnd_destroy(final MemorySegment cond) throws Throwable {
        _F_cnd_destroy.HANDLE.invokeExact(cond);
    }

    /**
     * Releases all resources used by the specified condition variable using C's {@code cnd_destroy}.
     * <p>
     * No thread may be blocked waiting for the condition variable.
     *
     * @param cond a {@link #cnd_t() cnd_t}, initialized with {@link #cnd_init(MemorySegment) cnd_init}.
     * @throws IllegalArgumentException      if {@code cond} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code cnd_t}, or read-only.
     * @throws UnsupportedOperationException if {@code cnd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code cnd_destroy} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static void cnd_destroy(final MemorySegment cond) throws Throwable {
        _cnd_destroy(requireCnd(cond));
    }

    private static int _cnd_init(final MemorySegment cond) throws Throwable {
        return (int) _F_cnd_init.HANDLE.invokeExact(cond);
    }

    /**
     * Creates a condition variable, into the specified object, using C's {@code cnd_init}.
     * <p>
     * A thread that calls {@link #cnd_wait(MemorySegment, MemorySegment) cnd_wait} on a newly created condition
     * variable will block. Destroy it with {@link #cnd_destroy(MemorySegment) cnd_destroy}.
     *
     * @param cond a {@link #cnd_t() cnd_t}, e.g. {@code arena.allocate(Threads.cnd_t())}; written.
     * @return {@link Constant#thrd_success() thrd_success} on success, {@link Constant#thrd_nomem() thrd_nomem} if no
     *         memory could be allocated for the newly created condition, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code cond} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code cnd_t}, or read-only.
     * @throws UnsupportedOperationException if {@code cnd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code cnd_init} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int cnd_init(final MemorySegment cond) throws Throwable {
        return _cnd_init(requireCnd(cond));
    }

    private static int _cnd_signal(final MemorySegment cond) throws Throwable {
        return (int) _F_cnd_signal.HANDLE.invokeExact(cond);
    }

    /**
     * Unblocks one of the threads that are blocked on the specified condition variable at the time of the call using
     * C's {@code cnd_signal}; does nothing, and succeeds, if no threads are blocked on it.
     *
     * @param cond a {@link #cnd_t() cnd_t}, initialized with {@link #cnd_init(MemorySegment) cnd_init}.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code cond} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code cnd_t}, or read-only.
     * @throws UnsupportedOperationException if {@code cnd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code cnd_signal} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int cnd_signal(final MemorySegment cond) throws Throwable {
        return _cnd_signal(requireCnd(cond));
    }

    private static int _cnd_timedwait(final MemorySegment cond, final MemorySegment mtx, final MemorySegment ts)
            throws Throwable {
        return (int) _F_cnd_timedwait.HANDLE.invokeExact(cond, mtx, ts);
    }

    /**
     * Atomically unlocks the specified mutex, and blocks until the specified condition variable is signaled, or until
     * after the specified time, using C's {@code cnd_timedwait}.
     * <p>
     * The thread is unblocked by {@link #cnd_signal(MemorySegment) cnd_signal} or
     * {@link #cnd_broadcast(MemorySegment) cnd_broadcast}, after the {@code TIME_UTC}-based calendar time {@code ts}
     * (an absolute time, e.g. from {@link Time#timespec_get(MemorySegment, int) timespec_get}), or for an unspecified
     * reason (a spurious wakeup); it locks the mutex again before it returns. The mutex must be locked by the calling
     * thread.
     *
     * @param cond a {@link #cnd_t() cnd_t}, initialized with {@link #cnd_init(MemorySegment) cnd_init}.
     * @param mtx  a {@link #mtx_t() mtx_t}, locked by the calling thread.
     * @param ts   a {@link Time#timespec() struct timespec}; the {@code TIME_UTC}-based calendar time to wait until.
     * @return {@link Constant#thrd_success() thrd_success} on success, {@link Constant#thrd_timedout() thrd_timedout}
     *         if the time specified was reached without acquiring the requested resource, or
     *         {@link Constant#thrd_error() thrd_error} if the request could not be honored.
     * @throws IllegalArgumentException      if {@code cond}, {@code mtx}, or {@code ts} is {@link MemorySegment#NULL}
     *                                       or smaller than its type, or {@code cond} or {@code mtx} is read-only.
     * @throws UnsupportedOperationException if {@code cnd_t}, {@code mtx_t}, or {@code struct timespec} is not known
     *                                       for the current platform.
     * @throws UnsatisfiedLinkError          if {@code cnd_timedwait} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int cnd_timedwait(final MemorySegment cond, final MemorySegment mtx, final MemorySegment ts)
            throws Throwable {
        return _cnd_timedwait(requireCnd(cond), requireMtx(mtx), requireTimespec(ts, "ts"));
    }

    private static int _cnd_wait(final MemorySegment cond, final MemorySegment mtx) throws Throwable {
        return (int) _F_cnd_wait.HANDLE.invokeExact(cond, mtx);
    }

    /**
     * Atomically unlocks the specified mutex, and blocks until the specified condition variable is signaled, using C's
     * {@code cnd_wait}.
     * <p>
     * The thread is unblocked by {@link #cnd_signal(MemorySegment) cnd_signal} or
     * {@link #cnd_broadcast(MemorySegment) cnd_broadcast}, or for an unspecified reason (a spurious wakeup), so wait
     * in a loop testing the condition; it locks the mutex again before it returns. The mutex must be locked by the
     * calling thread.
     *
     * @param cond a {@link #cnd_t() cnd_t}, initialized with {@link #cnd_init(MemorySegment) cnd_init}.
     * @param mtx  a {@link #mtx_t() mtx_t}, locked by the calling thread.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code cond} or {@code mtx} is {@link MemorySegment#NULL}, smaller than
     *                                       its type, or read-only.
     * @throws UnsupportedOperationException if {@code cnd_t} or {@code mtx_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code cnd_wait} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int cnd_wait(final MemorySegment cond, final MemorySegment mtx) throws Throwable {
        return _cnd_wait(requireCnd(cond), requireMtx(mtx));
    }

    // ------------------------------------------------------------------------------------- 7.28.4 mutex functions

    private static void _mtx_destroy(final MemorySegment mtx) throws Throwable {
        _F_mtx_destroy.HANDLE.invokeExact(mtx);
    }

    /**
     * Releases any resources used by the specified mutex using C's {@code mtx_destroy}.
     * <p>
     * No thread may be blocked waiting for the mutex.
     *
     * @param mtx a {@link #mtx_t() mtx_t}, initialized with {@link #mtx_init(MemorySegment, int) mtx_init}.
     * @throws IllegalArgumentException      if {@code mtx} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code mtx_t}, or read-only.
     * @throws UnsupportedOperationException if {@code mtx_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code mtx_destroy} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static void mtx_destroy(final MemorySegment mtx) throws Throwable {
        _mtx_destroy(requireMtx(mtx));
    }

    private static int _mtx_init(final MemorySegment mtx, final int type) throws Throwable {
        return (int) _F_mtx_init.HANDLE.invokeExact(mtx, type);
    }

    /**
     * Creates a mutex, of the specified type, into the specified object using C's {@code mtx_init}.
     * <p>
     * {@code type} must be one of: {@link Constant#mtx_plain() mtx_plain}, for a simple non-recursive mutex;
     * {@link Constant#mtx_timed() mtx_timed}, for a non-recursive mutex that supports timeout;
     * {@code mtx_plain | mtx_recursive}, for a simple recursive mutex; or {@code mtx_timed | mtx_recursive}, for a
     * recursive mutex that supports timeout. Destroy it with {@link #mtx_destroy(MemorySegment) mtx_destroy}.
     *
     * @param mtx  a {@link #mtx_t() mtx_t}, e.g. {@code arena.allocate(Threads.mtx_t())}; written.
     * @param type the type of the mutex.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code mtx} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code mtx_t}, or read-only; or {@code type} is not one of the above.
     * @throws UnsupportedOperationException if {@code mtx_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code mtx_init} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int mtx_init(final MemorySegment mtx, final int type) throws Throwable {
        requireMtx(mtx);
        final var values = _Values.require("mtx_init");
        if (type != values.mtxPlain
            && type != values.mtxTimed
            && type != (values.mtxPlain | values.mtxRecursive)
            && type != (values.mtxTimed | values.mtxRecursive)) {
            throw new IllegalArgumentException("type(" + type + ") is not a valid type of mutex");
        }
        return _mtx_init(mtx, type);
    }

    private static int _mtx_lock(final MemorySegment mtx) throws Throwable {
        return (int) _F_mtx_lock.HANDLE.invokeExact(mtx);
    }

    /**
     * Blocks until it locks the specified mutex using C's {@code mtx_lock}.
     * <p>
     * A non-recursive mutex must not be already locked by the calling thread (it deadlocks on glibc and musl). Prior
     * calls to {@link #mtx_unlock(MemorySegment) mtx_unlock} on the same mutex synchronize with this operation.
     *
     * @param mtx a {@link #mtx_t() mtx_t}, initialized with {@link #mtx_init(MemorySegment, int) mtx_init}.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code mtx} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code mtx_t}, or read-only.
     * @throws UnsupportedOperationException if {@code mtx_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code mtx_lock} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int mtx_lock(final MemorySegment mtx) throws Throwable {
        return _mtx_lock(requireMtx(mtx));
    }

    private static int _mtx_timedlock(final MemorySegment mtx, final MemorySegment ts) throws Throwable {
        return (int) _F_mtx_timedlock.HANDLE.invokeExact(mtx, ts);
    }

    /**
     * Blocks until it locks the specified mutex, or until after the specified time, using C's {@code mtx_timedlock}.
     * <p>
     * The mutex must support timeout ({@link Constant#mtx_timed() mtx_timed}). {@code ts} is an absolute
     * {@code TIME_UTC}-based calendar time, e.g. from {@link Time#timespec_get(MemorySegment, int) timespec_get}. If
     * the operation succeeds, prior calls to {@link #mtx_unlock(MemorySegment) mtx_unlock} on the same mutex
     * synchronize with it.
     *
     * @param mtx a {@link #mtx_t() mtx_t}, initialized with {@link #mtx_init(MemorySegment, int) mtx_init} as
     *            {@code mtx_timed}.
     * @param ts  a {@link Time#timespec() struct timespec}; the {@code TIME_UTC}-based calendar time to wait until.
     * @return {@link Constant#thrd_success() thrd_success} on success, {@link Constant#thrd_timedout() thrd_timedout}
     *         if the time specified was reached without acquiring the requested resource, or
     *         {@link Constant#thrd_error() thrd_error} if the request could not be honored.
     * @throws IllegalArgumentException      if {@code mtx} or {@code ts} is {@link MemorySegment#NULL}, or smaller
     *                                       than its type, or {@code mtx} is read-only.
     * @throws UnsupportedOperationException if {@code mtx_t} or {@code struct timespec} is not known for the current
     *                                       platform.
     * @throws UnsatisfiedLinkError          if {@code mtx_timedlock} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int mtx_timedlock(final MemorySegment mtx, final MemorySegment ts) throws Throwable {
        return _mtx_timedlock(requireMtx(mtx), requireTimespec(ts, "ts"));
    }

    private static int _mtx_trylock(final MemorySegment mtx) throws Throwable {
        return (int) _F_mtx_trylock.HANDLE.invokeExact(mtx);
    }

    /**
     * Endeavors to lock the specified mutex, without blocking, using C's {@code mtx_trylock}.
     * <p>
     * If the operation succeeds, prior calls to {@link #mtx_unlock(MemorySegment) mtx_unlock} on the same mutex
     * synchronize with it. It may spuriously fail to lock an unused mutex.
     *
     * @param mtx a {@link #mtx_t() mtx_t}, initialized with {@link #mtx_init(MemorySegment, int) mtx_init}.
     * @return {@link Constant#thrd_success() thrd_success} on success, {@link Constant#thrd_busy() thrd_busy} if the
     *         mutex is already locked (or spuriously), or {@link Constant#thrd_error() thrd_error} if the request
     *         could not be honored.
     * @throws IllegalArgumentException      if {@code mtx} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code mtx_t}, or read-only.
     * @throws UnsupportedOperationException if {@code mtx_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code mtx_trylock} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int mtx_trylock(final MemorySegment mtx) throws Throwable {
        return _mtx_trylock(requireMtx(mtx));
    }

    private static int _mtx_unlock(final MemorySegment mtx) throws Throwable {
        return (int) _F_mtx_unlock.HANDLE.invokeExact(mtx);
    }

    /**
     * Unlocks the specified mutex using C's {@code mtx_unlock}.
     * <p>
     * The mutex must be locked by the calling thread.
     *
     * @param mtx a {@link #mtx_t() mtx_t}, locked by the calling thread.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code mtx} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code mtx_t}, or read-only.
     * @throws UnsupportedOperationException if {@code mtx_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code mtx_unlock} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int mtx_unlock(final MemorySegment mtx) throws Throwable {
        return _mtx_unlock(requireMtx(mtx));
    }

    // ------------------------------------------------------------------------------------ 7.28.5 thread functions

    private static int _thrd_create(final MemorySegment thr, final MemorySegment func, final MemorySegment arg)
            throws Throwable {
        return (int) _F_thrd_create.HANDLE.invokeExact(thr, func, arg);
    }

    /**
     * Creates a new thread executing the specified C function with the specified argument, {@code func(arg)}, using
     * C's {@code thrd_create}.
     * <p>
     * On success, the identifier of the new thread is stored into {@code thr}; read it with
     * {@code thr.get(Threads.thrd_t(), 0L)}. Returning from {@code func} has the same behavior as calling
     * {@link #thrd_exit(int) thrd_exit} with its result. The completion of {@code thrd_create} synchronizes with the
     * beginning of the new thread. Join the thread with {@link #thrd_join(long, MemorySegment) thrd_join}, or detach
     * it with {@link #thrd_detach(long) thrd_detach}.
     *
     * @param thr  a {@link #thrd_t() thrd_t}; written.
     * @param func a pointer to a C function {@code int (*)(void *)} ({@code thrd_start_t}); must not be
     *             {@link MemorySegment#NULL}, and must stay valid until the new thread has terminated.
     * @param arg  the argument to {@code func}; may be {@link MemorySegment#NULL}.
     * @return {@link Constant#thrd_success() thrd_success} on success, {@link Constant#thrd_nomem() thrd_nomem} if no
     *         memory could be allocated for the thread requested, or {@link Constant#thrd_error() thrd_error} if the
     *         request could not be honored.
     * @throws IllegalArgumentException      if {@code thr} or {@code func} is {@link MemorySegment#NULL}, or
     *                                       {@code thr} is smaller than a {@code thrd_t}, or read-only.
     * @throws UnsupportedOperationException if {@code thrd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code thrd_create} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     * @see #thrd_create(Arena, MemorySegment, ToIntFunction, MemorySegment)
     */
    public static int thrd_create(final MemorySegment thr, final MemorySegment func, final MemorySegment arg)
            throws Throwable {
        requireWritableObject(thr, thrd_t(), "thr");
        requireNonNULL(func, "func");
        Objects.requireNonNull(arg, "arg is null");
        return _thrd_create(thr, func, arg);
    }

    /**
     * Creates a new thread applying the specified function to the specified argument using C's {@code thrd_create}.
     * <p>
     * The function is called back from C, through an upcall stub allocated in {@code arena}, on the new thread, which
     * the JVM attaches for the upcall as a daemon {@link Thread} (so {@link Thread#currentThread()} works in
     * {@code func}), and detaches when it terminates. The stub must stay valid until the new thread has terminated,
     * as the thread runs it until then; so {@code arena} must not be closed before:
     * <ul>
     *   <li>{@link #thrd_join(long, MemorySegment) thrd_join} has returned, for a thread joined; e.g. create the
     *   thread, and join it, within the same {@code try}-with-resources block of an {@link Arena#ofConfined()} or an
     *   {@link Arena#ofShared()};</li>
     *   <li>the process ends, for a thread {@link #thrd_detach(long) detached}, whose termination cannot be known for
     *   sure; use {@link Arena#global()}, whose stub is never freed (a leak of one stub per thread).</li>
     * </ul>
     * An {@link Arena#ofAuto()} frees the stub once it is unreachable, which may happen while the thread runs; do not
     * use one. The stub is not freed if the thread could not be created; it is freed with {@code arena}.
     * <p>
     * An exception thrown by {@code func} would terminate the JVM, were it let out of the upcall; instead, it is passed
     * to the {@linkplain Thread#getUncaughtExceptionHandler() uncaught exception handler} of the new thread (by
     * default, its thread group's, which prints it to {@link System#err}; {@code func} may set its own, with
     * {@code Thread.currentThread().setUncaughtExceptionHandler(...)}), as with a Java {@link Thread}; and the thread
     * terminates with {@link Constant#thrd_error() thrd_error} as its result code, which {@code thrd_join} stores.
     * Whatever the handler throws is discarded. A {@code func} which may itself return {@code thrd_error} should keep
     * its exceptions, rather than throw them, to tell the two apart.
     * <p>
     * {@code func} must not call {@link #thrd_exit(int) thrd_exit}: it would end the thread under the JVM's frames.
     *
     * @param arena the arena of the upcall stub; see above.
     * @param thr   a {@link #thrd_t() thrd_t}; written.
     * @param func  the function to apply on the new thread; its result is the thread's result code.
     * @param arg   the argument to {@code func}, as a zero-length segment; may be {@link MemorySegment#NULL}.
     * @return {@link Constant#thrd_success() thrd_success} on success, {@link Constant#thrd_nomem() thrd_nomem} if no
     *         memory could be allocated for the thread requested, or {@link Constant#thrd_error() thrd_error} if the
     *         request could not be honored.
     * @throws IllegalArgumentException      if {@code thr} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code thrd_t}, or read-only.
     * @throws IllegalStateException         if {@code arena} is already closed.
     * @throws UnsupportedOperationException if {@code thrd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code thrd_create} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int thrd_create(final Arena arena, final MemorySegment thr,
                                  final ToIntFunction<? super MemorySegment> func, final MemorySegment arg)
            throws Throwable {
        requireAlive(arena);
        Objects.requireNonNull(func, "func is null");
        Objects.requireNonNull(arg, "arg is null");
        requireWritableObject(thr, thrd_t(), "thr");
        final var stub = Linker.nativeLinker().upcallStub(
                MethodHandles.insertArguments(Upcalls.START, 0, func, Constant.thrd_error()),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS),
                arena
        );
        return _thrd_create(thr, stub, arg);
    }

    private static long _thrd_current() throws Throwable {
        return (long) _F_thrd_current.HANDLE.invokeExact();
    }

    /**
     * Identifies the calling thread using C's {@code thrd_current}.
     * <p>
     * On a virtual thread, this identifies its current carrier thread.
     *
     * @return the identifier of the calling thread.
     * @throws UnsupportedOperationException if {@code thrd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code thrd_current} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static long thrd_current() throws Throwable {
        requireKnown("thrd_t");
        return _thrd_current();
    }

    private static int _thrd_detach(final long thr) throws Throwable {
        return (int) _F_thrd_detach.HANDLE.invokeExact(thr);
    }

    /**
     * Tells the operating system to dispose of any resources allocated to the specified thread when it terminates
     * using C's {@code thrd_detach}.
     * <p>
     * The thread must not have been previously detached or joined; and must be one created by
     * {@link #thrd_create(MemorySegment, MemorySegment, MemorySegment) thrd_create}, not a thread of the JVM.
     *
     * @param thr the identifier of the thread.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws UnsupportedOperationException if {@code thrd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code thrd_detach} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int thrd_detach(final long thr) throws Throwable {
        requireKnown("thrd_t");
        return _thrd_detach(thr);
    }

    private static int _thrd_equal(final long thr0, final long thr1) throws Throwable {
        return (int) _F_thrd_equal.HANDLE.invokeExact(thr0, thr1);
    }

    /**
     * Determines whether the specified threads are the same thread using C's {@code thrd_equal}.
     *
     * @param thr0 the identifier of a thread.
     * @param thr1 the identifier of another thread.
     * @return zero if {@code thr0} and {@code thr1} refer to different threads; non-zero otherwise.
     * @throws UnsupportedOperationException if {@code thrd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code thrd_equal} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int thrd_equal(final long thr0, final long thr1) throws Throwable {
        requireKnown("thrd_t");
        return _thrd_equal(thr0, thr1);
    }

    private static void _thrd_exit(final int res) throws Throwable {
        _F_thrd_exit.HANDLE.invokeExact(res);
    }

    /**
     * Terminates the calling thread, with the specified result code, using C's {@code thrd_exit}; never returns.
     * <em>Never call this from Java.</em>
     * <p>
     * C first calls the destructors of the thread-specific storage of the thread (up to
     * {@link Macro#TSS_DTOR_ITERATIONS() TSS_DTOR_ITERATIONS} times), and then terminates the OS thread. Any thread
     * calling this method runs Java code: a thread of the JVM (a platform thread, or the carrier of a virtual thread),
     * or a thread created by {@link #thrd_create(Arena, MemorySegment, ToIntFunction, MemorySegment) thrd_create}
     * within its function. The OS thread would then end under the JVM's own frames, without the JVM knowing: on glibc,
     * {@code thrd_exit} ({@code pthread_exit}) unwinds the stack through the JVM's frames; on musl, it discards them.
     * Either may crash the JVM, or leave it waiting forever for a thread which is gone (e.g. in {@link Thread#join()},
     * or at the end of the program, for a non-daemon thread); and the main thread, once it is the last thread, would
     * end the process as {@code exit(EXIT_SUCCESS)} does.
     * <p>
     * This method is bound for completeness only. A thread running only C code may end with {@code thrd_exit}, e.g. a
     * C function passed to {@link #thrd_create(MemorySegment, MemorySegment, MemorySegment) thrd_create}.
     *
     * @param res the result code of the thread, which {@link #thrd_join(long, MemorySegment) thrd_join} stores.
     * @throws UnsatisfiedLinkError if {@code thrd_exit} is not in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public static void thrd_exit(final int res) throws Throwable {
        _thrd_exit(res);
    }

    private static int _thrd_join(final long thr, final MemorySegment res) throws Throwable {
        return (int) _F_thrd_join.HANDLE.invokeExact(thr, res);
    }

    /**
     * Blocks until the specified thread has terminated, and stores its result code, using C's {@code thrd_join}.
     * <p>
     * The termination of the thread synchronizes with the completion of {@code thrd_join}. The thread must not have
     * been previously detached or joined; and must be one created by
     * {@link #thrd_create(MemorySegment, MemorySegment, MemorySegment) thrd_create}, not a thread of the JVM.
     *
     * @param thr the identifier of the thread.
     * @param res an {@code int}, into which the thread's result code is stored; or {@link MemorySegment#NULL} not to
     *            store it.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws IllegalArgumentException      if {@code res} is neither {@link MemorySegment#NULL} nor a writable segment
     *                                       of at least an {@code int}.
     * @throws UnsupportedOperationException if {@code thrd_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code thrd_join} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int thrd_join(final long thr, final MemorySegment res) throws Throwable {
        Objects.requireNonNull(res, "res is null");
        if (!res.equals(MemorySegment.NULL)) {
            requireWritableObject(res, ValueLayout.JAVA_INT, "res");
        }
        requireKnown("thrd_t");
        return _thrd_join(thr, res);
    }

    private static int _thrd_sleep(final MemorySegment duration, final MemorySegment remaining) throws Throwable {
        return (int) _F_thrd_sleep.HANDLE.invokeExact(duration, remaining);
    }

    /**
     * Suspends the calling thread until the specified interval has elapsed, or a signal which is not being ignored is
     * received, using C's {@code thrd_sleep}.
     * <p>
     * The suspension may be longer than requested, rounded up to the sleep resolution or by the scheduling of other
     * activity; except when interrupted by a signal, it is not shorter, as measured by the system clock
     * {@code TIME_UTC}. If interrupted by a signal, and {@code remaining} is not {@link MemorySegment#NULL}, the time
     * remaining (the interval requested minus the time actually slept) is stored into {@code remaining}.
     * {@code duration} and {@code remaining} may be the same object. Unlike {@link Thread#sleep(long)}, this is not
     * interrupted by {@link Thread#interrupt()}.
     *
     * @param duration  a {@link Time#timespec() struct timespec}; the interval to sleep.
     * @param remaining a {@link Time#timespec() struct timespec}, written if interrupted by a signal; or
     *                  {@link MemorySegment#NULL}.
     * @return {@code 0} if the requested time has elapsed, {@code -1} if interrupted by a signal, or another negative
     *         value (or {@code -1}) if it fails.
     * @throws IllegalArgumentException      if {@code duration} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code struct timespec}; or {@code remaining} is neither
     *                                       {@link MemorySegment#NULL} nor a writable segment of at least a
     *                                       {@code struct timespec}.
     * @throws UnsupportedOperationException if {@code struct timespec} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code thrd_sleep} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int thrd_sleep(final MemorySegment duration, final MemorySegment remaining) throws Throwable {
        requireTimespec(duration, "duration");
        Objects.requireNonNull(remaining, "remaining is null");
        if (!remaining.equals(MemorySegment.NULL)) {
            requireWritableObject(remaining, Time.timespec(), "remaining");
        }
        return _thrd_sleep(duration, remaining);
    }

    private static void _thrd_yield() throws Throwable {
        _F_thrd_yield.HANDLE.invokeExact();
    }

    /**
     * Endeavors to permit other threads to run, even if the current thread would ordinarily continue to run, using C's
     * {@code thrd_yield}.
     *
     * @throws UnsatisfiedLinkError if {@code thrd_yield} is not in the running C library.
     * @throws Throwable            if the invocation fails.
     */
    public static void thrd_yield() throws Throwable {
        _thrd_yield();
    }

    // ------------------------------------------------------------------- 7.28.6 thread-specific storage functions

    private static int _tss_create(final MemorySegment key, final MemorySegment dtor) throws Throwable {
        return (int) _F_tss_create.HANDLE.invokeExact(key, dtor);
    }

    /**
     * Creates a thread-specific storage pointer, with the specified C destructor, using C's {@code tss_create}.
     * <p>
     * On success, the key is stored into {@code key}; read it with {@code key.get(Threads.tss_t(), 0L)}. Its value is
     * a null pointer in all existing threads, and in each new thread. When a thread terminates, C calls {@code dtor}
     * with the thread's value, if both are not null; but not at program termination. This must not be called from
     * within a destructor.
     *
     * @param key  a {@link #tss_t() tss_t}; written.
     * @param dtor a pointer to a C function {@code void (*)(void *)} ({@code tss_dtor_t}), e.g. {@code free}; or
     *             {@link MemorySegment#NULL} for no destructor.
     * @return {@link Constant#thrd_success() thrd_success} on success; or {@link Constant#thrd_error() thrd_error},
     *         with {@code key} indeterminate.
     * @throws IllegalArgumentException      if {@code key} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code tss_t}, or read-only.
     * @throws UnsupportedOperationException if {@code tss_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code tss_create} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     * @see #tss_create(Arena, MemorySegment, Consumer)
     */
    public static int tss_create(final MemorySegment key, final MemorySegment dtor) throws Throwable {
        requireWritableObject(key, tss_t(), "key");
        Objects.requireNonNull(dtor, "dtor is null");
        return _tss_create(key, dtor);
    }

    /**
     * Creates a thread-specific storage pointer, with the specified Java destructor, using C's {@code tss_create}.
     * <p>
     * On success, the key is stored into {@code key}; read it with {@code key.get(Threads.tss_t(), 0L)}. Its value is
     * a null pointer in all existing threads, and in each new thread. When a thread terminates, C calls {@code dtor}
     * with the thread's value (as a zero-length segment), if it is not null; but not at program termination. This
     * must not be called from within a destructor.
     * <p>
     * The destructor is called back from C, through an upcall stub allocated in {@code arena}, while a thread
     * terminates: a thread created by {@link #thrd_create(MemorySegment, MemorySegment, MemorySegment) thrd_create},
     * or a platform thread of the JVM, possibly after the JVM has detached the thread, which the upcall then attaches
     * again. The stub must stay valid until no thread can call it anymore: do not close {@code arena} before
     * {@link #tss_delete(int) tss_delete} has returned, and no thread is terminating; or use {@link Arena#global()}.
     * <p>
     * An exception thrown by {@code dtor} would terminate the JVM, were it let out of the upcall; instead, it is passed
     * to the {@linkplain Thread#getUncaughtExceptionHandler() uncaught exception handler} of the terminating thread,
     * and whatever the handler throws is discarded.
     *
     * @param arena the arena of the upcall stub; see above.
     * @param key   a {@link #tss_t() tss_t}; written.
     * @param dtor  the destructor.
     * @return {@link Constant#thrd_success() thrd_success} on success; or {@link Constant#thrd_error() thrd_error},
     *         with {@code key} indeterminate.
     * @throws IllegalArgumentException      if {@code key} is {@link MemorySegment#NULL}, smaller than a
     *                                       {@code tss_t}, or read-only.
     * @throws IllegalStateException         if {@code arena} is already closed.
     * @throws UnsupportedOperationException if {@code tss_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code tss_create} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int tss_create(final Arena arena, final MemorySegment key,
                                 final Consumer<? super MemorySegment> dtor)
            throws Throwable {
        requireAlive(arena);
        Objects.requireNonNull(dtor, "dtor is null");
        requireWritableObject(key, tss_t(), "key");
        final var stub = Linker.nativeLinker().upcallStub(
                Upcalls.DESTROY.bindTo(dtor),
                FunctionDescriptor.ofVoid(ValueLayout.ADDRESS),
                arena
        );
        return _tss_create(key, stub);
    }

    private static void _tss_delete(final int key) throws Throwable {
        _F_tss_delete.HANDLE.invokeExact(key);
    }

    /**
     * Releases any resources used by the specified thread-specific storage using C's {@code tss_delete}; calls no
     * destructor.
     * <p>
     * {@code key} must have been returned by {@link #tss_create(MemorySegment, MemorySegment) tss_create}, and not
     * deleted. Whether a call while another thread executes destructors affects the number of calls of the destructor
     * of {@code key} on that thread is unspecified.
     *
     * @param key the key.
     * @throws UnsupportedOperationException if {@code tss_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code tss_delete} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static void tss_delete(final int key) throws Throwable {
        requireKnown("tss_t");
        _tss_delete(key);
    }

    private static MemorySegment _tss_get(final int key) throws Throwable {
        return (MemorySegment) _F_tss_get.HANDLE.invokeExact(key);
    }

    /**
     * Returns the value of the specified thread-specific storage for the current thread using C's {@code tss_get}.
     * <p>
     * {@code key} must have been returned by {@link #tss_create(MemorySegment, MemorySegment) tss_create}, and not
     * deleted. On a virtual thread, this is the value of its current carrier thread.
     *
     * @param key the key.
     * @return the value for the current thread, as a zero-length segment; or {@link MemorySegment#NULL} if it is null
     *         or unsuccessful.
     * @throws UnsupportedOperationException if {@code tss_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code tss_get} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static MemorySegment tss_get(final int key) throws Throwable {
        requireKnown("tss_t");
        return _tss_get(key);
    }

    private static int _tss_set(final int key, final MemorySegment val) throws Throwable {
        return (int) _F_tss_set.HANDLE.invokeExact(key, val);
    }

    /**
     * Sets the value of the specified thread-specific storage for the current thread using C's {@code tss_set}; does
     * not call the destructor on the value replaced.
     * <p>
     * {@code key} must have been returned by {@link #tss_create(MemorySegment, MemorySegment) tss_create}, and not
     * deleted. On a virtual thread, this sets the value of its current carrier thread.
     *
     * @param key the key.
     * @param val the value; may be {@link MemorySegment#NULL}.
     * @return {@link Constant#thrd_success() thrd_success} on success, or {@link Constant#thrd_error() thrd_error} if
     *         the request could not be honored.
     * @throws UnsupportedOperationException if {@code tss_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if {@code tss_set} is not in the running C library.
     * @throws Throwable                     if the invocation fails.
     */
    public static int tss_set(final int key, final MemorySegment val) throws Throwable {
        Objects.requireNonNull(val, "val is null");
        requireKnown("tss_t");
        return _tss_set(key, val);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private Threads() {
        throw new AssertionError("instantiation is not allowed");
    }
}
