package com.github.jinahya.ffmc;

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
import com.github.jinahya.ffmc.fenv.macro._M_FE_DFL_ENV;
import com.github.jinahya.ffmc.fenv.macro._M_FE_DFL_MODE;
import com.github.jinahya.ffmc.fenv.macro._M_FE_UPWARD;
import com.github.jinahya.ffmc.fenv.macro._Values;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import com.github.jinahya.ffmc.fenv.type._T_fenv_t;
import com.github.jinahya.ffmc.fenv.type._T_fexcept_t;
import com.github.jinahya.ffmc.fenv.type._T_femode_t;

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
 *     final var env = arena.allocate(_T_fenv_t.layout());
 *     Fenv.fegetenv(env);
 *     try {
 *         Fenv.fesetround(_M_FE_UPWARD.value());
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
 * The macros' values and the sizes of the types are known per C library and architecture. The
 * functions new in C23 ({@code fesetexcept}, {@code fetestexceptflag}, {@code fegetmode}, {@code fesetmode}) are
 * missing from musl and macOS, where their invocations throw {@link UnsatisfiedLinkError}.
 * <p>
 * Not bound: {@code fe_dec_getround} and {@code fe_dec_setround}, of the decimal floating types; and the pragmas
 * {@code FENV_ACCESS}, {@code FENV_ROUND}, and {@code FENV_DEC_ROUND}, which are directives to a C compiler.
 *
 */
public final class Fenv {

    // -----------------------------------------------------------------------------------------------------------------

    // ----------------------------------------------------------------------------------------------------------- types

    // ---------------------------------------------------------------------------------------------------------- checks

    /**
     * Checks that the specified value is a subset of {@code FE_ALL_EXCEPT}, where known; C's behaviour is undefined
     * for other values.
     *
     * @param excepts the value to check.
     * @return the {@code excepts}.
     */
    private static int requireExcepts(final int excepts) {
        _Values.CURRENT.ifPresent(v -> {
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
        final var layout = _T_fenv_t.layout();
        if (envp != null && envp.isNative() && envp.address() == _M_FE_DFL_ENV.value().address()) {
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
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of the exception macros ({@code FE_INVALID}, ...), e.g.
     *                {@code FE_OVERFLOW() | FE_INEXACT()}.
     * @return {@code 0} if {@code excepts} is {@code 0} or all the specified exceptions were cleared; non-zero
     *         otherwise.
     * @throws IllegalArgumentException if {@code excepts} has a bit not in {@code *                                  FE_ALL_EXCEPT()}, where known; undefined behaviour in C.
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
     * @param flagp   an {@code fexcept_t}, e.g. {@code arena.allocate(_T_fexcept_t.layout())}.
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of the exception macros ({@code FE_INVALID}, ...).
     * @return {@code 0} if the representation was stored; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code flagp} is {@link MemorySegment#NULL}, read-only, or smaller than
     *                                       an {@code fexcept_t}, or {@code excepts} has a bit not in
     *                                       {@code FE_ALL_EXCEPT}, where known.
     * @throws UnsupportedOperationException if the size of {@code fexcept_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fegetexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        requireWritable(flagp, _T_fexcept_t.layout(), "flagp");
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
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of the exception macros ({@code FE_INVALID}, ...).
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
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of the exception macros ({@code FE_INVALID}, ...).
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
     * @param excepts the exceptions; {@code 0}, or a bitwise OR of the exception macros ({@code FE_INVALID}, ...).
     * @return {@code 0} if {@code excepts} is {@code 0} or all the specified flags were set; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code flagp} is {@link MemorySegment#NULL} or smaller than an
     *                                       {@code fexcept_t}, or {@code excepts} has a bit not in
     *                                       {@code FE_ALL_EXCEPT}, where known.
     * @throws UnsupportedOperationException if the size of {@code fexcept_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fesetexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        requireBytes(flagp, _T_fexcept_t.layout().byteSize(), "flagp");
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
     * @param excepts the exceptions to test; a bitwise OR of the exception macros ({@code FE_INVALID}, ...).
     * @return the bitwise OR of the exception macros in {@code excepts} whose flags are set in {@code flagp}.
     * @throws IllegalArgumentException      if {@code flagp} is {@link MemorySegment#NULL} or smaller than an
     *                                       {@code fexcept_t}, or {@code excepts} has a bit not in
     *                                       {@code FE_ALL_EXCEPT}, where known.
     * @throws UnsupportedOperationException if the size of {@code fexcept_t} is not known for the current platform.
     * @throws UnsatisfiedLinkError          if the C library lacks {@code fetestexceptflag} (musl, macOS).
     * @throws Throwable                     if the invocation fails.
     */
    public static int fetestexceptflag(final MemorySegment flagp, final int excepts) throws Throwable {
        requireBytes(flagp, _T_fexcept_t.layout().byteSize(), "flagp");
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
     * @param excepts the exceptions to test; a bitwise OR of the exception macros ({@code FE_INVALID}, ...).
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
     * @param modep a {@code femode_t}, e.g. {@code arena.allocate(_T_femode_t.layout())}.
     * @return {@code 0} if the modes were stored; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code modep} is {@link MemorySegment#NULL}, read-only, or smaller
     *                                       than a {@code femode_t}.
     * @throws UnsupportedOperationException if {@code femode_t} is not known, or not declared (musl, macOS), for the
     *                                       current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fegetmode(final MemorySegment modep) throws Throwable {
        return _fegetmode(requireWritable(modep, _T_femode_t.layout(), "modep"));
    }

    private static int _fegetround() throws Throwable {
        return (int) _F_fegetround.HANDLE.invokeExact();
    }

    /**
     * Returns the current rounding direction using C's {@code fegetround}.
     *
     * @return the value of the rounding direction macro of the current rounding direction, e.g.
     *         {@code FE_TONEAREST()}; or a negative value if not determinable.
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
     *              {@code FE_DFL_MODE()}.
     * @return {@code 0} if the modes were established; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code modep} is {@link MemorySegment#NULL}, or smaller than a
     *                                       {@code femode_t} and not {@code FE_DFL_MODE}.
     * @throws UnsupportedOperationException if {@code femode_t} is not known, or not declared (musl, macOS), for the
     *                                       current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fesetmode(final MemorySegment modep) throws Throwable {
        final var layout = _T_femode_t.layout();
        if (!(modep != null && modep.isNative() && modep.address() == _M_FE_DFL_MODE.value().address())) {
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
     * @param rnd the rounding direction; one of the rounding direction macros, e.g.
     *            {@code FE_UPWARD()}. If not equal to one, the rounding direction is not changed.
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
     * @param envp an {@code fenv_t}, e.g. {@code arena.allocate(_T_fenv_t.layout())}.
     * @return {@code 0} if the environment was stored; non-zero otherwise.
     * @throws IllegalArgumentException      if {@code envp} is {@link MemorySegment#NULL}, read-only, or smaller than
     *                                       an {@code fenv_t}.
     * @throws UnsupportedOperationException if the size of {@code fenv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int fegetenv(final MemorySegment envp) throws Throwable {
        return _fegetenv(requireWritable(envp, _T_fenv_t.layout(), "envp"));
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
     * @param envp an {@code fenv_t}, e.g. {@code arena.allocate(_T_fenv_t.layout())}.
     * @return {@code 0} if, and only if, non-stop floating-point exception handling was installed.
     * @throws IllegalArgumentException      if {@code envp} is {@link MemorySegment#NULL}, read-only, or smaller than
     *                                       an {@code fenv_t}.
     * @throws UnsupportedOperationException if the size of {@code fenv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static int feholdexcept(final MemorySegment envp) throws Throwable {
        return _feholdexcept(requireWritable(envp, _T_fenv_t.layout(), "envp"));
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
     *             {@link #feholdexcept(MemorySegment) feholdexcept}; or {@code FE_DFL_ENV()}.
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
     *             {@link #fegetenv(MemorySegment) fegetenv}; or {@code FE_DFL_ENV()}.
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
