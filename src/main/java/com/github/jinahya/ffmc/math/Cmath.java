package com.github.jinahya.ffmc.math;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.math.function._F_acos;
import com.github.jinahya.ffmc.math.function._F_acosf;
import com.github.jinahya.ffmc.math.function._F_acosh;
import com.github.jinahya.ffmc.math.function._F_acoshf;
import com.github.jinahya.ffmc.math.function._F_acospi;
import com.github.jinahya.ffmc.math.function._F_acospif;
import com.github.jinahya.ffmc.math.function._F_asin;
import com.github.jinahya.ffmc.math.function._F_asinf;
import com.github.jinahya.ffmc.math.function._F_asinh;
import com.github.jinahya.ffmc.math.function._F_asinhf;
import com.github.jinahya.ffmc.math.function._F_asinpi;
import com.github.jinahya.ffmc.math.function._F_asinpif;
import com.github.jinahya.ffmc.math.function._F_atan2;
import com.github.jinahya.ffmc.math.function._F_atan2f;
import com.github.jinahya.ffmc.math.function._F_atan2pi;
import com.github.jinahya.ffmc.math.function._F_atan2pif;
import com.github.jinahya.ffmc.math.function._F_atan;
import com.github.jinahya.ffmc.math.function._F_atanf;
import com.github.jinahya.ffmc.math.function._F_atanh;
import com.github.jinahya.ffmc.math.function._F_atanhf;
import com.github.jinahya.ffmc.math.function._F_atanpi;
import com.github.jinahya.ffmc.math.function._F_atanpif;
import com.github.jinahya.ffmc.math.function._F_canonicalize;
import com.github.jinahya.ffmc.math.function._F_canonicalizef;
import com.github.jinahya.ffmc.math.function._F_cbrt;
import com.github.jinahya.ffmc.math.function._F_cbrtf;
import com.github.jinahya.ffmc.math.function._F_ceil;
import com.github.jinahya.ffmc.math.function._F_ceilf;
import com.github.jinahya.ffmc.math.function._F_compoundn;
import com.github.jinahya.ffmc.math.function._F_compoundnf;
import com.github.jinahya.ffmc.math.function._F_copysign;
import com.github.jinahya.ffmc.math.function._F_copysignf;
import com.github.jinahya.ffmc.math.function._F_cos;
import com.github.jinahya.ffmc.math.function._F_cosf;
import com.github.jinahya.ffmc.math.function._F_cosh;
import com.github.jinahya.ffmc.math.function._F_coshf;
import com.github.jinahya.ffmc.math.function._F_cospi;
import com.github.jinahya.ffmc.math.function._F_cospif;
import com.github.jinahya.ffmc.math.function._F_erf;
import com.github.jinahya.ffmc.math.function._F_erfc;
import com.github.jinahya.ffmc.math.function._F_erfcf;
import com.github.jinahya.ffmc.math.function._F_erff;
import com.github.jinahya.ffmc.math.function._F_exp10;
import com.github.jinahya.ffmc.math.function._F_exp10f;
import com.github.jinahya.ffmc.math.function._F_exp10m1;
import com.github.jinahya.ffmc.math.function._F_exp10m1f;
import com.github.jinahya.ffmc.math.function._F_exp2;
import com.github.jinahya.ffmc.math.function._F_exp2f;
import com.github.jinahya.ffmc.math.function._F_exp2m1;
import com.github.jinahya.ffmc.math.function._F_exp2m1f;
import com.github.jinahya.ffmc.math.function._F_exp;
import com.github.jinahya.ffmc.math.function._F_expf;
import com.github.jinahya.ffmc.math.function._F_expm1;
import com.github.jinahya.ffmc.math.function._F_expm1f;
import com.github.jinahya.ffmc.math.function._F_fabs;
import com.github.jinahya.ffmc.math.function._F_fabsf;
import com.github.jinahya.ffmc.math.function._F_fadd;
import com.github.jinahya.ffmc.math.function._F_fdim;
import com.github.jinahya.ffmc.math.function._F_fdimf;
import com.github.jinahya.ffmc.math.function._F_fdiv;
import com.github.jinahya.ffmc.math.function._F_ffma;
import com.github.jinahya.ffmc.math.function._F_floor;
import com.github.jinahya.ffmc.math.function._F_floorf;
import com.github.jinahya.ffmc.math.function._F_fma;
import com.github.jinahya.ffmc.math.function._F_fmaf;
import com.github.jinahya.ffmc.math.function._F_fmax;
import com.github.jinahya.ffmc.math.function._F_fmaxf;
import com.github.jinahya.ffmc.math.function._F_fmaximum;
import com.github.jinahya.ffmc.math.function._F_fmaximum_mag;
import com.github.jinahya.ffmc.math.function._F_fmaximum_mag_num;
import com.github.jinahya.ffmc.math.function._F_fmaximum_mag_numf;
import com.github.jinahya.ffmc.math.function._F_fmaximum_magf;
import com.github.jinahya.ffmc.math.function._F_fmaximum_num;
import com.github.jinahya.ffmc.math.function._F_fmaximum_numf;
import com.github.jinahya.ffmc.math.function._F_fmaximumf;
import com.github.jinahya.ffmc.math.function._F_fmin;
import com.github.jinahya.ffmc.math.function._F_fminf;
import com.github.jinahya.ffmc.math.function._F_fminimum;
import com.github.jinahya.ffmc.math.function._F_fminimum_mag;
import com.github.jinahya.ffmc.math.function._F_fminimum_mag_num;
import com.github.jinahya.ffmc.math.function._F_fminimum_mag_numf;
import com.github.jinahya.ffmc.math.function._F_fminimum_magf;
import com.github.jinahya.ffmc.math.function._F_fminimum_num;
import com.github.jinahya.ffmc.math.function._F_fminimum_numf;
import com.github.jinahya.ffmc.math.function._F_fminimumf;
import com.github.jinahya.ffmc.math.function._F_fmod;
import com.github.jinahya.ffmc.math.function._F_fmodf;
import com.github.jinahya.ffmc.math.function._F_fmul;
import com.github.jinahya.ffmc.math.function._F_frexp;
import com.github.jinahya.ffmc.math.function._F_frexpf;
import com.github.jinahya.ffmc.math.function._F_fromfp;
import com.github.jinahya.ffmc.math.function._F_fromfpf;
import com.github.jinahya.ffmc.math.function._F_fromfpx;
import com.github.jinahya.ffmc.math.function._F_fromfpxf;
import com.github.jinahya.ffmc.math.function._F_fsqrt;
import com.github.jinahya.ffmc.math.function._F_fsub;
import com.github.jinahya.ffmc.math.function._F_getpayload;
import com.github.jinahya.ffmc.math.function._F_getpayloadf;
import com.github.jinahya.ffmc.math.function._F_hypot;
import com.github.jinahya.ffmc.math.function._F_hypotf;
import com.github.jinahya.ffmc.math.function._F_ilogb;
import com.github.jinahya.ffmc.math.function._F_ilogbf;
import com.github.jinahya.ffmc.math.function._F_ldexp;
import com.github.jinahya.ffmc.math.function._F_ldexpf;
import com.github.jinahya.ffmc.math.function._F_lgamma;
import com.github.jinahya.ffmc.math.function._F_lgammaf;
import com.github.jinahya.ffmc.math.function._F_llogb;
import com.github.jinahya.ffmc.math.function._F_llogbf;
import com.github.jinahya.ffmc.math.function._F_llrint;
import com.github.jinahya.ffmc.math.function._F_llrintf;
import com.github.jinahya.ffmc.math.function._F_llround;
import com.github.jinahya.ffmc.math.function._F_llroundf;
import com.github.jinahya.ffmc.math.function._F_log10;
import com.github.jinahya.ffmc.math.function._F_log10f;
import com.github.jinahya.ffmc.math.function._F_log10p1;
import com.github.jinahya.ffmc.math.function._F_log10p1f;
import com.github.jinahya.ffmc.math.function._F_log1p;
import com.github.jinahya.ffmc.math.function._F_log1pf;
import com.github.jinahya.ffmc.math.function._F_log2;
import com.github.jinahya.ffmc.math.function._F_log2f;
import com.github.jinahya.ffmc.math.function._F_log2p1;
import com.github.jinahya.ffmc.math.function._F_log2p1f;
import com.github.jinahya.ffmc.math.function._F_log;
import com.github.jinahya.ffmc.math.function._F_logb;
import com.github.jinahya.ffmc.math.function._F_logbf;
import com.github.jinahya.ffmc.math.function._F_logf;
import com.github.jinahya.ffmc.math.function._F_logp1;
import com.github.jinahya.ffmc.math.function._F_logp1f;
import com.github.jinahya.ffmc.math.function._F_lrint;
import com.github.jinahya.ffmc.math.function._F_lrintf;
import com.github.jinahya.ffmc.math.function._F_lround;
import com.github.jinahya.ffmc.math.function._F_lroundf;
import com.github.jinahya.ffmc.math.function._F_modf;
import com.github.jinahya.ffmc.math.function._F_modff;
import com.github.jinahya.ffmc.math.function._F_nan;
import com.github.jinahya.ffmc.math.function._F_nanf;
import com.github.jinahya.ffmc.math.function._F_nearbyint;
import com.github.jinahya.ffmc.math.function._F_nearbyintf;
import com.github.jinahya.ffmc.math.function._F_nextafter;
import com.github.jinahya.ffmc.math.function._F_nextafterf;
import com.github.jinahya.ffmc.math.function._F_nextdown;
import com.github.jinahya.ffmc.math.function._F_nextdownf;
import com.github.jinahya.ffmc.math.function._F_nextup;
import com.github.jinahya.ffmc.math.function._F_nextupf;
import com.github.jinahya.ffmc.math.function._F_pow;
import com.github.jinahya.ffmc.math.function._F_powf;
import com.github.jinahya.ffmc.math.function._F_pown;
import com.github.jinahya.ffmc.math.function._F_pownf;
import com.github.jinahya.ffmc.math.function._F_powr;
import com.github.jinahya.ffmc.math.function._F_powrf;
import com.github.jinahya.ffmc.math.function._F_remainder;
import com.github.jinahya.ffmc.math.function._F_remainderf;
import com.github.jinahya.ffmc.math.function._F_remquo;
import com.github.jinahya.ffmc.math.function._F_remquof;
import com.github.jinahya.ffmc.math.function._F_rint;
import com.github.jinahya.ffmc.math.function._F_rintf;
import com.github.jinahya.ffmc.math.function._F_rootn;
import com.github.jinahya.ffmc.math.function._F_rootnf;
import com.github.jinahya.ffmc.math.function._F_round;
import com.github.jinahya.ffmc.math.function._F_roundeven;
import com.github.jinahya.ffmc.math.function._F_roundevenf;
import com.github.jinahya.ffmc.math.function._F_roundf;
import com.github.jinahya.ffmc.math.function._F_rsqrt;
import com.github.jinahya.ffmc.math.function._F_rsqrtf;
import com.github.jinahya.ffmc.math.function._F_scalbln;
import com.github.jinahya.ffmc.math.function._F_scalblnf;
import com.github.jinahya.ffmc.math.function._F_scalbn;
import com.github.jinahya.ffmc.math.function._F_scalbnf;
import com.github.jinahya.ffmc.math.function._F_setpayload;
import com.github.jinahya.ffmc.math.function._F_setpayloadf;
import com.github.jinahya.ffmc.math.function._F_setpayloadsig;
import com.github.jinahya.ffmc.math.function._F_setpayloadsigf;
import com.github.jinahya.ffmc.math.function._F_sin;
import com.github.jinahya.ffmc.math.function._F_sinf;
import com.github.jinahya.ffmc.math.function._F_sinh;
import com.github.jinahya.ffmc.math.function._F_sinhf;
import com.github.jinahya.ffmc.math.function._F_sinpi;
import com.github.jinahya.ffmc.math.function._F_sinpif;
import com.github.jinahya.ffmc.math.function._F_sqrt;
import com.github.jinahya.ffmc.math.function._F_sqrtf;
import com.github.jinahya.ffmc.math.function._F_tan;
import com.github.jinahya.ffmc.math.function._F_tanf;
import com.github.jinahya.ffmc.math.function._F_tanh;
import com.github.jinahya.ffmc.math.function._F_tanhf;
import com.github.jinahya.ffmc.math.function._F_tanpi;
import com.github.jinahya.ffmc.math.function._F_tanpif;
import com.github.jinahya.ffmc.math.function._F_tgamma;
import com.github.jinahya.ffmc.math.function._F_tgammaf;
import com.github.jinahya.ffmc.math.function._F_totalorder;
import com.github.jinahya.ffmc.math.function._F_totalorderf;
import com.github.jinahya.ffmc.math.function._F_totalordermag;
import com.github.jinahya.ffmc.math.function._F_totalordermagf;
import com.github.jinahya.ffmc.math.function._F_trunc;
import com.github.jinahya.ffmc.math.function._F_truncf;
import com.github.jinahya.ffmc.math.function._F_ufromfp;
import com.github.jinahya.ffmc.math.function._F_ufromfpf;
import com.github.jinahya.ffmc.math.function._F_ufromfpx;
import com.github.jinahya.ffmc.math.function._F_ufromfpxf;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Objects;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireString;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Functions from {@code <math.h>}.
 * <p>
 * Named after C++'s {@code <cmath>}, as {@code Math} would shadow {@link java.lang.Math}.
 * <p>
 * The functions of C23 (N3220) &sect;7.12.4 to &sect;7.12.14, in their {@code double} and {@code float} variants (e.g.
 * {@code sqrt} and {@code sqrtf}), and the total order and payload functions of its Annex F (F.10.12, F.10.13), are
 * bound; grouped, and named, as in the standard. Many of them are new in C23, and missing from macOS's and musl's C
 * libraries and from older glibc; such a function throws an {@link UnsatisfiedLinkError} on each invocation.
 *
 * <h2>Errors</h2>
 * A domain, pole, or range error (C23 &sect;7.12.1) sets {@code errno} to {@code EDOM} or {@code ERANGE}, or raises a
 * floating-point exception ("invalid", "divide-by-zero", "overflow", "underflow"), or both, as
 * {@code math_errhandling} says; it is {@code MATH_ERRNO | MATH_ERREXCEPT} on glibc, and {@code MATH_ERREXCEPT} on musl
 * and macOS. Neither is captured here; the bindings only return what C returns (e.g. a NaN on a domain error, or
 * {@code HUGE_VAL}, which is an infinity, on an overflow).
 *
 * <h2>Not bound</h2>
 * <ul>
 *   <li>The {@code long double} variants ({@code sqrtl}, {@code fsqrtl}, {@code daddl}, ...), and
 *       {@code nexttoward}, which takes a {@code long double}; the FFM API has no layout for {@code long double}.</li>
 *   <li>The decimal floating variants ({@code sqrtd64}, ...), and the decimal-only functions of &sect;7.12.15
 *       (quantum) and &sect;7.12.16 (re-encoding).</li>
 *   <li>The macros, which have no symbol: the classification macros (&sect;7.12.3), and the comparison macros
 *       (&sect;7.12.17). Their Java equivalents:
 *     <ul>
 *       <li>{@code isnan}, {@code isinf}, {@code isfinite}: {@link Double#isNaN(double)},
 *           {@link Double#isInfinite(double)}, {@link Double#isFinite(double)}, and their {@link Float}
 *           counterparts;</li>
 *       <li>{@code signbit(x)}: {@code Double.doubleToRawLongBits(x) < 0}; {@link Math#copySign(double, double)};</li>
 *       <li>{@code iszero(x)}: {@code x == 0}; {@code isnormal(x)}: {@code Math.abs(x) >= Double.MIN_NORMAL} for a
 *           finite {@code x}; {@code issubnormal(x)}: {@code x != 0 && Math.abs(x) < Double.MIN_NORMAL};
 *           {@code fpclassify}: these together; see also {@link Math#getExponent(double)};</li>
 *       <li>{@code isgreater}, {@code isgreaterequal}, {@code isless}, {@code islessequal}: Java's relational
 *           operators, which are false for a NaN operand; {@code islessgreater(x, y)}: {@code x < y || x > y};
 *           {@code isunordered(x, y)}: {@code Double.isNaN(x) || Double.isNaN(y)}; {@code iseqsig(x, y)}:
 *           {@code x == y}, without its "invalid" exception;</li>
 *       <li>{@code issignaling}, {@code iscanonical}: none; Java does not tell signaling NaNs from quiet ones.</li>
 *     </ul>
 *   </li>
 *   <li>The other macros: {@code HUGE_VAL}, {@code INFINITY}, {@code NAN} ({@link Double#POSITIVE_INFINITY},
 *       {@link Float#NaN}, ...), {@code FP_ILOGB0}, {@code FP_ILOGBNAN}, {@code FP_LLOGB0}, {@code FP_LLOGBNAN}
 *       (which vary by architecture as well as by C library), {@code math_errhandling}, and the {@code FP_FAST_*}
 *       macros. The math rounding direction macros, for {@code fromfp} and its relatives, are in {@link Macro}.</li>
 * </ul>
 */
public final class Cmath {

    /**
     * Macros from {@code <math.h>}.
     */
    public static final class Macro {

        /**
         * Values of {@code <math.h>}, per C library known; see {@link Libc}.
         * <p>
         * The values were taken by compiling against each library's {@code <math.h>}, with {@code -std=c2x}: glibc 2.41
         * (Debian, aarch64), musl 1.2.6 (Alpine), and macOS 27 (libSystem, arm64). musl and macOS define neither the
         * math rounding direction macros nor the functions taking them.
         */
        private enum Values {

            GLIBC(new int[] {0, 1, 2, 3, 4}),

            MUSL(null),

            DARWIN(null);

            Values(final int[] fpInt) {
                this.fpInt = fpInt;
            }

            /**
             * {@code FP_INT_UPWARD}, {@code FP_INT_DOWNWARD}, {@code FP_INT_TOWARDZERO},
             * {@code FP_INT_TONEARESTFROMZERO}, and {@code FP_INT_TONEAREST}; {@code null} if not defined.
             */
            private final int[] fpInt;
        }

        private static int fpInt(final String name, final int index) {
            final var libc = Libc.require(name);
            final var values = Values.valueOf(libc.name()).fpInt;
            if (values == null) {
                throw new UnsupportedOperationException(name + " is not defined on " + libc);
            }
            return values[index];
        }

        /**
         * Returns the value of {@code FP_INT_UPWARD}; the rounding direction of {@code ceil}, for {@code fromfp} and
         * its relatives.
         *
         * @return the value of {@code FP_INT_UPWARD}; {@code 0} on glibc.
         * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
         *                                       macOS).
         */
        public static int FP_INT_UPWARD() {
            return fpInt("FP_INT_UPWARD", 0);
        }

        /**
         * Returns the value of {@code FP_INT_DOWNWARD}; the rounding direction of {@code floor}, for {@code fromfp} and
         * its relatives.
         *
         * @return the value of {@code FP_INT_DOWNWARD}; {@code 1} on glibc.
         * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
         *                                       macOS).
         */
        public static int FP_INT_DOWNWARD() {
            return fpInt("FP_INT_DOWNWARD", 1);
        }

        /**
         * Returns the value of {@code FP_INT_TOWARDZERO}; the rounding direction of {@code trunc}, for {@code fromfp}
         * and its relatives.
         *
         * @return the value of {@code FP_INT_TOWARDZERO}; {@code 2} on glibc.
         * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
         *                                       macOS).
         */
        public static int FP_INT_TOWARDZERO() {
            return fpInt("FP_INT_TOWARDZERO", 2);
        }

        /**
         * Returns the value of {@code FP_INT_TONEARESTFROMZERO}; the rounding direction of {@code round}, for
         * {@code fromfp} and its relatives.
         *
         * @return the value of {@code FP_INT_TONEARESTFROMZERO}; {@code 3} on glibc.
         * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
         *                                       macOS).
         */
        public static int FP_INT_TONEARESTFROMZERO() {
            return fpInt("FP_INT_TONEARESTFROMZERO", 3);
        }

        /**
         * Returns the value of {@code FP_INT_TONEAREST}; the rounding direction of {@code roundeven}, for
         * {@code fromfp} and its relatives.
         *
         * @return the value of {@code FP_INT_TONEAREST}; {@code 4} on glibc.
         * @throws UnsupportedOperationException if not defined, or not known, on the current platform (e.g. musl and
         *                                       macOS).
         */
        public static int FP_INT_TONEAREST() {
            return fpInt("FP_INT_TONEAREST", 4);
        }

        private Macro() {
            throw new AssertionError("instantiation is not allowed");
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Checks that the specified segment can hold an object of the specified layout: not {@link MemorySegment#NULL},
     * large enough, and aligned.
     *
     * @param segment the segment to check.
     * @param layout  the layout of the object.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     * @throws NullPointerException     if {@code segment} is {@code null}.
     * @throws IllegalArgumentException if {@code segment} is {@link MemorySegment#NULL}, smaller than {@code layout},
     *                                  or not aligned to {@code layout}.
     */
    private static MemorySegment requireObject(final MemorySegment segment, final ValueLayout layout,
                                               final String name) {
        requireBytes(segment, layout.byteSize(), name);
        if (segment.address() % layout.byteAlignment() != 0L) {
            throw new IllegalArgumentException(
                    name + "(" + segment + ") is not aligned to " + layout.byteAlignment() + " bytes");
        }
        return segment;
    }

    /**
     * Checks, as {@link #requireObject(MemorySegment, ValueLayout, String)} does, an object which C writes; which also
     * must not be {@linkplain MemorySegment#isReadOnly() read-only}.
     *
     * @param segment the segment to check.
     * @param layout  the layout of the object.
     * @param name    the name of the parameter, for messages.
     * @return the {@code segment}.
     * @throws NullPointerException     if {@code segment} is {@code null}.
     * @throws IllegalArgumentException if {@code segment} is {@link MemorySegment#NULL}, smaller than {@code layout},
     *                                  not aligned to {@code layout}, or read-only.
     */
    private static MemorySegment requireWritableObject(final MemorySegment segment, final ValueLayout layout,
                                                       final String name) {
        if (requireObject(segment, layout, name).isReadOnly()) {
            throw new IllegalArgumentException(name + " is read-only");
        }
        return segment;
    }

    /**
     * Checks that the specified value is in the range of C's {@code unsigned int}, and returns its 32 bits.
     *
     * @param value the value to check.
     * @param name  the name of the parameter, for messages.
     * @return the low 32 bits of {@code value}.
     * @throws IllegalArgumentException if {@code value} is negative, or greater than {@code 4294967295}.
     */
    private static int requireUnsignedInt(final long value, final String name) {
        if (value < 0L || value > 0xFFFFFFFFL) {
            throw new IllegalArgumentException(name + "(" + value + ") is not in the range of unsigned int");
        }
        return (int) value; // the same 32 bits
    }

    // ---------------------------------------------------------------------------------- 7.12.4 Trigonometric functions

    private static double _acos(final double x) throws Throwable {
        final double result = (double) _F_acos.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc cosine of {@code x} using C's {@code acos} (C23 &sect;7.12.4.1).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1].
     *
     * @param x the argument.
     * @return arccos {@code x}, in the interval [0, &pi;] radians.
     * @throws Throwable if the invocation fails.
     */
    public static double acos(final double x) throws Throwable {
        return _acos(x);
    }

    private static float _acosf(final float x) throws Throwable {
        final float result = (float) _F_acosf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc cosine of {@code x} using C's {@code acosf} (C23 &sect;7.12.4.1).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1].
     *
     * @param x the argument.
     * @return arccos {@code x}, in the interval [0, &pi;] radians.
     * @throws Throwable if the invocation fails.
     */
    public static float acosf(final float x) throws Throwable {
        return _acosf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _asin(final double x) throws Throwable {
        final double result = (double) _F_asin.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc sine of {@code x} using C's {@code asin} (C23 &sect;7.12.4.2).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1]. A range error occurs if nonzero {@code x} is
     * too close to zero.
     *
     * @param x the argument.
     * @return arcsin {@code x}, in the interval [-&pi;/2, +&pi;/2] radians.
     * @throws Throwable if the invocation fails.
     */
    public static double asin(final double x) throws Throwable {
        return _asin(x);
    }

    private static float _asinf(final float x) throws Throwable {
        final float result = (float) _F_asinf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc sine of {@code x} using C's {@code asinf} (C23 &sect;7.12.4.2).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1]. A range error occurs if nonzero {@code x} is
     * too close to zero.
     *
     * @param x the argument.
     * @return arcsin {@code x}, in the interval [-&pi;/2, +&pi;/2] radians.
     * @throws Throwable if the invocation fails.
     */
    public static float asinf(final float x) throws Throwable {
        return _asinf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _atan(final double x) throws Throwable {
        final double result = (double) _F_atan.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc tangent of {@code x} using C's {@code atan} (C23 &sect;7.12.4.3).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return arctan {@code x}, in the interval [-&pi;/2, +&pi;/2] radians.
     * @throws Throwable if the invocation fails.
     */
    public static double atan(final double x) throws Throwable {
        return _atan(x);
    }

    private static float _atanf(final float x) throws Throwable {
        final float result = (float) _F_atanf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc tangent of {@code x} using C's {@code atanf} (C23 &sect;7.12.4.3).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return arctan {@code x}, in the interval [-&pi;/2, +&pi;/2] radians.
     * @throws Throwable if the invocation fails.
     */
    public static float atanf(final float x) throws Throwable {
        return _atanf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _atan2(final double y, final double x) throws Throwable {
        final double result = (double) _F_atan2.HANDLE.invokeExact(y, x);
        return result;
    }

    /**
     * Computes the arc tangent of {@code y/x}, using the signs of both arguments to determine the quadrant of the
     * result, using C's {@code atan2} (C23 &sect;7.12.4.4).
     * <p>
     * A domain error may occur if both arguments are zero. A range error occurs if {@code x} is positive and nonzero
     * {@code y/x} is too close to zero.
     *
     * @param y the numerator.
     * @param x the denominator.
     * @return arctan({@code y/x}), in the interval [-&pi;, +&pi;] radians.
     * @throws Throwable if the invocation fails.
     */
    public static double atan2(final double y, final double x) throws Throwable {
        return _atan2(y, x);
    }

    private static float _atan2f(final float y, final float x) throws Throwable {
        final float result = (float) _F_atan2f.HANDLE.invokeExact(y, x);
        return result;
    }

    /**
     * Computes the arc tangent of {@code y/x}, using the signs of both arguments to determine the quadrant of the
     * result, using C's {@code atan2f} (C23 &sect;7.12.4.4).
     * <p>
     * A domain error may occur if both arguments are zero. A range error occurs if {@code x} is positive and nonzero
     * {@code y/x} is too close to zero.
     *
     * @param y the numerator.
     * @param x the denominator.
     * @return arctan({@code y/x}), in the interval [-&pi;, +&pi;] radians.
     * @throws Throwable if the invocation fails.
     */
    public static float atan2f(final float y, final float x) throws Throwable {
        return _atan2f(y, x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _cos(final double x) throws Throwable {
        final double result = (double) _F_cos.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the cosine of {@code x} using C's {@code cos} (C23 &sect;7.12.4.5).
     *
     * @param x the angle, in radians.
     * @return cos {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double cos(final double x) throws Throwable {
        return _cos(x);
    }

    private static float _cosf(final float x) throws Throwable {
        final float result = (float) _F_cosf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the cosine of {@code x} using C's {@code cosf} (C23 &sect;7.12.4.5).
     *
     * @param x the angle, in radians.
     * @return cos {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float cosf(final float x) throws Throwable {
        return _cosf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _sin(final double x) throws Throwable {
        final double result = (double) _F_sin.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the sine of {@code x} using C's {@code sin} (C23 &sect;7.12.4.6).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the angle, in radians.
     * @return sin {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double sin(final double x) throws Throwable {
        return _sin(x);
    }

    private static float _sinf(final float x) throws Throwable {
        final float result = (float) _F_sinf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the sine of {@code x} using C's {@code sinf} (C23 &sect;7.12.4.6).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the angle, in radians.
     * @return sin {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float sinf(final float x) throws Throwable {
        return _sinf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _tan(final double x) throws Throwable {
        final double result = (double) _F_tan.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the tangent of {@code x} using C's {@code tan} (C23 &sect;7.12.4.7).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the angle, in radians.
     * @return tan {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double tan(final double x) throws Throwable {
        return _tan(x);
    }

    private static float _tanf(final float x) throws Throwable {
        final float result = (float) _F_tanf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the tangent of {@code x} using C's {@code tanf} (C23 &sect;7.12.4.7).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the angle, in radians.
     * @return tan {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float tanf(final float x) throws Throwable {
        return _tanf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _acospi(final double x) throws Throwable {
        final double result = (double) _F_acospi.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc cosine of {@code x}, divided by &pi; (in half-revolutions), using C's
     * {@code acospi} (C23 &sect;7.12.4.8).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1].
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return arccos({@code x})/&pi;, in the interval [0, 1].
     * @throws Throwable if the invocation fails.
     */
    public static double acospi(final double x) throws Throwable {
        return _acospi(x);
    }

    private static float _acospif(final float x) throws Throwable {
        final float result = (float) _F_acospif.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc cosine of {@code x}, divided by &pi; (in half-revolutions), using C's
     * {@code acospif} (C23 &sect;7.12.4.8).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1].
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return arccos({@code x})/&pi;, in the interval [0, 1].
     * @throws Throwable if the invocation fails.
     */
    public static float acospif(final float x) throws Throwable {
        return _acospif(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _asinpi(final double x) throws Throwable {
        final double result = (double) _F_asinpi.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc sine of {@code x}, divided by &pi; (in half-revolutions), using C's
     * {@code asinpi} (C23 &sect;7.12.4.9).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1]. A range error occurs if nonzero {@code x} is
     * too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return arcsin({@code x})/&pi;, in the interval [-1/2, +1/2].
     * @throws Throwable if the invocation fails.
     */
    public static double asinpi(final double x) throws Throwable {
        return _asinpi(x);
    }

    private static float _asinpif(final float x) throws Throwable {
        final float result = (float) _F_asinpif.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc sine of {@code x}, divided by &pi; (in half-revolutions), using C's
     * {@code asinpif} (C23 &sect;7.12.4.9).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1]. A range error occurs if nonzero {@code x} is
     * too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return arcsin({@code x})/&pi;, in the interval [-1/2, +1/2].
     * @throws Throwable if the invocation fails.
     */
    public static float asinpif(final float x) throws Throwable {
        return _asinpif(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _atanpi(final double x) throws Throwable {
        final double result = (double) _F_atanpi.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc tangent of {@code x}, divided by &pi; (in half-revolutions), using C's
     * {@code atanpi} (C23 &sect;7.12.4.10).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return arctan({@code x})/&pi;, in the interval [-1/2, +1/2].
     * @throws Throwable if the invocation fails.
     */
    public static double atanpi(final double x) throws Throwable {
        return _atanpi(x);
    }

    private static float _atanpif(final float x) throws Throwable {
        final float result = (float) _F_atanpif.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the principal value of the arc tangent of {@code x}, divided by &pi; (in half-revolutions), using C's
     * {@code atanpif} (C23 &sect;7.12.4.10).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return arctan({@code x})/&pi;, in the interval [-1/2, +1/2].
     * @throws Throwable if the invocation fails.
     */
    public static float atanpif(final float x) throws Throwable {
        return _atanpif(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _atan2pi(final double y, final double x) throws Throwable {
        final double result = (double) _F_atan2pi.HANDLE.invokeExact(y, x);
        return result;
    }

    /**
     * Computes the angle, in half-revolutions, subtended at the origin by the point ({@code x}, {@code y}) and the
     * positive x-axis; arctan({@code y/x})/&pi;, using C's {@code atan2pi} (C23 &sect;7.12.4.11).
     * <p>
     * A domain error may occur if both arguments are zero. A range error occurs if {@code x} is positive and nonzero
     * {@code y/x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param y the y coordinate.
     * @param x the x coordinate.
     * @return the angle, in the interval [-1, +1].
     * @throws Throwable if the invocation fails.
     */
    public static double atan2pi(final double y, final double x) throws Throwable {
        return _atan2pi(y, x);
    }

    private static float _atan2pif(final float y, final float x) throws Throwable {
        final float result = (float) _F_atan2pif.HANDLE.invokeExact(y, x);
        return result;
    }

    /**
     * Computes the angle, in half-revolutions, subtended at the origin by the point ({@code x}, {@code y}) and the
     * positive x-axis; arctan({@code y/x})/&pi;, using C's {@code atan2pif} (C23 &sect;7.12.4.11).
     * <p>
     * A domain error may occur if both arguments are zero. A range error occurs if {@code x} is positive and nonzero
     * {@code y/x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param y the y coordinate.
     * @param x the x coordinate.
     * @return the angle, in the interval [-1, +1].
     * @throws Throwable if the invocation fails.
     */
    public static float atan2pif(final float y, final float x) throws Throwable {
        return _atan2pif(y, x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _cospi(final double x) throws Throwable {
        final double result = (double) _F_cospi.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the cosine of &pi; &times; {@code x} using C's {@code cospi} (C23 &sect;7.12.4.12).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the angle, in half-revolutions.
     * @return cos(&pi; &times; {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double cospi(final double x) throws Throwable {
        return _cospi(x);
    }

    private static float _cospif(final float x) throws Throwable {
        final float result = (float) _F_cospif.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the cosine of &pi; &times; {@code x} using C's {@code cospif} (C23 &sect;7.12.4.12).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the angle, in half-revolutions.
     * @return cos(&pi; &times; {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float cospif(final float x) throws Throwable {
        return _cospif(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _sinpi(final double x) throws Throwable {
        final double result = (double) _F_sinpi.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the sine of &pi; &times; {@code x} using C's {@code sinpi} (C23 &sect;7.12.4.13).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the angle, in half-revolutions.
     * @return sin(&pi; &times; {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double sinpi(final double x) throws Throwable {
        return _sinpi(x);
    }

    private static float _sinpif(final float x) throws Throwable {
        final float result = (float) _F_sinpif.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the sine of &pi; &times; {@code x} using C's {@code sinpif} (C23 &sect;7.12.4.13).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the angle, in half-revolutions.
     * @return sin(&pi; &times; {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float sinpif(final float x) throws Throwable {
        return _sinpif(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _tanpi(final double x) throws Throwable {
        final double result = (double) _F_tanpi.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the tangent of &pi; &times; {@code x} using C's {@code tanpi} (C23 &sect;7.12.4.14).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero. A pole error may occur if |{@code x}| is (n +
     * 0.5) for integer n.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the angle, in half-revolutions.
     * @return tan(&pi; &times; {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double tanpi(final double x) throws Throwable {
        return _tanpi(x);
    }

    private static float _tanpif(final float x) throws Throwable {
        final float result = (float) _F_tanpif.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the tangent of &pi; &times; {@code x} using C's {@code tanpif} (C23 &sect;7.12.4.14).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero. A pole error may occur if |{@code x}| is (n +
     * 0.5) for integer n.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the angle, in half-revolutions.
     * @return tan(&pi; &times; {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float tanpif(final float x) throws Throwable {
        return _tanpif(x);
    }

    // ------------------------------------------------------------------------------------- 7.12.5 Hyperbolic functions

    private static double _acosh(final double x) throws Throwable {
        final double result = (double) _F_acosh.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the (nonnegative) arc hyperbolic cosine of {@code x} using C's {@code acosh} (C23 &sect;7.12.5.1).
     * <p>
     * A domain error occurs for arguments less than 1.
     *
     * @param x the argument.
     * @return arcosh {@code x}, in the interval [0, +&infin;].
     * @throws Throwable if the invocation fails.
     */
    public static double acosh(final double x) throws Throwable {
        return _acosh(x);
    }

    private static float _acoshf(final float x) throws Throwable {
        final float result = (float) _F_acoshf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the (nonnegative) arc hyperbolic cosine of {@code x} using C's {@code acoshf} (C23 &sect;7.12.5.1).
     * <p>
     * A domain error occurs for arguments less than 1.
     *
     * @param x the argument.
     * @return arcosh {@code x}, in the interval [0, +&infin;].
     * @throws Throwable if the invocation fails.
     */
    public static float acoshf(final float x) throws Throwable {
        return _acoshf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _asinh(final double x) throws Throwable {
        final double result = (double) _F_asinh.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the arc hyperbolic sine of {@code x} using C's {@code asinh} (C23 &sect;7.12.5.2).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return arsinh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double asinh(final double x) throws Throwable {
        return _asinh(x);
    }

    private static float _asinhf(final float x) throws Throwable {
        final float result = (float) _F_asinhf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the arc hyperbolic sine of {@code x} using C's {@code asinhf} (C23 &sect;7.12.5.2).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return arsinh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float asinhf(final float x) throws Throwable {
        return _asinhf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _atanh(final double x) throws Throwable {
        final double result = (double) _F_atanh.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the arc hyperbolic tangent of {@code x} using C's {@code atanh} (C23 &sect;7.12.5.3).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1]. A pole error may occur if the argument equals
     * -1 or +1. A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return artanh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double atanh(final double x) throws Throwable {
        return _atanh(x);
    }

    private static float _atanhf(final float x) throws Throwable {
        final float result = (float) _F_atanhf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the arc hyperbolic tangent of {@code x} using C's {@code atanhf} (C23 &sect;7.12.5.3).
     * <p>
     * A domain error occurs for arguments not in the interval [-1, +1]. A pole error may occur if the argument equals
     * -1 or +1. A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return artanh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float atanhf(final float x) throws Throwable {
        return _atanhf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _cosh(final double x) throws Throwable {
        final double result = (double) _F_cosh.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the hyperbolic cosine of {@code x} using C's {@code cosh} (C23 &sect;7.12.5.4).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     *
     * @param x the argument.
     * @return cosh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double cosh(final double x) throws Throwable {
        return _cosh(x);
    }

    private static float _coshf(final float x) throws Throwable {
        final float result = (float) _F_coshf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the hyperbolic cosine of {@code x} using C's {@code coshf} (C23 &sect;7.12.5.4).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     *
     * @param x the argument.
     * @return cosh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float coshf(final float x) throws Throwable {
        return _coshf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _sinh(final double x) throws Throwable {
        final double result = (double) _F_sinh.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the hyperbolic sine of {@code x} using C's {@code sinh} (C23 &sect;7.12.5.5).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large or if nonzero {@code x} is too close to
     * zero.
     *
     * @param x the argument.
     * @return sinh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double sinh(final double x) throws Throwable {
        return _sinh(x);
    }

    private static float _sinhf(final float x) throws Throwable {
        final float result = (float) _F_sinhf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the hyperbolic sine of {@code x} using C's {@code sinhf} (C23 &sect;7.12.5.5).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large or if nonzero {@code x} is too close to
     * zero.
     *
     * @param x the argument.
     * @return sinh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float sinhf(final float x) throws Throwable {
        return _sinhf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _tanh(final double x) throws Throwable {
        final double result = (double) _F_tanh.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the hyperbolic tangent of {@code x} using C's {@code tanh} (C23 &sect;7.12.5.6).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return tanh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double tanh(final double x) throws Throwable {
        return _tanh(x);
    }

    private static float _tanhf(final float x) throws Throwable {
        final float result = (float) _F_tanhf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the hyperbolic tangent of {@code x} using C's {@code tanhf} (C23 &sect;7.12.5.6).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return tanh {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float tanhf(final float x) throws Throwable {
        return _tanhf(x);
    }

    // -------------------------------------------------------------------- 7.12.6 Exponential and logarithmic functions

    private static double _exp(final double x) throws Throwable {
        final double result = (double) _F_exp.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e exponential of {@code x} using C's {@code exp} (C23 &sect;7.12.6.1).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     *
     * @param x the argument.
     * @return e<sup>{@code x}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double exp(final double x) throws Throwable {
        return _exp(x);
    }

    private static float _expf(final float x) throws Throwable {
        final float result = (float) _F_expf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e exponential of {@code x} using C's {@code expf} (C23 &sect;7.12.6.1).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     *
     * @param x the argument.
     * @return e<sup>{@code x}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float expf(final float x) throws Throwable {
        return _expf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _exp10(final double x) throws Throwable {
        final double result = (double) _F_exp10.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 exponential of {@code x} using C's {@code exp10} (C23 &sect;7.12.6.2).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 10<sup>{@code x}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double exp10(final double x) throws Throwable {
        return _exp10(x);
    }

    private static float _exp10f(final float x) throws Throwable {
        final float result = (float) _F_exp10f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 exponential of {@code x} using C's {@code exp10f} (C23 &sect;7.12.6.2).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 10<sup>{@code x}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float exp10f(final float x) throws Throwable {
        return _exp10f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _exp10m1(final double x) throws Throwable {
        final double result = (double) _F_exp10m1.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 exponential of {@code x}, minus 1 using C's {@code exp10m1} (C23 &sect;7.12.6.3).
     * <p>
     * A range error occurs if positive finite {@code x} is too large or if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 10<sup>{@code x}</sup> - 1.
     * @throws Throwable if the invocation fails.
     */
    public static double exp10m1(final double x) throws Throwable {
        return _exp10m1(x);
    }

    private static float _exp10m1f(final float x) throws Throwable {
        final float result = (float) _F_exp10m1f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 exponential of {@code x}, minus 1 using C's {@code exp10m1f} (C23 &sect;7.12.6.3).
     * <p>
     * A range error occurs if positive finite {@code x} is too large or if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 10<sup>{@code x}</sup> - 1.
     * @throws Throwable if the invocation fails.
     */
    public static float exp10m1f(final float x) throws Throwable {
        return _exp10m1f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _exp2(final double x) throws Throwable {
        final double result = (double) _F_exp2.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 exponential of {@code x} using C's {@code exp2} (C23 &sect;7.12.6.4).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     *
     * @param x the argument.
     * @return 2<sup>{@code x}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double exp2(final double x) throws Throwable {
        return _exp2(x);
    }

    private static float _exp2f(final float x) throws Throwable {
        final float result = (float) _F_exp2f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 exponential of {@code x} using C's {@code exp2f} (C23 &sect;7.12.6.4).
     * <p>
     * A range error occurs if the magnitude of finite {@code x} is too large.
     *
     * @param x the argument.
     * @return 2<sup>{@code x}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float exp2f(final float x) throws Throwable {
        return _exp2f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _exp2m1(final double x) throws Throwable {
        final double result = (double) _F_exp2m1.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 exponential of {@code x}, minus 1 using C's {@code exp2m1} (C23 &sect;7.12.6.5).
     * <p>
     * A range error occurs if positive finite {@code x} is too large or if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 2<sup>{@code x}</sup> - 1.
     * @throws Throwable if the invocation fails.
     */
    public static double exp2m1(final double x) throws Throwable {
        return _exp2m1(x);
    }

    private static float _exp2m1f(final float x) throws Throwable {
        final float result = (float) _F_exp2m1f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 exponential of {@code x}, minus 1 using C's {@code exp2m1f} (C23 &sect;7.12.6.5).
     * <p>
     * A range error occurs if positive finite {@code x} is too large or if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 2<sup>{@code x}</sup> - 1.
     * @throws Throwable if the invocation fails.
     */
    public static float exp2m1f(final float x) throws Throwable {
        return _exp2m1f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _expm1(final double x) throws Throwable {
        final double result = (double) _F_expm1.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e exponential of {@code x}, minus 1, more accurately than {@code exp(x) - 1} for small
     * {@code x}, using C's {@code expm1} (C23 &sect;7.12.6.6).
     * <p>
     * A range error occurs if positive finite {@code x} is too large or if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return e<sup>{@code x}</sup> - 1.
     * @throws Throwable if the invocation fails.
     */
    public static double expm1(final double x) throws Throwable {
        return _expm1(x);
    }

    private static float _expm1f(final float x) throws Throwable {
        final float result = (float) _F_expm1f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e exponential of {@code x}, minus 1, more accurately than {@code exp(x) - 1} for small
     * {@code x}, using C's {@code expm1f} (C23 &sect;7.12.6.6).
     * <p>
     * A range error occurs if positive finite {@code x} is too large or if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return e<sup>{@code x}</sup> - 1.
     * @throws Throwable if the invocation fails.
     */
    public static float expm1f(final float x) throws Throwable {
        return _expm1f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _frexp(final double value, final MemorySegment p) throws Throwable {
        final double result = (double) _F_frexp.HANDLE.invokeExact(value, p);
        return result;
    }

    /**
     * Breaks {@code value} into a normalized fraction and an integral power of 2, stored in the {@code int} object
     * pointed to by {@code p}, using C's {@code frexp} (C23 &sect;7.12.6.7).
     * <p>
     * If {@code value} is not a floating-point number (an infinity or a NaN), or the power is outside the range of
     * {@code int}, the results are unspecified. If {@code value} is zero, both parts are zero.
     *
     * @param value the value to break.
     * @param p     the {@code int} object to store the exponent in; must not be {@link MemorySegment#NULL}, and must
     *              have at least 4 bytes, aligned to 4.
     * @return the fraction, of a magnitude in the interval [1/2, 1) or zero, such that {@code value} equals it times
     *         2<sup>{@code *p}</sup>.
     * @throws IllegalArgumentException if {@code p} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static double frexp(final double value, final MemorySegment p) throws Throwable {
        return _frexp(value, requireWritableObject(p, JAVA_INT, "p"));
    }

    private static float _frexpf(final float value, final MemorySegment p) throws Throwable {
        final float result = (float) _F_frexpf.HANDLE.invokeExact(value, p);
        return result;
    }

    /**
     * Breaks {@code value} into a normalized fraction and an integral power of 2, stored in the {@code int} object
     * pointed to by {@code p}, using C's {@code frexpf} (C23 &sect;7.12.6.7).
     * <p>
     * If {@code value} is not a floating-point number (an infinity or a NaN), or the power is outside the range of
     * {@code int}, the results are unspecified. If {@code value} is zero, both parts are zero.
     *
     * @param value the value to break.
     * @param p     the {@code int} object to store the exponent in; must not be {@link MemorySegment#NULL}, and must
     *              have at least 4 bytes, aligned to 4.
     * @return the fraction, of a magnitude in the interval [1/2, 1) or zero, such that {@code value} equals it times
     *         2<sup>{@code *p}</sup>.
     * @throws IllegalArgumentException if {@code p} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static float frexpf(final float value, final MemorySegment p) throws Throwable {
        return _frexpf(value, requireWritableObject(p, JAVA_INT, "p"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _ilogb(final double x) throws Throwable {
        final int result = (int) _F_ilogb.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the exponent of {@code x} as a signed {@code int} value using C's {@code ilogb} (C23 &sect;7.12.6.8).
     * <p>
     * If {@code x} is zero the result is {@code FP_ILOGB0}; if infinite, {@code INT_MAX}; if a NaN, {@code FP_ILOGBNAN}
     * (each of {@code FP_ILOGB0} and {@code FP_ILOGBNAN} is {@code INT_MIN} or {@code -INT_MAX}/{@code INT_MAX},
     * depending on the C library and the architecture); a domain or range error may occur in these cases. Otherwise, it
     * is the {@link #logb(double) logb} of {@code x} converted to {@code int}.
     *
     * @param x the argument.
     * @return the exponent of {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static int ilogb(final double x) throws Throwable {
        return _ilogb(x);
    }

    private static int _ilogbf(final float x) throws Throwable {
        final int result = (int) _F_ilogbf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the exponent of {@code x} as a signed {@code int} value using C's {@code ilogbf} (C23 &sect;7.12.6.8).
     * <p>
     * If {@code x} is zero the result is {@code FP_ILOGB0}; if infinite, {@code INT_MAX}; if a NaN, {@code FP_ILOGBNAN}
     * (each of {@code FP_ILOGB0} and {@code FP_ILOGBNAN} is {@code INT_MIN} or {@code -INT_MAX}/{@code INT_MAX},
     * depending on the C library and the architecture); a domain or range error may occur in these cases. Otherwise, it
     * is the {@link #logb(double) logb} of {@code x} converted to {@code int}.
     *
     * @param x the argument.
     * @return the exponent of {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static int ilogbf(final float x) throws Throwable {
        return _ilogbf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _ldexp(final double x, final int p) throws Throwable {
        final double result = (double) _F_ldexp.HANDLE.invokeExact(x, p);
        return result;
    }

    /**
     * Multiplies {@code x} by 2 raised to the power {@code p} using C's {@code ldexp} (C23 &sect;7.12.6.9).
     * <p>
     * A range error occurs for some finite {@code x}, depending on {@code p}.
     *
     * @param x the value.
     * @param p the exponent.
     * @return {@code x} &times; 2<sup>{@code p}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double ldexp(final double x, final int p) throws Throwable {
        return _ldexp(x, p);
    }

    private static float _ldexpf(final float x, final int p) throws Throwable {
        final float result = (float) _F_ldexpf.HANDLE.invokeExact(x, p);
        return result;
    }

    /**
     * Multiplies {@code x} by 2 raised to the power {@code p} using C's {@code ldexpf} (C23 &sect;7.12.6.9).
     * <p>
     * A range error occurs for some finite {@code x}, depending on {@code p}.
     *
     * @param x the value.
     * @param p the exponent.
     * @return {@code x} &times; 2<sup>{@code p}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float ldexpf(final float x, final int p) throws Throwable {
        return _ldexpf(x, p);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _llogb(final double x) throws Throwable {
        final long result = (long) _F_llogb.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the exponent of {@code x} as a signed {@code long int} value using C's {@code llogb} (C23
     * &sect;7.12.6.10).
     * <p>
     * If {@code x} is zero the result is {@code FP_LLOGB0}; if infinite, {@code LONG_MAX}; if a NaN,
     * {@code FP_LLOGBNAN}; a domain or range error may occur in these cases. Otherwise, it is the
     * {@link #logb(double) logb} of {@code x} converted to {@code long int}.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the exponent of {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static long llogb(final double x) throws Throwable {
        return _llogb(x);
    }

    private static long _llogbf(final float x) throws Throwable {
        final long result = (long) _F_llogbf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the exponent of {@code x} as a signed {@code long int} value using C's {@code llogbf} (C23
     * &sect;7.12.6.10).
     * <p>
     * If {@code x} is zero the result is {@code FP_LLOGB0}; if infinite, {@code LONG_MAX}; if a NaN,
     * {@code FP_LLOGBNAN}; a domain or range error may occur in these cases. Otherwise, it is the
     * {@link #logb(double) logb} of {@code x} converted to {@code long int}.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the exponent of {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static long llogbf(final float x) throws Throwable {
        return _llogbf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _log(final double x) throws Throwable {
        final double result = (double) _F_log.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e (natural) logarithm of {@code x} using C's {@code log} (C23 &sect;7.12.6.11).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return log<sub>e</sub> {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double log(final double x) throws Throwable {
        return _log(x);
    }

    private static float _logf(final float x) throws Throwable {
        final float result = (float) _F_logf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e (natural) logarithm of {@code x} using C's {@code logf} (C23 &sect;7.12.6.11).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return log<sub>e</sub> {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float logf(final float x) throws Throwable {
        return _logf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _log10(final double x) throws Throwable {
        final double result = (double) _F_log10.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 (common) logarithm of {@code x} using C's {@code log10} (C23 &sect;7.12.6.12).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return log<sub>10</sub> {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double log10(final double x) throws Throwable {
        return _log10(x);
    }

    private static float _log10f(final float x) throws Throwable {
        final float result = (float) _F_log10f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 (common) logarithm of {@code x} using C's {@code log10f} (C23 &sect;7.12.6.12).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return log<sub>10</sub> {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float log10f(final float x) throws Throwable {
        return _log10f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _log10p1(final double x) throws Throwable {
        final double result = (double) _F_log10p1.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 logarithm of 1 plus {@code x} using C's {@code log10p1} (C23 &sect;7.12.6.13).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return log<sub>10</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double log10p1(final double x) throws Throwable {
        return _log10p1(x);
    }

    private static float _log10p1f(final float x) throws Throwable {
        final float result = (float) _F_log10p1f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-10 logarithm of 1 plus {@code x} using C's {@code log10p1f} (C23 &sect;7.12.6.13).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return log<sub>10</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float log10p1f(final float x) throws Throwable {
        return _log10p1f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _log1p(final double x) throws Throwable {
        final double result = (double) _F_log1p.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e (natural) logarithm of 1 plus {@code x}; equivalent to {@link #logp1(double) logp1}, using
     * C's {@code log1p} (C23 &sect;7.12.6.14).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return log<sub>e</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double log1p(final double x) throws Throwable {
        return _log1p(x);
    }

    private static float _log1pf(final float x) throws Throwable {
        final float result = (float) _F_log1pf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e (natural) logarithm of 1 plus {@code x}; equivalent to {@link #logp1(double) logp1}, using
     * C's {@code log1pf} (C23 &sect;7.12.6.14).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return log<sub>e</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float log1pf(final float x) throws Throwable {
        return _log1pf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _logp1(final double x) throws Throwable {
        final double result = (double) _F_logp1.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e (natural) logarithm of 1 plus {@code x}; equivalent to {@link #log1p(double) log1p}, using
     * C's {@code logp1} (C23 &sect;7.12.6.14).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return log<sub>e</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double logp1(final double x) throws Throwable {
        return _logp1(x);
    }

    private static float _logp1f(final float x) throws Throwable {
        final float result = (float) _F_logp1f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-e (natural) logarithm of 1 plus {@code x}; equivalent to {@link #log1p(double) log1p}, using
     * C's {@code logp1f} (C23 &sect;7.12.6.14).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return log<sub>e</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float logp1f(final float x) throws Throwable {
        return _logp1f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _log2(final double x) throws Throwable {
        final double result = (double) _F_log2.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 logarithm of {@code x} using C's {@code log2} (C23 &sect;7.12.6.15).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return log<sub>2</sub> {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double log2(final double x) throws Throwable {
        return _log2(x);
    }

    private static float _log2f(final float x) throws Throwable {
        final float result = (float) _F_log2f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 logarithm of {@code x} using C's {@code log2f} (C23 &sect;7.12.6.15).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return log<sub>2</sub> {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float log2f(final float x) throws Throwable {
        return _log2f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _log2p1(final double x) throws Throwable {
        final double result = (double) _F_log2p1.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 logarithm of 1 plus {@code x} using C's {@code log2p1} (C23 &sect;7.12.6.16).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return log<sub>2</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double log2p1(final double x) throws Throwable {
        return _log2p1(x);
    }

    private static float _log2p1f(final float x) throws Throwable {
        final float result = (float) _F_log2p1f.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the base-2 logarithm of 1 plus {@code x} using C's {@code log2p1f} (C23 &sect;7.12.6.16).
     * <p>
     * A domain error occurs if the argument is less than -1. A pole error may occur if the argument equals -1. A range
     * error occurs if nonzero {@code x} is too close to zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return log<sub>2</sub>(1 + {@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float log2p1f(final float x) throws Throwable {
        return _log2p1f(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _logb(final double x) throws Throwable {
        final double result = (double) _F_logb.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the exponent of {@code x}, as a signed integer value in floating-point format, treating a subnormal
     * {@code x} as though it were normalized, using C's {@code logb} (C23 &sect;7.12.6.17).
     * <p>
     * A domain error or pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return the signed exponent of {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double logb(final double x) throws Throwable {
        return _logb(x);
    }

    private static float _logbf(final float x) throws Throwable {
        final float result = (float) _F_logbf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the exponent of {@code x}, as a signed integer value in floating-point format, treating a subnormal
     * {@code x} as though it were normalized, using C's {@code logbf} (C23 &sect;7.12.6.17).
     * <p>
     * A domain error or pole error may occur if the argument is zero.
     *
     * @param x the argument.
     * @return the signed exponent of {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float logbf(final float x) throws Throwable {
        return _logbf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _modf(final double value, final MemorySegment iptr) throws Throwable {
        final double result = (double) _F_modf.HANDLE.invokeExact(value, iptr);
        return result;
    }

    /**
     * Breaks {@code value} into integral and fractional parts, each with the sign of {@code value}, storing the
     * integral part in the object pointed to by {@code iptr}, using C's {@code modf} (C23 &sect;7.12.6.18).
     *
     * @param value the value to break.
     * @param iptr  the {@code double} object to store the integral part in; must not be {@link MemorySegment#NULL}, and
     *              must have at least 8 bytes, aligned to 8.
     * @return the signed fractional part of {@code value}.
     * @throws IllegalArgumentException if {@code iptr} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static double modf(final double value, final MemorySegment iptr) throws Throwable {
        return _modf(value, requireWritableObject(iptr, JAVA_DOUBLE, "iptr"));
    }

    private static float _modff(final float value, final MemorySegment iptr) throws Throwable {
        final float result = (float) _F_modff.HANDLE.invokeExact(value, iptr);
        return result;
    }

    /**
     * Breaks {@code value} into integral and fractional parts, each with the sign of {@code value}, storing the
     * integral part in the object pointed to by {@code iptr}, using C's {@code modff} (C23 &sect;7.12.6.18).
     *
     * @param value the value to break.
     * @param iptr  the {@code float} object to store the integral part in; must not be {@link MemorySegment#NULL}, and
     *              must have at least 4 bytes, aligned to 4.
     * @return the signed fractional part of {@code value}.
     * @throws IllegalArgumentException if {@code iptr} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static float modff(final float value, final MemorySegment iptr) throws Throwable {
        return _modff(value, requireWritableObject(iptr, JAVA_FLOAT, "iptr"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _scalbn(final double x, final int n) throws Throwable {
        final double result = (double) _F_scalbn.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup> efficiently using C's {@code scalbn} (C23
     * &sect;7.12.6.19).
     * <p>
     * A range error occurs for some finite {@code x}, depending on {@code n}.
     *
     * @param x the value.
     * @param n the exponent.
     * @return {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double scalbn(final double x, final int n) throws Throwable {
        return _scalbn(x, n);
    }

    private static float _scalbnf(final float x, final int n) throws Throwable {
        final float result = (float) _F_scalbnf.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup> efficiently using C's {@code scalbnf} (C23
     * &sect;7.12.6.19).
     * <p>
     * A range error occurs for some finite {@code x}, depending on {@code n}.
     *
     * @param x the value.
     * @param n the exponent.
     * @return {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float scalbnf(final float x, final int n) throws Throwable {
        return _scalbnf(x, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _scalbln(final double x, final long n) throws Throwable {
        final double result = (double) _F_scalbln.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup> efficiently using C's {@code scalbln} (C23
     * &sect;7.12.6.19).
     * <p>
     * A range error occurs for some finite {@code x}, depending on {@code n}.
     *
     * @param x the value.
     * @param n the exponent; must fit in C's {@code long}.
     * @return {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup>.
     * @throws IllegalArgumentException if {@code n} does not fit in C's {@code long}.
     * @throws Throwable                if the invocation fails.
     */
    public static double scalbln(final double x, final long n) throws Throwable {
        return _scalbln(x, Handles.requireValidLong(n, "n"));
    }

    private static float _scalblnf(final float x, final long n) throws Throwable {
        final float result = (float) _F_scalblnf.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup> efficiently using C's {@code scalblnf} (C23
     * &sect;7.12.6.19).
     * <p>
     * A range error occurs for some finite {@code x}, depending on {@code n}.
     *
     * @param x the value.
     * @param n the exponent; must fit in C's {@code long}.
     * @return {@code x} &times; {@code FLT_RADIX}<sup>{@code n}</sup>.
     * @throws IllegalArgumentException if {@code n} does not fit in C's {@code long}.
     * @throws Throwable                if the invocation fails.
     */
    public static float scalblnf(final float x, final long n) throws Throwable {
        return _scalblnf(x, Handles.requireValidLong(n, "n"));
    }

    // ----------------------------------------------------------------------- 7.12.7 Power and absolute-value functions

    private static double _cbrt(final double x) throws Throwable {
        final double result = (double) _F_cbrt.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the real cube root of {@code x} using C's {@code cbrt} (C23 &sect;7.12.7.1).
     *
     * @param x the argument.
     * @return {@code x}<sup>1/3</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double cbrt(final double x) throws Throwable {
        return _cbrt(x);
    }

    private static float _cbrtf(final float x) throws Throwable {
        final float result = (float) _F_cbrtf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the real cube root of {@code x} using C's {@code cbrtf} (C23 &sect;7.12.7.1).
     *
     * @param x the argument.
     * @return {@code x}<sup>1/3</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float cbrtf(final float x) throws Throwable {
        return _cbrtf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _compoundn(final double x, final long n) throws Throwable {
        final double result = (double) _F_compoundn.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes 1 plus {@code x}, raised to the power {@code n} using C's {@code compoundn} (C23 &sect;7.12.7.2).
     * <p>
     * A domain error occurs if {@code x} &lt; -1. Depending on {@code n}, a range error occurs if either positive
     * finite {@code x} is too large or if {@code x} is too near but not equal to -1. A pole error may occur if
     * {@code x} equals -1 and {@code n} &lt; 0.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the rate.
     * @param n the exponent.
     * @return (1 + {@code x})<sup>{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double compoundn(final double x, final long n) throws Throwable {
        return _compoundn(x, n);
    }

    private static float _compoundnf(final float x, final long n) throws Throwable {
        final float result = (float) _F_compoundnf.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes 1 plus {@code x}, raised to the power {@code n} using C's {@code compoundnf} (C23 &sect;7.12.7.2).
     * <p>
     * A domain error occurs if {@code x} &lt; -1. Depending on {@code n}, a range error occurs if either positive
     * finite {@code x} is too large or if {@code x} is too near but not equal to -1. A pole error may occur if
     * {@code x} equals -1 and {@code n} &lt; 0.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the rate.
     * @param n the exponent.
     * @return (1 + {@code x})<sup>{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float compoundnf(final float x, final long n) throws Throwable {
        return _compoundnf(x, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fabs(final double x) throws Throwable {
        final double result = (double) _F_fabs.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the absolute value of {@code x} using C's {@code fabs} (C23 &sect;7.12.7.3).
     *
     * @param x the argument.
     * @return |{@code x}|.
     * @throws Throwable if the invocation fails.
     */
    public static double fabs(final double x) throws Throwable {
        return _fabs(x);
    }

    private static float _fabsf(final float x) throws Throwable {
        final float result = (float) _F_fabsf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the absolute value of {@code x} using C's {@code fabsf} (C23 &sect;7.12.7.3).
     *
     * @param x the argument.
     * @return |{@code x}|.
     * @throws Throwable if the invocation fails.
     */
    public static float fabsf(final float x) throws Throwable {
        return _fabsf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _hypot(final double x, final double y) throws Throwable {
        final double result = (double) _F_hypot.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes the square root of the sum of the squares of {@code x} and {@code y}, without undue overflow or
     * underflow, using C's {@code hypot} (C23 &sect;7.12.7.4).
     * <p>
     * A range error occurs for some finite arguments.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return &radic;({@code x}<sup>2</sup> + {@code y}<sup>2</sup>).
     * @throws Throwable if the invocation fails.
     */
    public static double hypot(final double x, final double y) throws Throwable {
        return _hypot(x, y);
    }

    private static float _hypotf(final float x, final float y) throws Throwable {
        final float result = (float) _F_hypotf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes the square root of the sum of the squares of {@code x} and {@code y}, without undue overflow or
     * underflow, using C's {@code hypotf} (C23 &sect;7.12.7.4).
     * <p>
     * A range error occurs for some finite arguments.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return &radic;({@code x}<sup>2</sup> + {@code y}<sup>2</sup>).
     * @throws Throwable if the invocation fails.
     */
    public static float hypotf(final float x, final float y) throws Throwable {
        return _hypotf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _pow(final double x, final double y) throws Throwable {
        final double result = (double) _F_pow.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes {@code x} raised to the power {@code y} using C's {@code pow} (C23 &sect;7.12.7.5).
     * <p>
     * A domain error occurs if {@code x} is finite and less than zero and {@code y} is finite and not an integer value.
     * A domain error may occur if {@code x} is zero and {@code y} is zero. Depending on {@code y}, a range error occurs
     * if either the magnitude of nonzero finite {@code x} is too large or too near zero. A domain error or pole error
     * may occur if {@code x} is zero and {@code y} is less than zero.
     *
     * @param x the base.
     * @param y the exponent.
     * @return {@code x}<sup>{@code y}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double pow(final double x, final double y) throws Throwable {
        return _pow(x, y);
    }

    private static float _powf(final float x, final float y) throws Throwable {
        final float result = (float) _F_powf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes {@code x} raised to the power {@code y} using C's {@code powf} (C23 &sect;7.12.7.5).
     * <p>
     * A domain error occurs if {@code x} is finite and less than zero and {@code y} is finite and not an integer value.
     * A domain error may occur if {@code x} is zero and {@code y} is zero. Depending on {@code y}, a range error occurs
     * if either the magnitude of nonzero finite {@code x} is too large or too near zero. A domain error or pole error
     * may occur if {@code x} is zero and {@code y} is less than zero.
     *
     * @param x the base.
     * @param y the exponent.
     * @return {@code x}<sup>{@code y}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float powf(final float x, final float y) throws Throwable {
        return _powf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _pown(final double x, final long n) throws Throwable {
        final double result = (double) _F_pown.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes {@code x} raised to the {@code n}th power using C's {@code pown} (C23 &sect;7.12.7.6).
     * <p>
     * A pole error may occur if {@code x} equals 0 and {@code n} &lt; 0. Depending on {@code n}, a range error occurs
     * if either the magnitude of nonzero finite {@code x} is too large or too near zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the base.
     * @param n the exponent.
     * @return {@code x}<sup>{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double pown(final double x, final long n) throws Throwable {
        return _pown(x, n);
    }

    private static float _pownf(final float x, final long n) throws Throwable {
        final float result = (float) _F_pownf.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes {@code x} raised to the {@code n}th power using C's {@code pownf} (C23 &sect;7.12.7.6).
     * <p>
     * A pole error may occur if {@code x} equals 0 and {@code n} &lt; 0. Depending on {@code n}, a range error occurs
     * if either the magnitude of nonzero finite {@code x} is too large or too near zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the base.
     * @param n the exponent.
     * @return {@code x}<sup>{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float pownf(final float x, final long n) throws Throwable {
        return _pownf(x, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _powr(final double y, final double x) throws Throwable {
        final double result = (double) _F_powr.HANDLE.invokeExact(y, x);
        return result;
    }

    /**
     * Computes its first argument raised to the power of its second argument, as e<sup>exponent &times; log<sub>e</sub>
     * base</sup>, using C's {@code powr} (C23 &sect;7.12.7.7).
     * <p>
     * A domain error occurs if the base is less than zero, or if both arguments are zero. Depending on the exponent, a
     * range error occurs if either the positive nonzero finite base is too large or too near zero. A pole error may
     * occur if the base equals zero and the finite exponent is less than zero.
     * <p>
     * The parameter names are those of C23's (N3220's) synopsis, {@code powr(y, x)}; but its description, its Annex F
     * (F.10.4.7), and C libraries take the first argument as the base, as {@code pow(x, y)} does.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param y the base (named {@code y} in the synopsis).
     * @param x the exponent (named {@code x} in the synopsis).
     * @return the first argument raised to the power of the second.
     * @throws Throwable if the invocation fails.
     */
    public static double powr(final double y, final double x) throws Throwable {
        return _powr(y, x);
    }

    private static float _powrf(final float y, final float x) throws Throwable {
        final float result = (float) _F_powrf.HANDLE.invokeExact(y, x);
        return result;
    }

    /**
     * Computes its first argument raised to the power of its second argument, as e<sup>exponent &times; log<sub>e</sub>
     * base</sup>, using C's {@code powrf} (C23 &sect;7.12.7.7).
     * <p>
     * A domain error occurs if the base is less than zero, or if both arguments are zero. Depending on the exponent, a
     * range error occurs if either the positive nonzero finite base is too large or too near zero. A pole error may
     * occur if the base equals zero and the finite exponent is less than zero.
     * <p>
     * The parameter names are those of C23's (N3220's) synopsis, {@code powr(y, x)}; but its description, its Annex F
     * (F.10.4.7), and C libraries take the first argument as the base, as {@code pow(x, y)} does.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param y the base (named {@code y} in the synopsis).
     * @param x the exponent (named {@code x} in the synopsis).
     * @return the first argument raised to the power of the second.
     * @throws Throwable if the invocation fails.
     */
    public static float powrf(final float y, final float x) throws Throwable {
        return _powrf(y, x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _rootn(final double x, final long n) throws Throwable {
        final double result = (double) _F_rootn.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes the principal {@code n}th root of {@code x} using C's {@code rootn} (C23 &sect;7.12.7.8).
     * <p>
     * A domain error occurs if {@code n} is 0 or if {@code x} &lt; 0 and {@code n} is even. If {@code n} is -1, a range
     * error occurs if either the magnitude of nonzero finite {@code x} is too large or too near zero. A pole error may
     * occur if {@code x} equals zero and {@code n} &lt; 0.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the radicand.
     * @param n the degree of the root.
     * @return {@code x}<sup>1/{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static double rootn(final double x, final long n) throws Throwable {
        return _rootn(x, n);
    }

    private static float _rootnf(final float x, final long n) throws Throwable {
        final float result = (float) _F_rootnf.HANDLE.invokeExact(x, n);
        return result;
    }

    /**
     * Computes the principal {@code n}th root of {@code x} using C's {@code rootnf} (C23 &sect;7.12.7.8).
     * <p>
     * A domain error occurs if {@code n} is 0 or if {@code x} &lt; 0 and {@code n} is even. If {@code n} is -1, a range
     * error occurs if either the magnitude of nonzero finite {@code x} is too large or too near zero. A pole error may
     * occur if {@code x} equals zero and {@code n} &lt; 0.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the radicand.
     * @param n the degree of the root.
     * @return {@code x}<sup>1/{@code n}</sup>.
     * @throws Throwable if the invocation fails.
     */
    public static float rootnf(final float x, final long n) throws Throwable {
        return _rootnf(x, n);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _rsqrt(final double x) throws Throwable {
        final double result = (double) _F_rsqrt.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the reciprocal of the nonnegative square root of {@code x} using C's {@code rsqrt} (C23 &sect;7.12.7.9).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument equals zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 1/&radic;{@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double rsqrt(final double x) throws Throwable {
        return _rsqrt(x);
    }

    private static float _rsqrtf(final float x) throws Throwable {
        final float result = (float) _F_rsqrtf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the reciprocal of the nonnegative square root of {@code x} using C's {@code rsqrtf} (C23
     * &sect;7.12.7.9).
     * <p>
     * A domain error occurs if the argument is less than zero. A pole error may occur if the argument equals zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return 1/&radic;{@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float rsqrtf(final float x) throws Throwable {
        return _rsqrtf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _sqrt(final double x) throws Throwable {
        final double result = (double) _F_sqrt.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the nonnegative square root of {@code x} using C's {@code sqrt} (C23 &sect;7.12.7.10).
     * <p>
     * A domain error occurs if the argument is less than zero; a NaN is returned on IEC 60559 platforms.
     *
     * @param x the argument.
     * @return &radic;{@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double sqrt(final double x) throws Throwable {
        return _sqrt(x);
    }

    private static float _sqrtf(final float x) throws Throwable {
        final float result = (float) _F_sqrtf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the nonnegative square root of {@code x} using C's {@code sqrtf} (C23 &sect;7.12.7.10).
     * <p>
     * A domain error occurs if the argument is less than zero; a NaN is returned on IEC 60559 platforms.
     *
     * @param x the argument.
     * @return &radic;{@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float sqrtf(final float x) throws Throwable {
        return _sqrtf(x);
    }

    // -------------------------------------------------------------------------------- 7.12.8 Error and gamma functions

    private static double _erf(final double x) throws Throwable {
        final double result = (double) _F_erf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the error function of {@code x} using C's {@code erf} (C23 &sect;7.12.8.1).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return erf {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double erf(final double x) throws Throwable {
        return _erf(x);
    }

    private static float _erff(final float x) throws Throwable {
        final float result = (float) _F_erff.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the error function of {@code x} using C's {@code erff} (C23 &sect;7.12.8.1).
     * <p>
     * A range error occurs if nonzero {@code x} is too close to zero.
     *
     * @param x the argument.
     * @return erf {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float erff(final float x) throws Throwable {
        return _erff(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _erfc(final double x) throws Throwable {
        final double result = (double) _F_erfc.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the complementary error function of {@code x} using C's {@code erfc} (C23 &sect;7.12.8.2).
     * <p>
     * A range error occurs if positive finite {@code x} is too large.
     *
     * @param x the argument.
     * @return erfc {@code x} = 1 - erf {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double erfc(final double x) throws Throwable {
        return _erfc(x);
    }

    private static float _erfcf(final float x) throws Throwable {
        final float result = (float) _F_erfcf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the complementary error function of {@code x} using C's {@code erfcf} (C23 &sect;7.12.8.2).
     * <p>
     * A range error occurs if positive finite {@code x} is too large.
     *
     * @param x the argument.
     * @return erfc {@code x} = 1 - erf {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float erfcf(final float x) throws Throwable {
        return _erfcf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _lgamma(final double x) throws Throwable {
        final double result = (double) _F_lgamma.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the natural logarithm of the absolute value of gamma of {@code x} using C's {@code lgamma} (C23
     * &sect;7.12.8.3).
     * <p>
     * A range error occurs if positive finite {@code x} is too large. A pole error may occur if {@code x} is a negative
     * integer or zero. It may store the sign of gamma in a global variable ({@code signgam} on POSIX systems), and need
     * not be thread-safe.
     *
     * @param x the argument.
     * @return log<sub>e</sub> |&Gamma;({@code x})|.
     * @throws Throwable if the invocation fails.
     */
    public static double lgamma(final double x) throws Throwable {
        return _lgamma(x);
    }

    private static float _lgammaf(final float x) throws Throwable {
        final float result = (float) _F_lgammaf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the natural logarithm of the absolute value of gamma of {@code x} using C's {@code lgammaf} (C23
     * &sect;7.12.8.3).
     * <p>
     * A range error occurs if positive finite {@code x} is too large. A pole error may occur if {@code x} is a negative
     * integer or zero. It may store the sign of gamma in a global variable ({@code signgam} on POSIX systems), and need
     * not be thread-safe.
     *
     * @param x the argument.
     * @return log<sub>e</sub> |&Gamma;({@code x})|.
     * @throws Throwable if the invocation fails.
     */
    public static float lgammaf(final float x) throws Throwable {
        return _lgammaf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _tgamma(final double x) throws Throwable {
        final double result = (double) _F_tgamma.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the gamma function of {@code x} using C's {@code tgamma} (C23 &sect;7.12.8.4).
     * <p>
     * A domain error or pole error may occur if {@code x} is a negative integer or zero. A range error occurs for some
     * finite {@code x} less than zero, if positive finite {@code x} is too large, or nonzero {@code x} is too close to
     * zero.
     *
     * @param x the argument.
     * @return &Gamma;({@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static double tgamma(final double x) throws Throwable {
        return _tgamma(x);
    }

    private static float _tgammaf(final float x) throws Throwable {
        final float result = (float) _F_tgammaf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the gamma function of {@code x} using C's {@code tgammaf} (C23 &sect;7.12.8.4).
     * <p>
     * A domain error or pole error may occur if {@code x} is a negative integer or zero. A range error occurs for some
     * finite {@code x} less than zero, if positive finite {@code x} is too large, or nonzero {@code x} is too close to
     * zero.
     *
     * @param x the argument.
     * @return &Gamma;({@code x}).
     * @throws Throwable if the invocation fails.
     */
    public static float tgammaf(final float x) throws Throwable {
        return _tgammaf(x);
    }

    // -------------------------------------------------------------------------------- 7.12.9 Nearest integer functions

    private static double _ceil(final double x) throws Throwable {
        final double result = (double) _F_ceil.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the smallest integer value not less than {@code x} using C's {@code ceil} (C23 &sect;7.12.9.1).
     *
     * @param x the argument.
     * @return &lceil;{@code x}&rceil;, as a floating-point number.
     * @throws Throwable if the invocation fails.
     */
    public static double ceil(final double x) throws Throwable {
        return _ceil(x);
    }

    private static float _ceilf(final float x) throws Throwable {
        final float result = (float) _F_ceilf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the smallest integer value not less than {@code x} using C's {@code ceilf} (C23 &sect;7.12.9.1).
     *
     * @param x the argument.
     * @return &lceil;{@code x}&rceil;, as a floating-point number.
     * @throws Throwable if the invocation fails.
     */
    public static float ceilf(final float x) throws Throwable {
        return _ceilf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _floor(final double x) throws Throwable {
        final double result = (double) _F_floor.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the largest integer value not greater than {@code x} using C's {@code floor} (C23 &sect;7.12.9.2).
     *
     * @param x the argument.
     * @return &lfloor;{@code x}&rfloor;, as a floating-point number.
     * @throws Throwable if the invocation fails.
     */
    public static double floor(final double x) throws Throwable {
        return _floor(x);
    }

    private static float _floorf(final float x) throws Throwable {
        final float result = (float) _F_floorf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the largest integer value not greater than {@code x} using C's {@code floorf} (C23 &sect;7.12.9.2).
     *
     * @param x the argument.
     * @return &lfloor;{@code x}&rfloor;, as a floating-point number.
     * @throws Throwable if the invocation fails.
     */
    public static float floorf(final float x) throws Throwable {
        return _floorf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _nearbyint(final double x) throws Throwable {
        final double result = (double) _F_nearbyint.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to an integer value in floating-point format, in the current rounding direction and without
     * raising the "inexact" floating-point exception, using C's {@code nearbyint} (C23 &sect;7.12.9.3).
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static double nearbyint(final double x) throws Throwable {
        return _nearbyint(x);
    }

    private static float _nearbyintf(final float x) throws Throwable {
        final float result = (float) _F_nearbyintf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to an integer value in floating-point format, in the current rounding direction and without
     * raising the "inexact" floating-point exception, using C's {@code nearbyintf} (C23 &sect;7.12.9.3).
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static float nearbyintf(final float x) throws Throwable {
        return _nearbyintf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _rint(final double x) throws Throwable {
        final double result = (double) _F_rint.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to an integer value in floating-point format, in the current rounding direction, using C's
     * {@code rint} (C23 &sect;7.12.9.4).
     * <p>
     * It differs from {@code nearbyint} only in that it may raise the "inexact" floating-point exception.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static double rint(final double x) throws Throwable {
        return _rint(x);
    }

    private static float _rintf(final float x) throws Throwable {
        final float result = (float) _F_rintf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to an integer value in floating-point format, in the current rounding direction, using C's
     * {@code rintf} (C23 &sect;7.12.9.4).
     * <p>
     * It differs from {@code nearbyint} only in that it may raise the "inexact" floating-point exception.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static float rintf(final float x) throws Throwable {
        return _rintf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _lrint(final double x) throws Throwable {
        final long result = (long) _F_lrint.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, in the current rounding direction, as a {@code long int} using C's
     * {@code lrint} (C23 &sect;7.12.9.5).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value; sign-extended from a 4-byte C {@code long}.
     * @throws Throwable if the invocation fails.
     */
    public static long lrint(final double x) throws Throwable {
        return _lrint(x);
    }

    private static long _lrintf(final float x) throws Throwable {
        final long result = (long) _F_lrintf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, in the current rounding direction, as a {@code long int} using C's
     * {@code lrintf} (C23 &sect;7.12.9.5).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value; sign-extended from a 4-byte C {@code long}.
     * @throws Throwable if the invocation fails.
     */
    public static long lrintf(final float x) throws Throwable {
        return _lrintf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _llrint(final double x) throws Throwable {
        final long result = (long) _F_llrint.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, in the current rounding direction, as a {@code long long int}
     * using C's {@code llrint} (C23 &sect;7.12.9.5).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static long llrint(final double x) throws Throwable {
        return _llrint(x);
    }

    private static long _llrintf(final float x) throws Throwable {
        final long result = (long) _F_llrintf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, in the current rounding direction, as a {@code long long int}
     * using C's {@code llrintf} (C23 &sect;7.12.9.5).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static long llrintf(final float x) throws Throwable {
        return _llrintf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _round(final double x) throws Throwable {
        final double result = (double) _F_round.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value in floating-point format, rounding halfway cases away from zero
     * regardless of the current rounding direction, using C's {@code round} (C23 &sect;7.12.9.6).
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static double round(final double x) throws Throwable {
        return _round(x);
    }

    private static float _roundf(final float x) throws Throwable {
        final float result = (float) _F_roundf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value in floating-point format, rounding halfway cases away from zero
     * regardless of the current rounding direction, using C's {@code roundf} (C23 &sect;7.12.9.6).
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static float roundf(final float x) throws Throwable {
        return _roundf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _lround(final double x) throws Throwable {
        final long result = (long) _F_lround.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, rounding halfway cases away from zero, as a {@code long int} using
     * C's {@code lround} (C23 &sect;7.12.9.7).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value; sign-extended from a 4-byte C {@code long}.
     * @throws Throwable if the invocation fails.
     */
    public static long lround(final double x) throws Throwable {
        return _lround(x);
    }

    private static long _lroundf(final float x) throws Throwable {
        final long result = (long) _F_lroundf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, rounding halfway cases away from zero, as a {@code long int} using
     * C's {@code lroundf} (C23 &sect;7.12.9.7).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value; sign-extended from a 4-byte C {@code long}.
     * @throws Throwable if the invocation fails.
     */
    public static long lroundf(final float x) throws Throwable {
        return _lroundf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static long _llround(final double x) throws Throwable {
        final long result = (long) _F_llround.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, rounding halfway cases away from zero, as a {@code long long int}
     * using C's {@code llround} (C23 &sect;7.12.9.7).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static long llround(final double x) throws Throwable {
        return _llround(x);
    }

    private static long _llroundf(final float x) throws Throwable {
        final long result = (long) _F_llroundf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value, rounding halfway cases away from zero, as a {@code long long int}
     * using C's {@code llroundf} (C23 &sect;7.12.9.7).
     * <p>
     * If the rounded value is outside the range of the return type, the numeric result is unspecified and a domain
     * error or range error may occur.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static long llroundf(final float x) throws Throwable {
        return _llroundf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _roundeven(final double x) throws Throwable {
        final double result = (double) _F_roundeven.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value in floating-point format, rounding halfway cases to even regardless
     * of the current rounding direction, using C's {@code roundeven} (C23 &sect;7.12.9.8).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static double roundeven(final double x) throws Throwable {
        return _roundeven(x);
    }

    private static float _roundevenf(final float x) throws Throwable {
        final float result = (float) _F_roundevenf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the nearest integer value in floating-point format, rounding halfway cases to even regardless
     * of the current rounding direction, using C's {@code roundevenf} (C23 &sect;7.12.9.8).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the rounded integer value.
     * @throws Throwable if the invocation fails.
     */
    public static float roundevenf(final float x) throws Throwable {
        return _roundevenf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _trunc(final double x) throws Throwable {
        final double result = (double) _F_trunc.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the integer value, in floating format, nearest to but no larger in magnitude than {@code x}
     * using C's {@code trunc} (C23 &sect;7.12.9.9).
     *
     * @param x the argument.
     * @return the truncated integer value.
     * @throws Throwable if the invocation fails.
     */
    public static double trunc(final double x) throws Throwable {
        return _trunc(x);
    }

    private static float _truncf(final float x) throws Throwable {
        final float result = (float) _F_truncf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Rounds {@code x} to the integer value, in floating format, nearest to but no larger in magnitude than {@code x}
     * using C's {@code truncf} (C23 &sect;7.12.9.9).
     *
     * @param x the argument.
     * @return the truncated integer value.
     * @throws Throwable if the invocation fails.
     */
    public static float truncf(final float x) throws Throwable {
        return _truncf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fromfp(final double x, final int rnd, final int width) throws Throwable {
        final double result = (double) _F_fromfp.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to a signed integer of {@code width} bits, without
     * raising the "inexact" floating-point exception, using C's {@code fromfp} (C23 &sect;7.12.9.10).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [-2<sup>width-1</sup>,
     * 2<sup>width-1</sup> - 1], a NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding
     * direction macro, the direction of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static double fromfp(final double x, final int rnd, final long width) throws Throwable {
        return _fromfp(x, rnd, requireUnsignedInt(width, "width"));
    }

    private static float _fromfpf(final float x, final int rnd, final int width) throws Throwable {
        final float result = (float) _F_fromfpf.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to a signed integer of {@code width} bits, without
     * raising the "inexact" floating-point exception, using C's {@code fromfpf} (C23 &sect;7.12.9.10).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [-2<sup>width-1</sup>,
     * 2<sup>width-1</sup> - 1], a NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding
     * direction macro, the direction of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static float fromfpf(final float x, final int rnd, final long width) throws Throwable {
        return _fromfpf(x, rnd, requireUnsignedInt(width, "width"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _ufromfp(final double x, final int rnd, final int width) throws Throwable {
        final double result = (double) _F_ufromfp.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to an unsigned integer of {@code width} bits,
     * without raising the "inexact" floating-point exception, using C's {@code ufromfp} (C23 &sect;7.12.9.10).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [0, 2<sup>width</sup> - 1], a
     * NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding direction macro, the direction
     * of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static double ufromfp(final double x, final int rnd, final long width) throws Throwable {
        return _ufromfp(x, rnd, requireUnsignedInt(width, "width"));
    }

    private static float _ufromfpf(final float x, final int rnd, final int width) throws Throwable {
        final float result = (float) _F_ufromfpf.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to an unsigned integer of {@code width} bits,
     * without raising the "inexact" floating-point exception, using C's {@code ufromfpf} (C23 &sect;7.12.9.10).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [0, 2<sup>width</sup> - 1], a
     * NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding direction macro, the direction
     * of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static float ufromfpf(final float x, final int rnd, final long width) throws Throwable {
        return _ufromfpf(x, rnd, requireUnsignedInt(width, "width"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fromfpx(final double x, final int rnd, final int width) throws Throwable {
        final double result = (double) _F_fromfpx.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to a signed integer of {@code width} bits, raising
     * the "inexact" floating-point exception if a result within the width differs from {@code x}, using C's
     * {@code fromfpx} (C23 &sect;7.12.9.11).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [-2<sup>width-1</sup>,
     * 2<sup>width-1</sup> - 1], a NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding
     * direction macro, the direction of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static double fromfpx(final double x, final int rnd, final long width) throws Throwable {
        return _fromfpx(x, rnd, requireUnsignedInt(width, "width"));
    }

    private static float _fromfpxf(final float x, final int rnd, final int width) throws Throwable {
        final float result = (float) _F_fromfpxf.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to a signed integer of {@code width} bits, raising
     * the "inexact" floating-point exception if a result within the width differs from {@code x}, using C's
     * {@code fromfpxf} (C23 &sect;7.12.9.11).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [-2<sup>width-1</sup>,
     * 2<sup>width-1</sup> - 1], a NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding
     * direction macro, the direction of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static float fromfpxf(final float x, final int rnd, final long width) throws Throwable {
        return _fromfpxf(x, rnd, requireUnsignedInt(width, "width"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _ufromfpx(final double x, final int rnd, final int width) throws Throwable {
        final double result = (double) _F_ufromfpx.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to an unsigned integer of {@code width} bits,
     * raising the "inexact" floating-point exception if a result within the width differs from {@code x}, using C's
     * {@code ufromfpx} (C23 &sect;7.12.9.11).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [0, 2<sup>width</sup> - 1], a
     * NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding direction macro, the direction
     * of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static double ufromfpx(final double x, final int rnd, final long width) throws Throwable {
        return _ufromfpx(x, rnd, requireUnsignedInt(width, "width"));
    }

    private static float _ufromfpxf(final float x, final int rnd, final int width) throws Throwable {
        final float result = (float) _F_ufromfpxf.HANDLE.invokeExact(x, rnd, width);
        return result;
    }

    /**
     * Rounds {@code x}, in the math rounding direction {@code rnd}, to an unsigned integer of {@code width} bits,
     * raising the "inexact" floating-point exception if a result within the width differs from {@code x}, using C's
     * {@code ufromfpxf} (C23 &sect;7.12.9.11).
     * <p>
     * If {@code width} is zero or {@code x} does not round to an integer within the range [0, 2<sup>width</sup> - 1], a
     * NaN is returned and a domain error occurs. If {@code rnd} is not a math rounding direction macro, the direction
     * of rounding is unspecified.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x     the value to round.
     * @param rnd   a math rounding direction; e.g. {@link Macro#FP_INT_UPWARD() FP_INT_UPWARD}.
     * @param width the width of the integer, in bits; from {@code 0} to {@code 4294967295} ({@code UINT_MAX}),
     *              inclusive.
     * @return the rounded integer value, in floating type.
     * @throws IllegalArgumentException if {@code width} is negative, or greater than {@code 4294967295}.
     * @throws Throwable                if the invocation fails.
     */
    public static float ufromfpxf(final float x, final int rnd, final long width) throws Throwable {
        return _ufromfpxf(x, rnd, requireUnsignedInt(width, "width"));
    }

    // ------------------------------------------------------------------------------------- 7.12.10 Remainder functions

    private static double _fmod(final double x, final double y) throws Throwable {
        final double result = (double) _F_fmod.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes the floating-point remainder of {@code x/y} using C's {@code fmod} (C23 &sect;7.12.10.1).
     * <p>
     * If {@code y} is zero, whether a domain error occurs or zero is returned is implementation-defined.
     *
     * @param x the dividend.
     * @param y the divisor.
     * @return {@code x} - n{@code y}, for some integer n such that, if {@code y} is nonzero, the result has the sign of
     *         {@code x} and a magnitude less than that of {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static double fmod(final double x, final double y) throws Throwable {
        return _fmod(x, y);
    }

    private static float _fmodf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fmodf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes the floating-point remainder of {@code x/y} using C's {@code fmodf} (C23 &sect;7.12.10.1).
     * <p>
     * If {@code y} is zero, whether a domain error occurs or zero is returned is implementation-defined.
     *
     * @param x the dividend.
     * @param y the divisor.
     * @return {@code x} - n{@code y}, for some integer n such that, if {@code y} is nonzero, the result has the sign of
     *         {@code x} and a magnitude less than that of {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static float fmodf(final float x, final float y) throws Throwable {
        return _fmodf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _remainder(final double x, final double y) throws Throwable {
        final double result = (double) _F_remainder.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes the remainder {@code x} REM {@code y} required by IEC 60559 (n, the integer nearest {@code x/y}, even on
     * ties) using C's {@code remainder} (C23 &sect;7.12.10.2).
     * <p>
     * If {@code y} is zero, whether a domain error occurs or zero is returned is implementation-defined.
     *
     * @param x the dividend.
     * @param y the divisor.
     * @return {@code x} REM {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static double remainder(final double x, final double y) throws Throwable {
        return _remainder(x, y);
    }

    private static float _remainderf(final float x, final float y) throws Throwable {
        final float result = (float) _F_remainderf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes the remainder {@code x} REM {@code y} required by IEC 60559 (n, the integer nearest {@code x/y}, even on
     * ties) using C's {@code remainderf} (C23 &sect;7.12.10.2).
     * <p>
     * If {@code y} is zero, whether a domain error occurs or zero is returned is implementation-defined.
     *
     * @param x the dividend.
     * @param y the divisor.
     * @return {@code x} REM {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static float remainderf(final float x, final float y) throws Throwable {
        return _remainderf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _remquo(final double x, final double y, final MemorySegment quo) throws Throwable {
        final double result = (double) _F_remquo.HANDLE.invokeExact(x, y, quo);
        return result;
    }

    /**
     * Computes the same remainder as {@code remainder}, storing in the {@code int} object pointed to by {@code quo} a
     * value whose magnitude is congruent modulo 2<sup>n</sup> (n &ge; 3) to that of the integral quotient of
     * {@code x/y}, with the sign of {@code x/y}, using C's {@code remquo} (C23 &sect;7.12.10.3).
     * <p>
     * If {@code y} is zero, the value stored is unspecified, and whether a domain error occurs or zero is returned is
     * implementation-defined.
     *
     * @param x   the dividend.
     * @param y   the divisor.
     * @param quo the {@code int} object to store the quotient bits in; must not be {@link MemorySegment#NULL}, and must
     *            have at least 4 bytes, aligned to 4.
     * @return {@code x} REM {@code y}.
     * @throws IllegalArgumentException if {@code quo} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static double remquo(final double x, final double y, final MemorySegment quo) throws Throwable {
        return _remquo(x, y, requireWritableObject(quo, JAVA_INT, "quo"));
    }

    private static float _remquof(final float x, final float y, final MemorySegment quo) throws Throwable {
        final float result = (float) _F_remquof.HANDLE.invokeExact(x, y, quo);
        return result;
    }

    /**
     * Computes the same remainder as {@code remainder}, storing in the {@code int} object pointed to by {@code quo} a
     * value whose magnitude is congruent modulo 2<sup>n</sup> (n &ge; 3) to that of the integral quotient of
     * {@code x/y}, with the sign of {@code x/y}, using C's {@code remquof} (C23 &sect;7.12.10.3).
     * <p>
     * If {@code y} is zero, the value stored is unspecified, and whether a domain error occurs or zero is returned is
     * implementation-defined.
     *
     * @param x   the dividend.
     * @param y   the divisor.
     * @param quo the {@code int} object to store the quotient bits in; must not be {@link MemorySegment#NULL}, and must
     *            have at least 4 bytes, aligned to 4.
     * @return {@code x} REM {@code y}.
     * @throws IllegalArgumentException if {@code quo} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static float remquof(final float x, final float y, final MemorySegment quo) throws Throwable {
        return _remquof(x, y, requireWritableObject(quo, JAVA_INT, "quo"));
    }

    // ---------------------------------------------------------------------------------- 7.12.11 Manipulation functions

    private static double _copysign(final double x, final double y) throws Throwable {
        final double result = (double) _F_copysign.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Produces a value with the magnitude of {@code x} and the sign of {@code y} using C's {@code copysign} (C23
     * &sect;7.12.11.1).
     *
     * @param x the magnitude.
     * @param y the sign.
     * @return a value with the magnitude of {@code x} and the sign of {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static double copysign(final double x, final double y) throws Throwable {
        return _copysign(x, y);
    }

    private static float _copysignf(final float x, final float y) throws Throwable {
        final float result = (float) _F_copysignf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Produces a value with the magnitude of {@code x} and the sign of {@code y} using C's {@code copysignf} (C23
     * &sect;7.12.11.1).
     *
     * @param x the magnitude.
     * @param y the sign.
     * @return a value with the magnitude of {@code x} and the sign of {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static float copysignf(final float x, final float y) throws Throwable {
        return _copysignf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _nan(final MemorySegment tagp) throws Throwable {
        final double result = (double) _F_nan.HANDLE.invokeExact(tagp);
        return result;
    }

    /**
     * Returns a quiet NaN, with content indicated by the null-terminated string {@code tagp}, using C's {@code nan}
     * (C23 &sect;7.12.11.2).
     * <p>
     * {@code nan("n-char-sequence")} is equivalent to {@code strtod("NAN(n-char-sequence)", nullptr)}; {@code nan("")}
     * to {@code strtod("NAN()", nullptr)}; and any other {@code tagp} to {@code strtod("NAN", nullptr)}. The content
     * (payload) is implementation-defined.
     * <p>
     * This is the overload for a string already in native memory; see {@link #nan(Arena, String)} for one taking a Java
     * {@link String}. The terminating null character of {@code tagp} must lie within its bounds.
     *
     * @param tagp a segment holding a null-terminated string; must not be {@link MemorySegment#NULL}.
     * @return a quiet NaN; or zero if quiet NaNs are not supported.
     * @throws IllegalArgumentException if {@code tagp} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static double nan(final MemorySegment tagp) throws Throwable {
        return _nan(requireString(tagp, "tagp"));
    }

    /**
     * Returns a quiet NaN, with content indicated by the null-terminated string {@code tagp}, using C's {@code nan}
     * (C23 &sect;7.12.11.2).
     * <p>
     * {@code nan("n-char-sequence")} is equivalent to {@code strtod("NAN(n-char-sequence)", nullptr)}; {@code nan("")}
     * to {@code strtod("NAN()", nullptr)}; and any other {@code tagp} to {@code strtod("NAN", nullptr)}. The content
     * (payload) is implementation-defined.
     *
     * @param arena an arena for allocating the native copy of {@code tagp}.
     * @param tagp  the string; e.g. {@code ""}, or a sequence of digits and nondigits; encoded as UTF-8.
     * @return a quiet NaN; or zero if quiet NaNs are not supported.
     * @throws Throwable if the invocation fails.
     */
    public static double nan(final Arena arena, final String tagp) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(tagp, "tagp is null");
        return _nan(arena.allocateFrom(tagp));
    }

    /**
     * Returns a quiet NaN, with content indicated by the specified string, using C's {@code nan}
     * (C23 &sect;7.12.11.2).
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #nan(Arena, String)}.
     *
     * @param tagp the string; e.g. {@code ""}, or a sequence of digits and nondigits; encoded as UTF-8.
     * @return a quiet NaN; or zero if quiet NaNs are not supported.
     * @throws Throwable if the invocation fails.
     */
    public static double nan(final String tagp) throws Throwable {
        Objects.requireNonNull(tagp, "tagp is null");
        try (var arena = Arena.ofConfined()) {
            return nan(arena, tagp);
        }
    }

    private static float _nanf(final MemorySegment tagp) throws Throwable {
        final float result = (float) _F_nanf.HANDLE.invokeExact(tagp);
        return result;
    }

    /**
     * Returns a quiet NaN, with content indicated by the null-terminated string {@code tagp}, using C's {@code nanf}
     * (C23 &sect;7.12.11.2).
     * <p>
     * {@code nanf("n-char-sequence")} is equivalent to {@code strtof("NAN(n-char-sequence)", nullptr)};
     * {@code nanf("")} to {@code strtof("NAN()", nullptr)}; and any other {@code tagp} to
     * {@code strtof("NAN", nullptr)}. The content (payload) is implementation-defined.
     * <p>
     * This is the overload for a string already in native memory; see {@link #nanf(Arena, String)} for one taking a
     * Java {@link String}. The terminating null character of {@code tagp} must lie within its bounds.
     *
     * @param tagp a segment holding a null-terminated string; must not be {@link MemorySegment#NULL}.
     * @return a quiet NaN; or zero if quiet NaNs are not supported.
     * @throws IllegalArgumentException if {@code tagp} is {@link MemorySegment#NULL}, or has no null character within
     *                                  its bounds.
     * @throws Throwable                if the invocation fails.
     */
    static float nanf(final MemorySegment tagp) throws Throwable {
        return _nanf(requireString(tagp, "tagp"));
    }

    /**
     * Returns a quiet NaN, with content indicated by the null-terminated string {@code tagp}, using C's {@code nanf}
     * (C23 &sect;7.12.11.2).
     * <p>
     * {@code nanf("n-char-sequence")} is equivalent to {@code strtof("NAN(n-char-sequence)", nullptr)};
     * {@code nanf("")} to {@code strtof("NAN()", nullptr)}; and any other {@code tagp} to
     * {@code strtof("NAN", nullptr)}. The content (payload) is implementation-defined.
     *
     * @param arena an arena for allocating the native copy of {@code tagp}.
     * @param tagp  the string; e.g. {@code ""}, or a sequence of digits and nondigits; encoded as UTF-8.
     * @return a quiet NaN; or zero if quiet NaNs are not supported.
     * @throws Throwable if the invocation fails.
     */
    public static float nanf(final Arena arena, final String tagp) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(tagp, "tagp is null");
        return _nanf(arena.allocateFrom(tagp));
    }

    /**
     * Returns a quiet NaN, with content indicated by the specified string, using C's {@code nanf}
     * (C23 &sect;7.12.11.2).
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #nanf(Arena, String)}.
     *
     * @param tagp the string; e.g. {@code ""}, or a sequence of digits and nondigits; encoded as UTF-8.
     * @return a quiet NaN; or zero if quiet NaNs are not supported.
     * @throws Throwable if the invocation fails.
     */
    public static float nanf(final String tagp) throws Throwable {
        Objects.requireNonNull(tagp, "tagp is null");
        try (var arena = Arena.ofConfined()) {
            return nanf(arena, tagp);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _nextafter(final double x, final double y) throws Throwable {
        final double result = (double) _F_nextafter.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the next representable value after {@code x} in the direction of {@code y} using C's {@code nextafter}
     * (C23 &sect;7.12.11.3).
     * <p>
     * If {@code x} equals {@code y}, {@code y} is returned. A range error occurs if the magnitude of {@code x} is the
     * largest finite value and the result is infinite or not representable. If {@code x != y}, a range error occurs for
     * either subnormal or zero results.
     *
     * @param x the start.
     * @param y the direction.
     * @return the next representable value after {@code x} in the direction of {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static double nextafter(final double x, final double y) throws Throwable {
        return _nextafter(x, y);
    }

    private static float _nextafterf(final float x, final float y) throws Throwable {
        final float result = (float) _F_nextafterf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the next representable value after {@code x} in the direction of {@code y} using C's
     * {@code nextafterf} (C23 &sect;7.12.11.3).
     * <p>
     * If {@code x} equals {@code y}, {@code y} is returned. A range error occurs if the magnitude of {@code x} is the
     * largest finite value and the result is infinite or not representable. If {@code x != y}, a range error occurs for
     * either subnormal or zero results.
     *
     * @param x the start.
     * @param y the direction.
     * @return the next representable value after {@code x} in the direction of {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static float nextafterf(final float x, final float y) throws Throwable {
        return _nextafterf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _nextup(final double x) throws Throwable {
        final double result = (double) _F_nextup.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Determines the next representable value greater than {@code x} using C's {@code nextup} (C23 &sect;7.12.11.5).
     * <p>
     * If {@code x} is the negative number of least magnitude, the result is -0; if {@code x} is zero, the positive
     * number of least magnitude; if {@code x} is the positive number (finite or infinite) of maximum magnitude,
     * {@code x}.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the next representable value greater than {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double nextup(final double x) throws Throwable {
        return _nextup(x);
    }

    private static float _nextupf(final float x) throws Throwable {
        final float result = (float) _F_nextupf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Determines the next representable value greater than {@code x} using C's {@code nextupf} (C23 &sect;7.12.11.5).
     * <p>
     * If {@code x} is the negative number of least magnitude, the result is -0; if {@code x} is zero, the positive
     * number of least magnitude; if {@code x} is the positive number (finite or infinite) of maximum magnitude,
     * {@code x}.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the next representable value greater than {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float nextupf(final float x) throws Throwable {
        return _nextupf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _nextdown(final double x) throws Throwable {
        final double result = (double) _F_nextdown.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Determines the next representable value less than {@code x} using C's {@code nextdown} (C23 &sect;7.12.11.6).
     * <p>
     * If {@code x} is the positive number of least magnitude, the result is +0; if {@code x} is zero, the negative
     * number of least magnitude; if {@code x} is the negative number (finite or infinite) of maximum magnitude,
     * {@code x}.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the next representable value less than {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double nextdown(final double x) throws Throwable {
        return _nextdown(x);
    }

    private static float _nextdownf(final float x) throws Throwable {
        final float result = (float) _F_nextdownf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Determines the next representable value less than {@code x} using C's {@code nextdownf} (C23 &sect;7.12.11.6).
     * <p>
     * If {@code x} is the positive number of least magnitude, the result is +0; if {@code x} is zero, the negative
     * number of least magnitude; if {@code x} is the negative number (finite or infinite) of maximum magnitude,
     * {@code x}.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the next representable value less than {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static float nextdownf(final float x) throws Throwable {
        return _nextdownf(x);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _canonicalize(final MemorySegment cx, final MemorySegment x) throws Throwable {
        final int result = (int) _F_canonicalize.HANDLE.invokeExact(cx, x);
        return result;
    }

    /**
     * Produces a canonical version of the floating-point representation in the object pointed to by {@code x}, and
     * stores it in the object pointed to by {@code cx}, using C's {@code canonicalize} (C23 &sect;7.12.11.7).
     * <p>
     * A signaling NaN is intended to be stored as a canonical quiet NaN. If a canonical result is not produced, the
     * object pointed to by {@code cx} is unchanged. {@code x} and {@code cx} may point to the same object.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param cx the {@code double} object to store the canonical result in; must not be {@link MemorySegment#NULL}, and
     *           must have at least 8 bytes, aligned to 8.
     * @param x  the {@code double} object to canonicalize; must not be {@link MemorySegment#NULL}, and must have at
     *           least 8 bytes, aligned to 8.
     * @return zero if a canonical result is stored; nonzero otherwise.
     * @throws IllegalArgumentException if {@code cx} is {@link MemorySegment#NULL}, too small, or misaligned; or
     *                                  {@code x} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int canonicalize(final MemorySegment cx, final MemorySegment x) throws Throwable {
        return _canonicalize(requireWritableObject(cx, JAVA_DOUBLE, "cx"), requireObject(x, JAVA_DOUBLE, "x"));
    }

    private static int _canonicalizef(final MemorySegment cx, final MemorySegment x) throws Throwable {
        final int result = (int) _F_canonicalizef.HANDLE.invokeExact(cx, x);
        return result;
    }

    /**
     * Produces a canonical version of the floating-point representation in the object pointed to by {@code x}, and
     * stores it in the object pointed to by {@code cx}, using C's {@code canonicalizef} (C23 &sect;7.12.11.7).
     * <p>
     * A signaling NaN is intended to be stored as a canonical quiet NaN. If a canonical result is not produced, the
     * object pointed to by {@code cx} is unchanged. {@code x} and {@code cx} may point to the same object.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param cx the {@code float} object to store the canonical result in; must not be {@link MemorySegment#NULL}, and
     *           must have at least 4 bytes, aligned to 4.
     * @param x  the {@code float} object to canonicalize; must not be {@link MemorySegment#NULL}, and must have at
     *           least 4 bytes, aligned to 4.
     * @return zero if a canonical result is stored; nonzero otherwise.
     * @throws IllegalArgumentException if {@code cx} is {@link MemorySegment#NULL}, too small, or misaligned; or
     *                                  {@code x} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int canonicalizef(final MemorySegment cx, final MemorySegment x) throws Throwable {
        return _canonicalizef(requireWritableObject(cx, JAVA_FLOAT, "cx"), requireObject(x, JAVA_FLOAT, "x"));
    }

    // ----------------------------------------------------- 7.12.12 Maximum, minimum, and positive difference functions

    private static double _fdim(final double x, final double y) throws Throwable {
        final double result = (double) _F_fdim.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the positive difference between {@code x} and {@code y} using C's {@code fdim} (C23 &sect;7.12.12.1).
     * <p>
     * A range error occurs for some finite arguments.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return {@code x - y} if {@code x > y}; +0 otherwise.
     * @throws Throwable if the invocation fails.
     */
    public static double fdim(final double x, final double y) throws Throwable {
        return _fdim(x, y);
    }

    private static float _fdimf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fdimf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the positive difference between {@code x} and {@code y} using C's {@code fdimf} (C23 &sect;7.12.12.1).
     * <p>
     * A range error occurs for some finite arguments.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return {@code x - y} if {@code x > y}; +0 otherwise.
     * @throws Throwable if the invocation fails.
     */
    public static float fdimf(final float x, final float y) throws Throwable {
        return _fdimf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fmax(final double x, final double y) throws Throwable {
        final double result = (double) _F_fmax.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the maximum numeric value of {@code x} and {@code y} using C's {@code fmax} (C23 &sect;7.12.12.2).
     * <p>
     * A quiet NaN argument is treated as missing data: if one argument is a quiet NaN and the other numeric, the
     * numeric value is returned.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the maximum numeric value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static double fmax(final double x, final double y) throws Throwable {
        return _fmax(x, y);
    }

    private static float _fmaxf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fmaxf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the maximum numeric value of {@code x} and {@code y} using C's {@code fmaxf} (C23 &sect;7.12.12.2).
     * <p>
     * A quiet NaN argument is treated as missing data: if one argument is a quiet NaN and the other numeric, the
     * numeric value is returned.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the maximum numeric value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static float fmaxf(final float x, final float y) throws Throwable {
        return _fmaxf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fmin(final double x, final double y) throws Throwable {
        final double result = (double) _F_fmin.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the minimum numeric value of {@code x} and {@code y} using C's {@code fmin} (C23 &sect;7.12.12.3).
     * <p>
     * A quiet NaN argument is treated as missing data: if one argument is a quiet NaN and the other numeric, the
     * numeric value is returned.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the minimum numeric value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static double fmin(final double x, final double y) throws Throwable {
        return _fmin(x, y);
    }

    private static float _fminf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fminf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the minimum numeric value of {@code x} and {@code y} using C's {@code fminf} (C23 &sect;7.12.12.3).
     * <p>
     * A quiet NaN argument is treated as missing data: if one argument is a quiet NaN and the other numeric, the
     * numeric value is returned.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the minimum numeric value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static float fminf(final float x, final float y) throws Throwable {
        return _fminf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fmaximum(final double x, final double y) throws Throwable {
        final double result = (double) _F_fmaximum.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the maximum value of {@code x} and {@code y}, with +0 greater than -0, using C's {@code fmaximum} (C23
     * &sect;7.12.12.4).
     * <p>
     * These differ from the fmaximum_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a NaN
     * argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the maximum value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static double fmaximum(final double x, final double y) throws Throwable {
        return _fmaximum(x, y);
    }

    private static float _fmaximumf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fmaximumf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the maximum value of {@code x} and {@code y}, with +0 greater than -0, using C's {@code fmaximumf}
     * (C23 &sect;7.12.12.4).
     * <p>
     * These differ from the fmaximum_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a NaN
     * argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the maximum value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static float fmaximumf(final float x, final float y) throws Throwable {
        return _fmaximumf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fminimum(final double x, final double y) throws Throwable {
        final double result = (double) _F_fminimum.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the minimum value of {@code x} and {@code y}, with -0 less than +0, using C's {@code fminimum} (C23
     * &sect;7.12.12.5).
     * <p>
     * These differ from the fminimum_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a NaN
     * argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the minimum value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static double fminimum(final double x, final double y) throws Throwable {
        return _fminimum(x, y);
    }

    private static float _fminimumf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fminimumf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the minimum value of {@code x} and {@code y}, with -0 less than +0, using C's {@code fminimumf} (C23
     * &sect;7.12.12.5).
     * <p>
     * These differ from the fminimum_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a NaN
     * argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the minimum value of the arguments.
     * @throws Throwable if the invocation fails.
     */
    public static float fminimumf(final float x, final float y) throws Throwable {
        return _fminimumf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fmaximum_mag(final double x, final double y) throws Throwable {
        final double result = (double) _F_fmaximum_mag.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the argument of maximum magnitude: {@code x} if |{@code x}| &gt; |{@code y}|, {@code y} if |{@code y}|
     * &gt; |{@code x}|, and {@code fmaximum(x, y)} otherwise, using C's {@code fmaximum_mag} (C23 &sect;7.12.12.6).
     * <p>
     * These differ from the fmaximum_mag_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a
     * NaN argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of the argument of maximum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static double fmaximum_mag(final double x, final double y) throws Throwable {
        return _fmaximum_mag(x, y);
    }

    private static float _fmaximum_magf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fmaximum_magf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the argument of maximum magnitude: {@code x} if |{@code x}| &gt; |{@code y}|, {@code y} if |{@code y}|
     * &gt; |{@code x}|, and {@code fmaximum(x, y)} otherwise, using C's {@code fmaximum_magf} (C23 &sect;7.12.12.6).
     * <p>
     * These differ from the fmaximum_mag_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a
     * NaN argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of the argument of maximum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static float fmaximum_magf(final float x, final float y) throws Throwable {
        return _fmaximum_magf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fminimum_mag(final double x, final double y) throws Throwable {
        final double result = (double) _F_fminimum_mag.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the argument of minimum magnitude: {@code x} if |{@code x}| &lt; |{@code y}|, {@code y} if |{@code y}|
     * &lt; |{@code x}|, and {@code fminimum(x, y)} otherwise, using C's {@code fminimum_mag} (C23 &sect;7.12.12.7).
     * <p>
     * These differ from the fminimum_mag_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a
     * NaN argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of the argument of minimum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static double fminimum_mag(final double x, final double y) throws Throwable {
        return _fminimum_mag(x, y);
    }

    private static float _fminimum_magf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fminimum_magf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the argument of minimum magnitude: {@code x} if |{@code x}| &lt; |{@code y}|, {@code y} if |{@code y}|
     * &lt; |{@code x}|, and {@code fminimum(x, y)} otherwise, using C's {@code fminimum_magf} (C23 &sect;7.12.12.7).
     * <p>
     * These differ from the fminimum_mag_num functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5): a
     * NaN argument makes the result a NaN.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of the argument of minimum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static float fminimum_magf(final float x, final float y) throws Throwable {
        return _fminimum_magf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fmaximum_num(final double x, final double y) throws Throwable {
        final double result = (double) _F_fmaximum_num.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the maximum value of the numeric arguments {@code x} and {@code y}, with +0 greater than -0, using C's
     * {@code fmaximum_num} (C23 &sect;7.12.12.8).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fmaximum functions
     * only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the maximum value of the numeric arguments.
     * @throws Throwable if the invocation fails.
     */
    public static double fmaximum_num(final double x, final double y) throws Throwable {
        return _fmaximum_num(x, y);
    }

    private static float _fmaximum_numf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fmaximum_numf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the maximum value of the numeric arguments {@code x} and {@code y}, with +0 greater than -0, using C's
     * {@code fmaximum_numf} (C23 &sect;7.12.12.8).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fmaximum functions
     * only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the maximum value of the numeric arguments.
     * @throws Throwable if the invocation fails.
     */
    public static float fmaximum_numf(final float x, final float y) throws Throwable {
        return _fmaximum_numf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fminimum_num(final double x, final double y) throws Throwable {
        final double result = (double) _F_fminimum_num.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the minimum value of the numeric arguments {@code x} and {@code y}, with -0 less than +0, using C's
     * {@code fminimum_num} (C23 &sect;7.12.12.9).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fminimum functions
     * only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the minimum value of the numeric arguments.
     * @throws Throwable if the invocation fails.
     */
    public static double fminimum_num(final double x, final double y) throws Throwable {
        return _fminimum_num(x, y);
    }

    private static float _fminimum_numf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fminimum_numf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the minimum value of the numeric arguments {@code x} and {@code y}, with -0 less than +0, using C's
     * {@code fminimum_numf} (C23 &sect;7.12.12.9).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fminimum functions
     * only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the minimum value of the numeric arguments.
     * @throws Throwable if the invocation fails.
     */
    public static float fminimum_numf(final float x, final float y) throws Throwable {
        return _fminimum_numf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fmaximum_mag_num(final double x, final double y) throws Throwable {
        final double result = (double) _F_fmaximum_mag_num.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the numeric argument, {@code x} or {@code y}, of maximum magnitude using C's {@code fmaximum_mag_num}
     * (C23 &sect;7.12.12.10).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fmaximum_mag
     * functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of a numeric argument of maximum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static double fmaximum_mag_num(final double x, final double y) throws Throwable {
        return _fmaximum_mag_num(x, y);
    }

    private static float _fmaximum_mag_numf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fmaximum_mag_numf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the numeric argument, {@code x} or {@code y}, of maximum magnitude using C's {@code fmaximum_mag_numf}
     * (C23 &sect;7.12.12.10).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fmaximum_mag
     * functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of a numeric argument of maximum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static float fmaximum_mag_numf(final float x, final float y) throws Throwable {
        return _fmaximum_mag_numf(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _fminimum_mag_num(final double x, final double y) throws Throwable {
        final double result = (double) _F_fminimum_mag_num.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the numeric argument, {@code x} or {@code y}, of minimum magnitude using C's {@code fminimum_mag_num}
     * (C23 &sect;7.12.12.11).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fminimum_mag
     * functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of a numeric argument of minimum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static double fminimum_mag_num(final double x, final double y) throws Throwable {
        return _fminimum_mag_num(x, y);
    }

    private static float _fminimum_mag_numf(final float x, final float y) throws Throwable {
        final float result = (float) _F_fminimum_mag_numf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines the numeric argument, {@code x} or {@code y}, of minimum magnitude using C's {@code fminimum_mag_numf}
     * (C23 &sect;7.12.12.11).
     * <p>
     * If one argument is a number and the other a NaN, the number is returned; these differ from the fminimum_mag
     * functions only in their treatment of NaN arguments (F.10.9.4, F.10.9.5).
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return the value of a numeric argument of minimum magnitude.
     * @throws Throwable if the invocation fails.
     */
    public static float fminimum_mag_numf(final float x, final float y) throws Throwable {
        return _fminimum_mag_numf(x, y);
    }

    // -------------------------------------------------------------------------------------- 7.12.13 Fused multiply-add

    private static double _fma(final double x, final double y, final double z) throws Throwable {
        final double result = (double) _F_fma.HANDLE.invokeExact(x, y, z);
        return result;
    }

    /**
     * Computes ({@code x} &times; {@code y}) + {@code z}, rounded as one ternary operation in the current rounding
     * mode, using C's {@code fma} (C23 &sect;7.12.13.1).
     * <p>
     * A range error occurs for some finite arguments. A domain error occurs for some infinite arguments.
     *
     * @param x the multiplicand.
     * @param y the multiplier.
     * @param z the addend.
     * @return ({@code x} &times; {@code y}) + {@code z}, rounded once.
     * @throws Throwable if the invocation fails.
     */
    public static double fma(final double x, final double y, final double z) throws Throwable {
        return _fma(x, y, z);
    }

    private static float _fmaf(final float x, final float y, final float z) throws Throwable {
        final float result = (float) _F_fmaf.HANDLE.invokeExact(x, y, z);
        return result;
    }

    /**
     * Computes ({@code x} &times; {@code y}) + {@code z}, rounded as one ternary operation in the current rounding
     * mode, using C's {@code fmaf} (C23 &sect;7.12.13.1).
     * <p>
     * A range error occurs for some finite arguments. A domain error occurs for some infinite arguments.
     *
     * @param x the multiplicand.
     * @param y the multiplier.
     * @param z the addend.
     * @return ({@code x} &times; {@code y}) + {@code z}, rounded once.
     * @throws Throwable if the invocation fails.
     */
    public static float fmaf(final float x, final float y, final float z) throws Throwable {
        return _fmaf(x, y, z);
    }

    // ------------------------------------------------------------ 7.12.14 Functions that round result to narrower type

    private static float _fadd(final double x, final double y) throws Throwable {
        final float result = (float) _F_fadd.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes {@code x + y}, computed (as if) to infinite precision and rounded once to {@code float} in the current
     * rounding mode, using C's {@code fadd} (C23 &sect;7.12.14.1).
     * <p>
     * A range error occurs for some finite arguments. A domain error may occur for infinite arguments.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return {@code x + y}, rounded to {@code float}.
     * @throws Throwable if the invocation fails.
     */
    public static float fadd(final double x, final double y) throws Throwable {
        return _fadd(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static float _fsub(final double x, final double y) throws Throwable {
        final float result = (float) _F_fsub.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes {@code x - y}, computed (as if) to infinite precision and rounded once to {@code float} in the current
     * rounding mode, using C's {@code fsub} (C23 &sect;7.12.14.2).
     * <p>
     * A range error occurs for some finite arguments. A domain error may occur for infinite arguments.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return {@code x - y}, rounded to {@code float}.
     * @throws Throwable if the invocation fails.
     */
    public static float fsub(final double x, final double y) throws Throwable {
        return _fsub(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static float _fmul(final double x, final double y) throws Throwable {
        final float result = (float) _F_fmul.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes {@code x} &times; {@code y}, computed (as if) to infinite precision and rounded once to {@code float} in
     * the current rounding mode, using C's {@code fmul} (C23 &sect;7.12.14.3).
     * <p>
     * A range error occurs for some finite arguments. A domain error occurs for one infinite argument and one zero
     * argument.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the first argument.
     * @param y the second argument.
     * @return {@code x} &times; {@code y}, rounded to {@code float}.
     * @throws Throwable if the invocation fails.
     */
    public static float fmul(final double x, final double y) throws Throwable {
        return _fmul(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static float _fdiv(final double x, final double y) throws Throwable {
        final float result = (float) _F_fdiv.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Computes {@code x} &divide; {@code y}, computed (as if) to infinite precision and rounded once to {@code float}
     * in the current rounding mode, using C's {@code fdiv} (C23 &sect;7.12.14.4).
     * <p>
     * A range error occurs for some finite arguments. A domain error occurs for either both arguments infinite or both
     * arguments zero. A pole error occurs for a finite {@code x} and a zero {@code y}.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the dividend.
     * @param y the divisor.
     * @return {@code x} &divide; {@code y}, rounded to {@code float}.
     * @throws Throwable if the invocation fails.
     */
    public static float fdiv(final double x, final double y) throws Throwable {
        return _fdiv(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static float _ffma(final double x, final double y, final double z) throws Throwable {
        final float result = (float) _F_ffma.HANDLE.invokeExact(x, y, z);
        return result;
    }

    /**
     * Computes ({@code x} &times; {@code y}) + {@code z}, computed (as if) to infinite precision and rounded once to
     * {@code float} in the current rounding mode, using C's {@code ffma} (C23 &sect;7.12.14.5).
     * <p>
     * A range error occurs for some finite arguments. A domain error may occur for an infinite argument.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the multiplicand.
     * @param y the multiplier.
     * @param z the addend.
     * @return ({@code x} &times; {@code y}) + {@code z}, rounded to {@code float}.
     * @throws Throwable if the invocation fails.
     */
    public static float ffma(final double x, final double y, final double z) throws Throwable {
        return _ffma(x, y, z);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static float _fsqrt(final double x) throws Throwable {
        final float result = (float) _F_fsqrt.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Computes the square root of {@code x}, computed (as if) to infinite precision and rounded once to {@code float}
     * in the current rounding mode, using C's {@code fsqrt} (C23 &sect;7.12.14.6).
     * <p>
     * A range error occurs for some finite positive arguments. A domain error occurs if the argument is less than zero.
     * <p>
     * New in C23; on a C library without it (e.g. macOS's), throws {@link UnsatisfiedLinkError}.
     *
     * @param x the argument.
     * @return the nonnegative square root of {@code x}, rounded to {@code float}.
     * @throws Throwable if the invocation fails.
     */
    public static float fsqrt(final double x) throws Throwable {
        return _fsqrt(x);
    }

    // ----------------------------------------------------------------------------------- F.10.12 Total order functions

    private static int _totalorder(final MemorySegment x, final MemorySegment y) throws Throwable {
        final int result = (int) _F_totalorder.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines whether the total order relationship of IEC 60559 is true for the ordered pair {@code *x}, {@code *y}
     * using C's {@code totalorder} (C23 &sect;F.10.12.2).
     * <p>
     * It is independent of the rounding direction and raises no floating-point exception, even for a signaling NaN.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param x the first object; must not be {@link MemorySegment#NULL}, and must have at least 8 bytes, aligned to 8.
     * @param y the second object; must not be {@link MemorySegment#NULL}, and must have at least 8 bytes, aligned to 8.
     * @return nonzero if and only if the total order relation is true for {@code *x}, {@code *y}.
     * @throws IllegalArgumentException if {@code x} is {@link MemorySegment#NULL}, too small, or misaligned; or
     *                                  {@code y} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int totalorder(final MemorySegment x, final MemorySegment y) throws Throwable {
        return _totalorder(requireObject(x, JAVA_DOUBLE, "x"), requireObject(y, JAVA_DOUBLE, "y"));
    }

    private static int _totalorderf(final MemorySegment x, final MemorySegment y) throws Throwable {
        final int result = (int) _F_totalorderf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines whether the total order relationship of IEC 60559 is true for the ordered pair {@code *x}, {@code *y}
     * using C's {@code totalorderf} (C23 &sect;F.10.12.2).
     * <p>
     * It is independent of the rounding direction and raises no floating-point exception, even for a signaling NaN.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param x the first object; must not be {@link MemorySegment#NULL}, and must have at least 4 bytes, aligned to 4.
     * @param y the second object; must not be {@link MemorySegment#NULL}, and must have at least 4 bytes, aligned to 4.
     * @return nonzero if and only if the total order relation is true for {@code *x}, {@code *y}.
     * @throws IllegalArgumentException if {@code x} is {@link MemorySegment#NULL}, too small, or misaligned; or
     *                                  {@code y} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int totalorderf(final MemorySegment x, final MemorySegment y) throws Throwable {
        return _totalorderf(requireObject(x, JAVA_FLOAT, "x"), requireObject(y, JAVA_FLOAT, "y"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _totalordermag(final MemorySegment x, final MemorySegment y) throws Throwable {
        final int result = (int) _F_totalordermag.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines whether the total order relationship of IEC 60559 is true for the ordered pair of the magnitudes of
     * {@code *x}, {@code *y} using C's {@code totalordermag} (C23 &sect;F.10.12.3).
     * <p>
     * It is independent of the rounding direction and raises no floating-point exception, even for a signaling NaN.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param x the first object; must not be {@link MemorySegment#NULL}, and must have at least 8 bytes, aligned to 8.
     * @param y the second object; must not be {@link MemorySegment#NULL}, and must have at least 8 bytes, aligned to 8.
     * @return nonzero if and only if the total order relation is true for |{@code *x}|, |{@code *y}|.
     * @throws IllegalArgumentException if {@code x} is {@link MemorySegment#NULL}, too small, or misaligned; or
     *                                  {@code y} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int totalordermag(final MemorySegment x, final MemorySegment y) throws Throwable {
        return _totalordermag(requireObject(x, JAVA_DOUBLE, "x"), requireObject(y, JAVA_DOUBLE, "y"));
    }

    private static int _totalordermagf(final MemorySegment x, final MemorySegment y) throws Throwable {
        final int result = (int) _F_totalordermagf.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Determines whether the total order relationship of IEC 60559 is true for the ordered pair of the magnitudes of
     * {@code *x}, {@code *y} using C's {@code totalordermagf} (C23 &sect;F.10.12.3).
     * <p>
     * It is independent of the rounding direction and raises no floating-point exception, even for a signaling NaN.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param x the first object; must not be {@link MemorySegment#NULL}, and must have at least 4 bytes, aligned to 4.
     * @param y the second object; must not be {@link MemorySegment#NULL}, and must have at least 4 bytes, aligned to 4.
     * @return nonzero if and only if the total order relation is true for |{@code *x}|, |{@code *y}|.
     * @throws IllegalArgumentException if {@code x} is {@link MemorySegment#NULL}, too small, or misaligned; or
     *                                  {@code y} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int totalordermagf(final MemorySegment x, final MemorySegment y) throws Throwable {
        return _totalordermagf(requireObject(x, JAVA_FLOAT, "x"), requireObject(y, JAVA_FLOAT, "y"));
    }

    // --------------------------------------------------------------------------------------- F.10.13 Payload functions

    private static double _getpayload(final MemorySegment x) throws Throwable {
        final double result = (double) _F_getpayload.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the payload of the quiet or signaling NaN {@code *x}, as a positive-signed floating-point integer, using
     * C's {@code getpayload} (C23 &sect;F.10.13.2).
     * <p>
     * If {@code *x} is not a NaN, the result is -1. It raises no floating-point exception, even for a signaling NaN.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param x the {@code double} object holding a NaN; must not be {@link MemorySegment#NULL}, and must have at least
     *          8 bytes, aligned to 8.
     * @return the payload of {@code *x}; -1 if {@code *x} is not a NaN.
     * @throws IllegalArgumentException if {@code x} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static double getpayload(final MemorySegment x) throws Throwable {
        return _getpayload(requireObject(x, JAVA_DOUBLE, "x"));
    }

    private static float _getpayloadf(final MemorySegment x) throws Throwable {
        final float result = (float) _F_getpayloadf.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Extracts the payload of the quiet or signaling NaN {@code *x}, as a positive-signed floating-point integer, using
     * C's {@code getpayloadf} (C23 &sect;F.10.13.2).
     * <p>
     * If {@code *x} is not a NaN, the result is -1. It raises no floating-point exception, even for a signaling NaN.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param x the {@code float} object holding a NaN; must not be {@link MemorySegment#NULL}, and must have at least 4
     *          bytes, aligned to 4.
     * @return the payload of {@code *x}; -1 if {@code *x} is not a NaN.
     * @throws IllegalArgumentException if {@code x} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static float getpayloadf(final MemorySegment x) throws Throwable {
        return _getpayloadf(requireObject(x, JAVA_FLOAT, "x"));
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _setpayload(final MemorySegment res, final double pl) throws Throwable {
        final int result = (int) _F_setpayload.HANDLE.invokeExact(res, pl);
        return result;
    }

    /**
     * Creates a quiet NaN with the payload {@code pl} and a zero sign bit, and stores it in the object pointed to by
     * {@code res}, using C's {@code setpayload} (C23 &sect;F.10.13.3).
     * <p>
     * If {@code pl} is not a floating-point integer representing an admissible payload, {@code *res} is set to +0.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param res the {@code double} object to store the NaN in; must not be {@link MemorySegment#NULL}, and must have
     *            at least 8 bytes, aligned to 8.
     * @param pl  the payload; a nonnegative floating-point integer.
     * @return zero if the NaN was stored; nonzero otherwise (with {@code *res} set to +0).
     * @throws IllegalArgumentException if {@code res} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int setpayload(final MemorySegment res, final double pl) throws Throwable {
        return _setpayload(requireWritableObject(res, JAVA_DOUBLE, "res"), pl);
    }

    private static int _setpayloadf(final MemorySegment res, final float pl) throws Throwable {
        final int result = (int) _F_setpayloadf.HANDLE.invokeExact(res, pl);
        return result;
    }

    /**
     * Creates a quiet NaN with the payload {@code pl} and a zero sign bit, and stores it in the object pointed to by
     * {@code res}, using C's {@code setpayloadf} (C23 &sect;F.10.13.3).
     * <p>
     * If {@code pl} is not a floating-point integer representing an admissible payload, {@code *res} is set to +0.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param res the {@code float} object to store the NaN in; must not be {@link MemorySegment#NULL}, and must have at
     *            least 4 bytes, aligned to 4.
     * @param pl  the payload; a nonnegative floating-point integer.
     * @return zero if the NaN was stored; nonzero otherwise (with {@code *res} set to +0).
     * @throws IllegalArgumentException if {@code res} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int setpayloadf(final MemorySegment res, final float pl) throws Throwable {
        return _setpayloadf(requireWritableObject(res, JAVA_FLOAT, "res"), pl);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static int _setpayloadsig(final MemorySegment res, final double pl) throws Throwable {
        final int result = (int) _F_setpayloadsig.HANDLE.invokeExact(res, pl);
        return result;
    }

    /**
     * Creates a signaling NaN with the payload {@code pl} and a zero sign bit, and stores it in the object pointed to
     * by {@code res}, using C's {@code setpayloadsig} (C23 &sect;F.10.13.4).
     * <p>
     * If {@code pl} is not a floating-point integer representing an admissible payload, {@code *res} is set to +0.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param res the {@code double} object to store the NaN in; must not be {@link MemorySegment#NULL}, and must have
     *            at least 8 bytes, aligned to 8.
     * @param pl  the payload; a nonnegative floating-point integer.
     * @return zero if the NaN was stored; nonzero otherwise (with {@code *res} set to +0).
     * @throws IllegalArgumentException if {@code res} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int setpayloadsig(final MemorySegment res, final double pl) throws Throwable {
        return _setpayloadsig(requireWritableObject(res, JAVA_DOUBLE, "res"), pl);
    }

    private static int _setpayloadsigf(final MemorySegment res, final float pl) throws Throwable {
        final int result = (int) _F_setpayloadsigf.HANDLE.invokeExact(res, pl);
        return result;
    }

    /**
     * Creates a signaling NaN with the payload {@code pl} and a zero sign bit, and stores it in the object pointed to
     * by {@code res}, using C's {@code setpayloadsigf} (C23 &sect;F.10.13.4).
     * <p>
     * If {@code pl} is not a floating-point integer representing an admissible payload, {@code *res} is set to +0.
     * <p>
     * New in C23, in its Annex F; on a C library without it (e.g. macOS's or musl's), throws
     * {@link UnsatisfiedLinkError}.
     *
     * @param res the {@code float} object to store the NaN in; must not be {@link MemorySegment#NULL}, and must have at
     *            least 4 bytes, aligned to 4.
     * @param pl  the payload; a nonnegative floating-point integer.
     * @return zero if the NaN was stored; nonzero otherwise (with {@code *res} set to +0).
     * @throws IllegalArgumentException if {@code res} is {@link MemorySegment#NULL}, too small, or misaligned.
     * @throws Throwable                if the invocation fails.
     */
    public static int setpayloadsigf(final MemorySegment res, final float pl) throws Throwable {
        return _setpayloadsigf(requireWritableObject(res, JAVA_FLOAT, "res"), pl);
    }

    private Cmath() {
        throw new AssertionError("instantiation is not allowed");
    }
}
