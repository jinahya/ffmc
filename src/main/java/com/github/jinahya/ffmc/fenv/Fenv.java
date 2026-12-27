package com.github.jinahya.ffmc.fenv;

import com.github.jinahya.ffmc.fenv.function._F_feclearexcept;
import com.github.jinahya.ffmc.fenv.function._F_fegetenv;
import com.github.jinahya.ffmc.fenv.function._F_fegetexceptflag;
import com.github.jinahya.ffmc.fenv.function._F_fegetmode;
import com.github.jinahya.ffmc.fenv.function._F_fegetround;
import com.github.jinahya.ffmc.fenv.function._F_feholdexcept;
import com.github.jinahya.ffmc.fenv.function._F_feraiseexcept;
import com.github.jinahya.ffmc.fenv.function._F_fesetenv;
import com.github.jinahya.ffmc.fenv.function._F_fesetexcept;
import com.github.jinahya.ffmc.fenv.function._F_fesetexceptflag;
import com.github.jinahya.ffmc.fenv.function._F_fesetmode;
import com.github.jinahya.ffmc.fenv.function._F_fesetround;
import com.github.jinahya.ffmc.fenv.function._F_fetestexcept;
import com.github.jinahya.ffmc.fenv.function._F_fetestexceptflag;
import com.github.jinahya.ffmc.fenv.function._F_feupdateenv;
import com.github.jinahya.ffmc.fenv.macro._Values;
import com.github.jinahya.ffmc.internal.Handles;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;

/**
 * Functions from {@code <fenv.h>}; the floating-point environment: status flags (the exceptions raised) and control
 * modes (e.g. the rounding direction).
 * <p>
 * <strong>Warning: the floating-point environment is per thread, and the JVM shares it with Java code.</strong> A
 * downcall runs on the calling Java thread, so whatever it changes stays in effect for the Java code that thread runs
 * next:
 * <ul>
 *   <li>Changing the rounding direction ({@link #fesetround(int) fesetround}, {@link #fesetmode(MemorySegment)
 *   fesetmode}, {@link #fesetenv(MemorySegment) fesetenv}, {@link #feupdateenv(MemorySegment) feupdateenv}) changes
 *   the results of Java's {@code float} and {@code double} arithmetic on that thread, which the Java Language
 *   Specification defines as round-to-nearest. Interpreted and JIT-compiled code may then disagree (the JIT compiler
 *   folds constants assuming round-to-nearest), and the JDK's own code (e.g. {@link Math}, {@link Double#toString(
 *   double)}, the parsing of decimal strings) may return wrong results.</li>
 *   <li>An environment from elsewhere installed with {@code fesetenv} may enable floating-point traps, after which an
 *   ordinary Java division may raise {@code SIGFPE} and crash the JVM.</li>
 * </ul>
 * Use this class to observe and control the environment of C code called through downcalls, and restore the
 * environment before returning to Java arithmetic, as in:
 * {@snippet :
 * try (var arena = Arena.ofConfined()) {
 *     final var env = arena.allocate(Fenv.fenv_t());
 *     Fenv.fegetenv(env);
 *     try {
 *         Fenv.fesetround(Fenv.Macro.FE_UPWARD());
 *         // downcalls only; no floating-point arithmetic in Java here
 *     } finally {
 *         Fenv.fesetenv(env);
 *     }
 * }
 * }
 * Also, the status flags are not Java's to rely on: the JVM may itself use floating-point arithmetic, and so raise
 * flags (e.g. "inexact"), between two downcalls; and the first invocation of each function here, which links its
 * downcall handle, was seen to change the thread's flags (on macOS, aarch64: a flag raised just before was lost).
 * Invoke each function once beforehand, keep sequences of downcalls back-to-back, and test only the flags C code is
 * expected to have raised.
 * <p>
 * The macros' values and the sizes of the types are known per C library and architecture; see {@link Macro}. The
 * functions new in C23 ({@code fesetexcept}, {@code fetestexceptflag}, {@code fegetmode}, {@code fesetmode}) are
 * missing from musl and macOS, where their invocations throw {@link UnsatisfiedLinkError}.
 * <p>
 * Not bound: {@code fe_dec_getround} and {@code fe_dec_setround}, of the decimal floating types; and the pragmas
 * {@code FENV_ACCESS}, {@code FENV_ROUND}, and {@code FENV_DEC_ROUND}, which are directives to a C compiler.
 *
 * @see Macro
 */
public final class Fenv {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Macros from {@code <fenv.h>}.
     * <p>
     * Their values are bits of the floating-point unit's registers, and differ per architecture as well as per C
     * library; they were taken by compiling a C program against each library's {@code <fenv.h>}, on aarch64 for glibc
     * 2.41 (Debian), musl 1.2.6 (Alpine), and macOS (arm64), and on x86_64 (emulated) for glibc and musl. Each method
     * throws {@link UnsupportedOperationException} on another platform (e.g. macOS on x86_64).
     * <p>
     * Not defined on any of them, and not included: {@code FE_TONEARESTFROMZERO}, and the decimal
     * {@code FE_DEC_*}. Not included either: implementation-defined macros (e.g. {@code FE_DENORM} of musl on x86_64,
     * {@code FE_FLUSHTOZERO} of macOS, {@code FE_NOMASK_ENV} of glibc), and {@code FE_DYNAMIC}, an argument of a
     * pragma.
     */
    public static final class Macro {

        /**
         * Returns the value of {@code FE_DIVBYZERO}; the "divide-by-zero" floating-point exception.
         *
         * @return the value of {@code FE_DIVBYZERO}; {@code 2} on aarch64, {@code 4} on x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_DIVBYZERO() {
            return _Values.require("FE_DIVBYZERO").feDivbyzero;
        }

        /**
         * Returns the value of {@code FE_INEXACT}; the "inexact" floating-point exception.
         *
         * @return the value of {@code FE_INEXACT}; {@code 16} on aarch64, {@code 32} on x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_INEXACT() {
            return _Values.require("FE_INEXACT").feInexact;
        }

        /**
         * Returns the value of {@code FE_INVALID}; the "invalid" floating-point exception.
         *
         * @return the value of {@code FE_INVALID}; {@code 1} on aarch64 and x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_INVALID() {
            return _Values.require("FE_INVALID").feInvalid;
        }

        /**
         * Returns the value of {@code FE_OVERFLOW}; the "overflow" floating-point exception.
         *
         * @return the value of {@code FE_OVERFLOW}; {@code 4} on aarch64, {@code 8} on x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_OVERFLOW() {
            return _Values.require("FE_OVERFLOW").feOverflow;
        }

        /**
         * Returns the value of {@code FE_UNDERFLOW}; the "underflow" floating-point exception.
         *
         * @return the value of {@code FE_UNDERFLOW}; {@code 8} on aarch64, {@code 16} on x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_UNDERFLOW() {
            return _Values.require("FE_UNDERFLOW").feUnderflow;
        }

        /**
         * Returns the value of {@code FE_ALL_EXCEPT}; the bitwise OR of all floating-point exception macros defined by
         * the implementation, including implementation-defined ones.
         *
         * @return the value of {@code FE_ALL_EXCEPT}; on aarch64, {@code 31} on glibc and musl, and {@code 159} on
         *         macOS (with its {@code FE_FLUSHTOZERO}, {@code 128}); on x86_64, {@code 61} on glibc, and {@code 63}
         *         on musl (with its {@code FE_DENORM}, {@code 2}).
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_ALL_EXCEPT() {
            return _Values.require("FE_ALL_EXCEPT").feAllExcept;
        }

        /**
         * Returns the value of {@code FE_DOWNWARD}; rounding toward negative infinity.
         *
         * @return the value of {@code FE_DOWNWARD}; {@code 0x800000} on aarch64, {@code 0x400} on x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_DOWNWARD() {
            return _Values.require("FE_DOWNWARD").feDownward;
        }

        /**
         * Returns the value of {@code FE_TONEAREST}; rounding to nearest, ties to even; the default, and the only
         * direction Java's arithmetic is defined for.
         *
         * @return the value of {@code FE_TONEAREST}; {@code 0} on aarch64 and x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_TONEAREST() {
            return _Values.require("FE_TONEAREST").feTonearest;
        }

        /**
         * Returns the value of {@code FE_TOWARDZERO}; rounding toward zero.
         *
         * @return the value of {@code FE_TOWARDZERO}; {@code 0xc00000} on aarch64, {@code 0xc00} on x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_TOWARDZERO() {
            return _Values.require("FE_TOWARDZERO").feTowardzero;
        }

        /**
         * Returns the value of {@code FE_UPWARD}; rounding toward positive infinity.
         *
         * @return the value of {@code FE_UPWARD}; {@code 0x400000} on aarch64, {@code 0x800} on x86_64.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static int FE_UPWARD() {
            return _Values.require("FE_UPWARD").feUpward;
        }

        /**
         * Returns the value of {@code FE_DFL_ENV}; a pointer to the default floating-point environment, the one
         * installed at program startup, for {@link Fenv#fesetenv(MemorySegment) fesetenv} and
         * {@link Fenv#feupdateenv(MemorySegment) feupdateenv}.
         * <p>
         * On glibc and musl, it is not an object but the special address {@code ((const fenv_t *) -1)}, returned as a
         * zero-length segment which must not be accessed; on macOS, it is {@code &_FE_DFL_ENV}, the address of a
         * global variable of the C library, returned as a read-only segment of {@link Fenv#fenv_t()}'s size.
         *
         * @return the value of {@code FE_DFL_ENV}.
         * @throws UnsupportedOperationException if the value is not known for the current platform.
         */
        public static MemorySegment FE_DFL_ENV() {
            final var values = _Values.require("FE_DFL_ENV");
            if (values.dflEnvMinusOne) {
                return MemorySegment.ofAddress(-1L);
            }
            return Handles.find(_Values.DARWIN_FE_DFL_ENV)
                    .map(s -> s.reinterpret(values.fenvSize).asReadOnly())
                    .orElseThrow(() -> new UnsupportedOperationException(
                            "FE_DFL_ENV: " + _Values.DARWIN_FE_DFL_ENV + " not found"));
        }

        /**
         * Returns the value of {@code FE_DFL_MODE}; a pointer to the default floating-point control modes, for
         * {@link Fenv#fesetmode(MemorySegment) fesetmode}.
         * <p>
         * On glibc, it is the special address {@code ((const femode_t *) -1)}, returned as a zero-length segment which
         * must not be accessed. musl and macOS define neither {@code FE_DFL_MODE} nor {@code femode_t}.
         *
         * @return the value of {@code FE_DFL_MODE}.
         * @throws UnsupportedOperationException if the value is not known, or not defined, for the current platform.
         */
        public static MemorySegment FE_DFL_MODE() {
            if (!_Values.require("FE_DFL_MODE").dflModeMinusOne) {
                throw new UnsupportedOperationException("FE_DFL_MODE is not defined on this platform");
            }
            return MemorySegment.ofAddress(-1L);
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // ----------------------------------------------------------------------------------------------------------- types

    /**
     * Returns the layout of {@code fenv_t}; the entire floating-point environment.
     * <p>
     * {@code fenv_t} is opaque; allocate one with this layout, e.g. {@code arena.allocate(Fenv.fenv_t())}, and fill it
     * with {@link #fegetenv(MemorySegment) fegetenv} or {@link #feholdexcept(MemorySegment) feholdexcept}.
     *
     * @return the layout of {@code fenv_t}; on aarch64, 8 bytes aligned to 4 on glibc and musl, 16 bytes aligned to 8
     *         on macOS; on x86_64, 32 bytes aligned to 4 on glibc and musl.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout fenv_t() {
        final var values = _Values.require("fenv_t");
        return opaque("fenv_t", values.fenvSize, values.fenvAlignment);
    }

    /**
     * Returns the layout of {@code fexcept_t}; the floating-point status flags collectively.
     * <p>
     * {@code fexcept_t} is opaque; allocate one with this layout, and fill it with
     * {@link #fegetexceptflag(MemorySegment, int) fegetexceptflag}.
     *
     * @return the layout of {@code fexcept_t}; on aarch64, 4 bytes on glibc and musl, 2 on macOS; on x86_64, 2 bytes
     *         on glibc and musl; aligned to its size.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static MemoryLayout fexcept_t() {
        final var values = _Values.require("fexcept_t");
        return opaque("fexcept_t", values.fexceptSize, values.fexceptAlignment);
    }

    /**
     * Returns the layout of {@code femode_t}; the floating-point control modes collectively. New in C23.
     * <p>
     * {@code femode_t} is opaque; allocate one with this layout, and fill it with
     * {@link #fegetmode(MemorySegment) fegetmode}.
     *
     * @return the layout of {@code femode_t}; on glibc, 4 bytes on aarch64, and 8 on x86_64; aligned to 4.
     * @throws UnsupportedOperationException if the layout is not known for the current platform, or the C library
     *                                       does not declare {@code femode_t} (musl and macOS).
     */
    public static MemoryLayout femode_t() {
        final var values = _Values.require("femode_t");
        if (values.femodeSize == 0) {
            throw new UnsupportedOperationException("femode_t is not declared on this platform");
        }
        return opaque("femode_t", values.femodeSize, values.femodeAlignment);
    }

    private static MemoryLayout opaque(final String name, final int size, final int alignment) {
        return MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE).withByteAlignment(alignment).withName(name);
    }

    // ---------------------------------------------------------------------------------------------------------- checks

    /**
     * Checks that the specified value is a subset of {@code FE_ALL_EXCEPT}, where known; C's behaviour is undefined
     * for other values.
     *
     * @param excepts the value to check.
     * @return the {@code excepts}.
     */
    private static int requireExcepts(final int excepts) {
        _Values.current().ifPresent(v -> {
            if ((excepts & ~v.feAllExcept) != 0) {
                throw new IllegalArgumentException(
                        "excepts(" + excepts + ") is not a subset of FE_ALL_EXCEPT(" + v.feAllExcept + ")");
            }
        });
        return excepts;
    }

    /**
     * Checks that the specified segment, which C writes to, is large enough and not read-only.
     *
     * @param segment the segment to check.
     * @param layout  the layout of the object C writes.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     */
    private static MemorySegment requireWritable(final MemorySegment segment, final MemoryLayout layout,
                                                 final String name) {
        if (requireBytes(segment, layout.byteSize(), name).isReadOnly()) {
            throw new IllegalArgumentException(name + " is read-only");
        }
        return segment;
    }

    /**
     * Checks the specified {@code const fenv_t *}; either {@code FE_DFL_ENV}, or large enough.
     *
     * @param envp the segment to check.
     * @return the {@code envp}.
     */
    private static MemorySegment requireEnv(final MemorySegment envp) {
        final var layout = fenv_t();
        if (envp != null && envp.isNative() && envp.address() == Macro.FE_DFL_ENV().address()) {
            return envp;
        }
        return requireBytes(envp, layout.byteSize(), "envp");
    }

    // --------------------------------------------------------------------------------------- floating-point exceptions

    private static int _feclearexcept(final int excepts) throws Throwable {
        return (int) _F_feclearexcept.HANDLE.invokeExact(excepts);
    }

    /**
     * Attempts to clear the specified floating-point exceptions using C's {@code feclearexcept}.
     *
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of {@link Macro}'s exception macros, e.g.
     *                {@code FE_OVERFLOW() | FE_INEXACT()}.
     * @return {@code 0} if {@code excepts} is {@code 0} or all the specified exceptions were cleared; non-zero
     *         otherwise.
     * @throws IllegalArgumentException if {@code excepts} has a bit not in {@link Macro#FE_ALL_EXCEPT()
     *                                  FE_ALL_EXCEPT()}, where known; undefined behaviour in C.
     * @throws Throwable                if the invocation fails.
     */
    public static int feclearexcept(final int excepts) throws Throwable {
        return _feclearexcept(requireExcepts(excepts));
    }

    private static int _fegetexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        return (int) _F_fegetexceptflag.HANDLE.invokeExact(flagp, excepts);
    }

    /**
     * Stores an implementation-defined representation of the states of the specified floating-point status flags
     * into the specified {@code fexcept_t} using C's {@code fegetexceptflag}.
     *
     * @param flagp   an {@code fexcept_t}, e.g. {@code arena.allocate(Fenv.fexcept_t())}.
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of {@link Macro}'s exception macros.
     * @return {@code 0} if the representation was stored; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code flagp} is {@link MemorySegment#NULL}, read-only, or smaller than
     *                                       an {@code fexcept_t}, or {@code excepts} has a bit not in
     *                                       {@code FE_ALL_EXCEPT}, where known.
     * @throws UnsupportedOperationException if the size of {@code fexcept_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fegetexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        requireWritable(flagp, fexcept_t(), "flagp");
        return _fegetexceptflag(flagp, requireExcepts(excepts));
    }

    private static int _feraiseexcept(final int excepts) throws Throwable {
        return (int) _F_feraiseexcept.HANDLE.invokeExact(excepts);
    }

    /**
     * Attempts to raise the specified floating-point exceptions using C's {@code feraiseexcept}.
     * <p>
     * Whether raising "overflow" or "underflow" also raises "inexact" is implementation-defined. Enabled traps are
     * honoured; none is enabled by default.
     *
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of {@link Macro}'s exception macros.
     * @return {@code 0} if {@code excepts} is {@code 0} or all the specified exceptions were raised; non-zero
     *         otherwise.
     * @throws IllegalArgumentException if {@code excepts} has a bit not in {@code FE_ALL_EXCEPT}, where known.
     * @throws Throwable                if the invocation fails.
     */
    public static int feraiseexcept(final int excepts) throws Throwable {
        return _feraiseexcept(requireExcepts(excepts));
    }

    private static int _fesetexcept(final int excepts) throws Throwable {
        return (int) _F_fesetexcept.HANDLE.invokeExact(excepts);
    }

    /**
     * Attempts to set the specified floating-point exception flags, without clearing any and without the other side
     * effects of raising them (e.g. traps), using C's {@code fesetexcept}. New in C23.
     *
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of {@link Macro}'s exception macros.
     * @return {@code 0} if {@code excepts} is {@code 0} or all the specified flags were set; non-zero otherwise.
     * @throws IllegalArgumentException if {@code excepts} has a bit not in {@code FE_ALL_EXCEPT}, where known.
     * @throws UnsatisfiedLinkError     if the C library lacks {@code fesetexcept} (musl, macOS).
     * @throws Throwable                if the invocation fails.
     */
    public static int fesetexcept(final int excepts) throws Throwable {
        return _fesetexcept(requireExcepts(excepts));
    }

    private static int _fesetexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        return (int) _F_fesetexceptflag.HANDLE.invokeExact(flagp, excepts);
    }

    /**
     * Sets the specified floating-point status flags to the states stored in the specified {@code fexcept_t}, without
     * raising them, using C's {@code fesetexceptflag}.
     *
     * @param flagp   an {@code fexcept_t} set by a previous {@link #fegetexceptflag(MemorySegment, int)
     *                fegetexceptflag} whose {@code excepts} included at least those of this call.
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of {@link Macro}'s exception macros.
     * @return {@code 0} if {@code excepts} is {@code 0} or all the specified flags were set; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code flagp} is {@link MemorySegment#NULL} or smaller than an
     *                                       {@code fexcept_t}, or {@code excepts} has a bit not in
     *                                       {@code FE_ALL_EXCEPT}, where known.
     * @throws UnsupportedOperationException if the size of {@code fexcept_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fesetexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        requireBytes(flagp, fexcept_t().byteSize(), "flagp");
        return _fesetexceptflag(flagp, requireExcepts(excepts));
    }

    private static int _fetestexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        return (int) _F_fetestexceptflag.HANDLE.invokeExact(flagp, excepts);
    }

    /**
     * Determines which of the specified floating-point exception flags are set in the specified {@code fexcept_t}
     * using C's {@code fetestexceptflag}. New in C23.
     *
     * @param flagp   an {@code fexcept_t} set by a previous {@link #fegetexceptflag(MemorySegment, int)
     *                fegetexceptflag} whose {@code excepts} included at least those of this call.
     * @param excepts the exceptions to test; a bitwise OR of {@link Macro}'s exception macros.
     * @return the bitwise OR of the exception macros in {@code excepts} whose flags are set in {@code flagp}.
     * @throws IllegalArgumentException      if {@code flagp} is {@link MemorySegment#NULL} or smaller than an
     *                                       {@code fexcept_t}, or {@code excepts} has a bit not in
     *                                       {@code FE_ALL_EXCEPT}, where known.
     * @throws UnsupportedOperationException if the size of {@code fexcept_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if the C library lacks {@code fetestexceptflag} (musl, macOS).
     * @throws Throwable                     if the invocation fails.
     */
    public static int fetestexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        requireBytes(flagp, fexcept_t().byteSize(), "flagp");
        return _fetestexceptflag(flagp, requireExcepts(excepts));
    }

    private static int _fetestexcept(final int excepts) throws Throwable {
        return (int) _F_fetestexcept.HANDLE.invokeExact(excepts);
    }

    /**
     * Determines which of the specified floating-point exception flags are currently set using C's
     * {@code fetestexcept}.
     * <p>
     * The flags are those of the calling thread, which Java's own floating-point arithmetic (and the JVM's) may have
     * set too; see {@link Fenv}.
     *
     * @param excepts the exceptions to test; a bitwise OR of {@link Macro}'s exception macros.
     * @return the bitwise OR of the exception macros in {@code excepts} whose flags are currently set.
     * @throws IllegalArgumentException if {@code excepts} has a bit not in {@code FE_ALL_EXCEPT}, where known.
     * @throws Throwable                if the invocation fails.
     */
    public static int fetestexcept(final int excepts) throws Throwable {
        return _fetestexcept(requireExcepts(excepts));
    }

    // -------------------------------------------------------------------------------------- rounding and control modes

    private static int _fegetmode(final MemorySegment modep) throws Throwable {
        return (int) _F_fegetmode.HANDLE.invokeExact(modep);
    }

    /**
     * Stores the current floating-point control modes into the specified {@code femode_t} using C's
     * {@code fegetmode}. New in C23.
     *
     * @param modep a {@code femode_t}, e.g. {@code arena.allocate(Fenv.femode_t())}.
     * @return {@code 0} if the modes were stored; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code modep} is {@link MemorySegment#NULL}, read-only, or smaller
     *                                       than a {@code femode_t}.
     * @throws UnsupportedOperationException if {@code femode_t} is not known, or not declared (musl, macOS), for the
     *                                       current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fegetmode(final MemorySegment modep) throws Throwable {
        return _fegetmode(requireWritable(modep, femode_t(), "modep"));
    }

    private static int _fegetround() throws Throwable {
        return (int) _F_fegetround.HANDLE.invokeExact();
    }

    /**
     * Returns the current rounding direction using C's {@code fegetround}.
     *
     * @return the value of the rounding direction macro of the current rounding direction, e.g.
     *         {@link Macro#FE_TONEAREST() FE_TONEAREST()}; or a negative value if not determinable.
     * @throws Throwable if the invocation fails.
     */
    public static int fegetround() throws Throwable {
        return _fegetround();
    }

    private static int _fesetmode(final MemorySegment modep) throws Throwable {
        return (int) _F_fesetmode.HANDLE.invokeExact(modep);
    }

    /**
     * Establishes the floating-point control modes represented by the specified {@code femode_t} using C's
     * {@code fesetmode}. New in C23.
     * <p>
     * <strong>This may change the rounding direction of Java's arithmetic on the calling thread</strong>; see
     * {@link Fenv}.
     *
     * @param modep a {@code femode_t} set by {@link #fegetmode(MemorySegment) fegetmode}; or
     *              {@link Macro#FE_DFL_MODE() FE_DFL_MODE()}.
     * @return {@code 0} if the modes were established; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code modep} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code femode_t} and not {@code FE_DFL_MODE}.
     * @throws UnsupportedOperationException if {@code femode_t} is not known, or not declared (musl, macOS), for the
     *                                       current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fesetmode(final MemorySegment modep) throws Throwable {
        final var layout = femode_t();
        if (!(modep != null && modep.isNative() && modep.address() == Macro.FE_DFL_MODE().address())) {
            requireBytes(modep, layout.byteSize(), "modep");
        }
        return _fesetmode(modep);
    }

    private static int _fesetround(final int rnd) throws Throwable {
        return (int) _F_fesetround.HANDLE.invokeExact(rnd);
    }

    /**
     * Establishes the specified rounding direction using C's {@code fesetround}.
     * <p>
     * <strong>This changes the rounding direction of Java's arithmetic on the calling thread</strong>, which Java
     * defines as round-to-nearest only; restore it before any Java floating-point arithmetic. See {@link Fenv}.
     *
     * @param rnd the rounding direction; one of {@link Macro}'s rounding direction macros, e.g.
     *            {@link Macro#FE_UPWARD() FE_UPWARD()}. If not equal to one, the rounding direction is not changed.
     * @return {@code 0} if, and only if, the rounding direction was set to {@code rnd}.
     * @throws Throwable if the invocation fails.
     */
    public static int fesetround(final int rnd) throws Throwable {
        return _fesetround(rnd);
    }

    // ----------------------------------------------------------------------------------------------------- environment

    private static int _fegetenv(final MemorySegment envp) throws Throwable {
        return (int) _F_fegetenv.HANDLE.invokeExact(envp);
    }

    /**
     * Stores the current floating-point environment into the specified {@code fenv_t} using C's {@code fegetenv}.
     *
     * @param envp an {@code fenv_t}, e.g. {@code arena.allocate(Fenv.fenv_t())}.
     * @return {@code 0} if the environment was stored; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code envp} is {@link MemorySegment#NULL}, read-only, or smaller than
     *                                       an {@code fenv_t}.
     * @throws UnsupportedOperationException if the size of {@code fenv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fegetenv(final MemorySegment envp) throws Throwable {
        return _fegetenv(requireWritable(envp, fenv_t(), "envp"));
    }

    private static int _feholdexcept(final MemorySegment envp) throws Throwable {
        return (int) _F_feholdexcept.HANDLE.invokeExact(envp);
    }

    /**
     * Saves the current floating-point environment into the specified {@code fenv_t}, clears the floating-point status
     * flags, and installs a non-stop mode (continue on floating-point exceptions) using C's {@code feholdexcept}.
     * <p>
     * Restore the saved environment with {@link #feupdateenv(MemorySegment) feupdateenv} or
     * {@link #fesetenv(MemorySegment) fesetenv}.
     *
     * @param envp an {@code fenv_t}, e.g. {@code arena.allocate(Fenv.fenv_t())}.
     * @return {@code 0} if, and only if, non-stop floating-point exception handling was installed.
     * @throws IllegalArgumentException      if {@code envp} is {@link MemorySegment#NULL}, read-only, or smaller than
     *                                       an {@code fenv_t}.
     * @throws UnsupportedOperationException if the size of {@code fenv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int feholdexcept(final MemorySegment envp) throws Throwable {
        return _feholdexcept(requireWritable(envp, fenv_t(), "envp"));
    }

    private static int _fesetenv(final MemorySegment envp) throws Throwable {
        return (int) _F_fesetenv.HANDLE.invokeExact(envp);
    }

    /**
     * Establishes the floating-point environment represented by the specified {@code fenv_t}, without raising the
     * exceptions of its status flags, using C's {@code fesetenv}.
     * <p>
     * <strong>This may change the rounding direction of Java's arithmetic on the calling thread, or enable
     * traps</strong>; pass only an environment stored on this platform by {@code fegetenv} or {@code feholdexcept}, or
     * {@code FE_DFL_ENV}. See {@link Fenv}.
     *
     * @param envp an {@code fenv_t} set by {@link #fegetenv(MemorySegment) fegetenv} or
     *             {@link #feholdexcept(MemorySegment) feholdexcept}; or {@link Macro#FE_DFL_ENV() FE_DFL_ENV()}.
     * @return {@code 0} if the environment was established; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code envp} is {@link MemorySegment#NULL}, or smaller than an
     *                                       {@code fenv_t} and not {@code FE_DFL_ENV}.
     * @throws UnsupportedOperationException if the size of {@code fenv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fesetenv(final MemorySegment envp) throws Throwable {
        return _fesetenv(requireEnv(envp));
    }

    private static int _feupdateenv(final MemorySegment envp) throws Throwable {
        return (int) _F_feupdateenv.HANDLE.invokeExact(envp);
    }

    /**
     * Saves the currently raised floating-point exceptions, establishes the floating-point environment represented by
     * the specified {@code fenv_t}, and then raises the saved exceptions, using C's {@code feupdateenv}.
     * <p>
     * See {@link #fesetenv(MemorySegment)} on the environment established.
     *
     * @param envp an {@code fenv_t} set by {@link #feholdexcept(MemorySegment) feholdexcept} or
     *             {@link #fegetenv(MemorySegment) fegetenv}; or {@link Macro#FE_DFL_ENV() FE_DFL_ENV()}.
     * @return {@code 0} if all the actions were carried out; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code envp} is {@link MemorySegment#NULL}, or smaller than an
     *                                       {@code fenv_t} and not {@code FE_DFL_ENV}.
     * @throws UnsupportedOperationException if the size of {@code fenv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int feupdateenv(final MemorySegment envp) throws Throwable {
        return _feupdateenv(requireEnv(envp));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private Fenv() {
        throw new AssertionError("instantiation is not allowed");
    }
}
