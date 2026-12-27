package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.math.macro._M_FP_INT_DOWNWARD;
import com.github.jinahya.ffmc.math.macro._M_FP_INT_TONEAREST;
import com.github.jinahya.ffmc.math.macro._M_FP_INT_TONEARESTFROMZERO;
import com.github.jinahya.ffmc.math.macro._M_FP_INT_TOWARDZERO;
import com.github.jinahya.ffmc.math.macro._M_FP_INT_UPWARD;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class CmathTest {

    private static final double D = 1.0e-12;

    private static final float F = 1.0e-5f;

    private static void available(final String... names) {
        for (final var name : names) {
            assumeTrue(Handles.available(name), () -> name + " is not available");
        }
    }

    private static boolean negativeZero(final double x) {
        return x == 0.0d && Double.doubleToRawLongBits(x) < 0L;
    }

    private static boolean positiveZero(final double x) {
        return x == 0.0d && Double.doubleToRawLongBits(x) == 0L;
    }

    // ----------------------------------------------------------------------------------------------------------- Macro

    @Test
    void Macro() {
        final var libc = Libc.CURRENT;
        if (libc.isPresent() && libc.get() == Libc.GLIBC) {
            assertEquals(0, _M_FP_INT_UPWARD.value());
            assertEquals(1, _M_FP_INT_DOWNWARD.value());
            assertEquals(2, _M_FP_INT_TOWARDZERO.value());
            assertEquals(3, _M_FP_INT_TONEARESTFROMZERO.value());
            assertEquals(4, _M_FP_INT_TONEAREST.value());
        } else {
            assertThrows(UnsupportedOperationException.class, _M_FP_INT_UPWARD::value);
            assertThrows(UnsupportedOperationException.class, _M_FP_INT_DOWNWARD::value);
            assertThrows(UnsupportedOperationException.class, _M_FP_INT_TOWARDZERO::value);
            assertThrows(UnsupportedOperationException.class, _M_FP_INT_TONEARESTFROMZERO::value);
            assertThrows(UnsupportedOperationException.class, _M_FP_INT_TONEAREST::value);
        }
    }

    // ------------------------------------------------------------------------------------------------- 7.12.4 trig

    @Nested
    class Trigonometric {

        @Test
        void acos() throws Throwable {
            assertEquals(Math.PI, Cmath.acos(-1.0), D);
            assertEquals(0.0, Cmath.acos(1.0));
            assertTrue(Double.isNaN(Cmath.acos(2.0))); // domain error
            assertEquals((float) Math.PI, Cmath.acosf(-1.0f), F);
            assertTrue(Float.isNaN(Cmath.acosf(2.0f)));
        }

        @Test
        void asin() throws Throwable {
            assertEquals(Math.PI / 2, Cmath.asin(1.0), D);
            assertTrue(Double.isNaN(Cmath.asin(-2.0)));
            assertEquals((float) (Math.PI / 2), Cmath.asinf(1.0f), F);
        }

        @Test
        void atan() throws Throwable {
            assertEquals(Math.PI / 4, Cmath.atan(1.0), D);
            assertEquals((float) (Math.PI / 4), Cmath.atanf(1.0f), F);
        }

        @Test
        void atan2() throws Throwable {
            assertEquals(Math.PI / 2, Cmath.atan2(1.0, 0.0), D);
            assertEquals(-Math.PI / 2, Cmath.atan2(-1.0, 0.0), D);
            assertEquals(Math.PI, Cmath.atan2(0.0, -1.0), D);
            assertEquals((float) Math.PI, Cmath.atan2f(0.0f, -1.0f), F);
        }

        @Test
        void cos_sin_tan() throws Throwable {
            assertEquals(-1.0, Cmath.cos(Math.PI), D);
            assertEquals(1.0, Cmath.sin(Math.PI / 2), D);
            assertEquals(1.0, Cmath.tan(Math.PI / 4), D);
            assertEquals(-1.0f, Cmath.cosf((float) Math.PI), F);
            assertEquals(1.0f, Cmath.sinf((float) (Math.PI / 2)), F);
            assertEquals(1.0f, Cmath.tanf((float) (Math.PI / 4)), F);
        }

        @Test
        void acospi_asinpi_atanpi_atan2pi() throws Throwable {
            available("acospi", "acospif", "asinpi", "asinpif", "atanpi", "atanpif", "atan2pi", "atan2pif");
            assertEquals(1.0, Cmath.acospi(-1.0), D);
            assertTrue(Double.isNaN(Cmath.acospi(2.0)));
            assertEquals(1.0f, Cmath.acospif(-1.0f), F);
            assertEquals(0.5, Cmath.asinpi(1.0), D);
            assertEquals(0.5f, Cmath.asinpif(1.0f), F);
            assertEquals(0.25, Cmath.atanpi(1.0), D);
            assertEquals(0.25f, Cmath.atanpif(1.0f), F);
            assertEquals(1.0, Cmath.atan2pi(0.0, -1.0), D);
            assertEquals(-0.5f, Cmath.atan2pif(-1.0f, 0.0f), F);
        }

        @Test
        void cospi_sinpi_tanpi() throws Throwable {
            available("cospi", "cospif", "sinpi", "sinpif", "tanpi", "tanpif");
            assertEquals(-1.0, Cmath.cospi(1.0));
            assertEquals(1.0f, Cmath.cospif(2.0f));
            assertEquals(1.0, Cmath.sinpi(0.5));
            assertEquals(0.0f, Cmath.sinpif(1.0f));
            assertEquals(1.0, Cmath.tanpi(0.25), D);
            assertEquals(-1.0f, Cmath.tanpif(-0.25f), F);
        }

        @Test
        void unavailable() {
            assumeTrue(!Handles.available("cospi"));
            assertThrows(UnsatisfiedLinkError.class, () -> Cmath.cospi(1.0));
        }
    }

    // ------------------------------------------------------------------------------------------- 7.12.5 hyperbolic

    @Nested
    class Hyperbolic {

        @Test
        void acosh_asinh_atanh() throws Throwable {
            assertEquals(0.0, Cmath.acosh(1.0));
            assertTrue(Double.isNaN(Cmath.acosh(0.0)));
            assertEquals(0.0f, Cmath.acoshf(1.0f));
            assertEquals(Math.log(1.0 + Math.sqrt(2.0)), Cmath.asinh(1.0), D);
            assertEquals(0.0f, Cmath.asinhf(0.0f));
            assertEquals(Double.POSITIVE_INFINITY, Cmath.atanh(1.0)); // pole error
            assertEquals(0.5 * Math.log(3.0), Cmath.atanh(0.5), D);
            assertEquals((float) (0.5 * Math.log(3.0)), Cmath.atanhf(0.5f), F);
        }

        @Test
        void cosh_sinh_tanh() throws Throwable {
            assertEquals(Math.cosh(1.0), Cmath.cosh(1.0), D);
            assertEquals(Double.POSITIVE_INFINITY, Cmath.cosh(1000.0)); // range error
            assertEquals((float) Math.cosh(1.0), Cmath.coshf(1.0f), F);
            assertEquals(Math.sinh(1.0), Cmath.sinh(1.0), D);
            assertEquals((float) Math.sinh(1.0), Cmath.sinhf(1.0f), F);
            assertEquals(Math.tanh(1.0), Cmath.tanh(1.0), D);
            assertEquals((float) Math.tanh(1.0), Cmath.tanhf(1.0f), F);
        }
    }

    // ---------------------------------------------------------------------------------------- 7.12.6 exp and log

    @Nested
    class ExponentialAndLogarithmic {

        @Test
        void exp_exp2_expm1() throws Throwable {
            assertEquals(Math.E, Cmath.exp(1.0), D);
            assertEquals(Double.POSITIVE_INFINITY, Cmath.exp(1000.0)); // range error
            assertEquals((float) Math.E, Cmath.expf(1.0f), F);
            assertEquals(1024.0, Cmath.exp2(10.0));
            assertEquals(0.5f, Cmath.exp2f(-1.0f));
            assertEquals(Math.expm1(1.0e-10), Cmath.expm1(1.0e-10), 1.0e-20);
            assertEquals(0.0f, Cmath.expm1f(0.0f));
        }

        @Test
        void exp10() throws Throwable {
            available("exp10", "exp10f");
            // not required to be correctly rounded; e.g. glibc 2.34 returns 1000.0000000000001
            assertEquals(1000.0, Cmath.exp10(3.0), Math.ulp(1000.0));
            assertEquals(100.0f, Cmath.exp10f(2.0f), Math.ulp(100.0f));
        }

        @Test
        void exp10m1_exp2m1() throws Throwable {
            available("exp10m1", "exp10m1f", "exp2m1", "exp2m1f");
            assertEquals(99.0, Cmath.exp10m1(2.0));
            assertEquals(9.0f, Cmath.exp10m1f(1.0f));
            assertEquals(7.0, Cmath.exp2m1(3.0));
            assertEquals(-0.5f, Cmath.exp2m1f(-1.0f));
        }

        @Test
        void frexp() throws Throwable {
            try (var arena = Arena.ofConfined()) {
                final var p = arena.allocate(JAVA_INT);
                assertEquals(0.75, Cmath.frexp(6.0, p));
                assertEquals(3, p.get(JAVA_INT, 0L));
                assertEquals(0.5f, Cmath.frexpf(1.0f, p));
                assertEquals(1, p.get(JAVA_INT, 0L));
                assertEquals(0.0, Cmath.frexp(0.0, p));
                assertEquals(0, p.get(JAVA_INT, 0L));
                // checks
                assertThrows(IllegalArgumentException.class, () -> Cmath.frexp(1.0, MemorySegment.NULL));
                assertThrows(NullPointerException.class, () -> Cmath.frexp(1.0, null));
                assertThrows(IllegalArgumentException.class, () -> Cmath.frexpf(1.0f, arena.allocate(2L)));
                final var misaligned = arena.allocate(8L, 8L).asSlice(1L, 4L);
                assertThrows(IllegalArgumentException.class, () -> Cmath.frexp(1.0, misaligned));
            }
        }

        @Test
        void ilogb_ldexp_logb() throws Throwable {
            assertEquals(3, Cmath.ilogb(8.0));
            assertEquals(-1, Cmath.ilogbf(0.5f));
            assertEquals(Integer.MAX_VALUE, Cmath.ilogb(Double.POSITIVE_INFINITY));
            assertEquals(24.0, Cmath.ldexp(3.0, 3));
            assertEquals(0.75f, Cmath.ldexpf(3.0f, -2));
            assertEquals(3.0, Cmath.logb(8.0));
            assertEquals(-1074.0, Cmath.logb(Double.MIN_VALUE));
            assertEquals(Double.NEGATIVE_INFINITY, Cmath.logb(0.0)); // pole error
            assertEquals(-1.0f, Cmath.logbf(0.5f));
        }

        @Test
        void llogb() throws Throwable {
            available("llogb", "llogbf");
            assertEquals(3L, Cmath.llogb(8.0));
            assertEquals(-1L, Cmath.llogbf(0.5f));
            assertEquals(Long.MAX_VALUE, Cmath.llogb(Double.NEGATIVE_INFINITY));
        }

        @Test
        void log_log10_log2_log1p() throws Throwable {
            assertEquals(1.0, Cmath.log(Math.E), D);
            assertTrue(Double.isNaN(Cmath.log(-1.0))); // domain error
            assertEquals(Double.NEGATIVE_INFINITY, Cmath.log(0.0)); // pole error
            assertEquals(1.0f, Cmath.logf((float) Math.E), F);
            assertEquals(3.0, Cmath.log10(1000.0));
            assertEquals(-1.0f, Cmath.log10f(0.1f), F);
            assertEquals(10.0, Cmath.log2(1024.0));
            assertEquals(3.0f, Cmath.log2f(8.0f));
            assertEquals(Math.log1p(1.0e-10), Cmath.log1p(1.0e-10), 1.0e-20);
            assertEquals(Double.NEGATIVE_INFINITY, Cmath.log1p(-1.0));
            assertEquals(0.0f, Cmath.log1pf(0.0f));
        }

        @Test
        void logp1_log10p1_log2p1() throws Throwable {
            available("logp1", "logp1f", "log10p1", "log10p1f", "log2p1", "log2p1f");
            assertEquals(Math.log1p(1.0e-10), Cmath.logp1(1.0e-10), 1.0e-20);
            assertEquals(1.0f, Cmath.logp1f((float) (Math.E - 1.0)), F);
            assertEquals(2.0, Cmath.log10p1(99.0), D);
            assertEquals(1.0f, Cmath.log10p1f(9.0f), F);
            assertEquals(3.0, Cmath.log2p1(7.0), D);
            assertTrue(Float.isNaN(Cmath.log2p1f(-2.0f))); // domain error
        }

        @Test
        void modf() throws Throwable {
            try (var arena = Arena.ofConfined()) {
                final var iptr = arena.allocate(JAVA_DOUBLE);
                assertEquals(-0.5, Cmath.modf(-3.5, iptr));
                assertEquals(-3.0, iptr.get(JAVA_DOUBLE, 0L));
                final var iptrf = arena.allocate(JAVA_FLOAT);
                assertEquals(0.25f, Cmath.modff(2.25f, iptrf));
                assertEquals(2.0f, iptrf.get(JAVA_FLOAT, 0L));
                assertThrows(IllegalArgumentException.class, () -> Cmath.modf(1.0, MemorySegment.NULL));
                assertThrows(IllegalArgumentException.class, () -> Cmath.modf(1.0, arena.allocate(JAVA_FLOAT)));
            }
        }

        @Test
        void scalbn_scalbln() throws Throwable {
            assertEquals(24.0, Cmath.scalbn(3.0, 3));
            assertEquals(0.75f, Cmath.scalbnf(3.0f, -2));
            assertEquals(24.0, Cmath.scalbln(3.0, 3L));
            assertEquals(Double.POSITIVE_INFINITY, Cmath.scalbln(1.0, 100000L)); // range error
            assertEquals(0.75f, Cmath.scalblnf(3.0f, -2L));
        }
    }

    // ------------------------------------------------------------------------------------- 7.12.7 power and abs

    @Nested
    class PowerAndAbsoluteValue {

        @Test
        void cbrt_fabs_hypot() throws Throwable {
            assertEquals(-3.0, Cmath.cbrt(-27.0), D);
            assertEquals(2.0f, Cmath.cbrtf(8.0f), F);
            assertEquals(1.5, Cmath.fabs(-1.5));
            assertTrue(positiveZero(Cmath.fabs(-0.0)));
            assertEquals(1.5f, Cmath.fabsf(-1.5f));
            assertEquals(5.0, Cmath.hypot(3.0, 4.0));
            assertEquals(Double.POSITIVE_INFINITY, Cmath.hypot(Double.NaN, Double.NEGATIVE_INFINITY));
            assertEquals(13.0f, Cmath.hypotf(5.0f, 12.0f));
        }

        @Test
        void pow_sqrt() throws Throwable {
            assertEquals(1024.0, Cmath.pow(2.0, 10.0));
            assertEquals(1.0, Cmath.pow(0.0, 0.0));
            assertTrue(Double.isNaN(Cmath.pow(-8.0, 1.0 / 3.0))); // domain error
            assertEquals(0.125f, Cmath.powf(2.0f, -3.0f));
            assertEquals(3.0, Cmath.sqrt(9.0));
            assertTrue(Double.isNaN(Cmath.sqrt(-1.0))); // domain error
            assertEquals(1.5f, Cmath.sqrtf(2.25f));
        }

        @Test
        void compoundn_pown_rootn() throws Throwable {
            available("compoundn", "compoundnf", "pown", "pownf", "rootn", "rootnf");
            assertEquals(1.21, Cmath.compoundn(0.1, 2L), D);
            assertEquals(8.0f, Cmath.compoundnf(1.0f, 3L));
            assertEquals(-8.0, Cmath.pown(-2.0, 3L));
            assertEquals(0.25f, Cmath.pownf(2.0f, -2L));
            assertEquals(-3.0, Cmath.rootn(-27.0, 3L), D);
            assertTrue(Double.isNaN(Cmath.rootn(-4.0, 2L))); // domain error
            assertEquals(2.0f, Cmath.rootnf(16.0f, 4L), F);
        }

        @Test
        void powr() throws Throwable {
            available("powr", "powrf");
            assertEquals(8.0, Cmath.powr(2.0, 3.0), D); // the first argument is the base
            assertTrue(Double.isNaN(Cmath.powr(-2.0, 2.0))); // domain error
            assertEquals(9.0f, Cmath.powrf(3.0f, 2.0f), F);
        }

        @Test
        void rsqrt() throws Throwable {
            available("rsqrt", "rsqrtf");
            assertEquals(0.5, Cmath.rsqrt(4.0));
            assertEquals(Double.POSITIVE_INFINITY, Cmath.rsqrt(0.0)); // pole error
            assertEquals(0.25f, Cmath.rsqrtf(16.0f));
        }
    }

    // ------------------------------------------------------------------------------------------ 7.12.8 erf, gamma

    @Nested
    class ErrorAndGamma {

        @Test
        void erf_erfc() throws Throwable {
            assertEquals(0.0, Cmath.erf(0.0));
            assertEquals(1.0, Cmath.erf(10.0));
            assertEquals(-1.0f, Cmath.erff(-10.0f));
            assertEquals(1.0, Cmath.erfc(0.0));
            assertEquals(2.0f, Cmath.erfcf(-10.0f));
        }

        @Test
        void lgamma_tgamma() throws Throwable {
            assertEquals(Math.log(24.0), Cmath.lgamma(5.0), D);
            assertEquals(Double.POSITIVE_INFINITY, Cmath.lgamma(0.0)); // pole error
            assertEquals((float) Math.log(6.0), Cmath.lgammaf(4.0f), F);
            assertEquals(24.0, Cmath.tgamma(5.0), D);
            assertEquals(6.0f, Cmath.tgammaf(4.0f), F);
        }
    }

    // --------------------------------------------------------------------------------------- 7.12.9 nearest integer

    @Nested
    class NearestInteger {

        @Test
        void ceil_floor_trunc_round() throws Throwable {
            assertEquals(2.0, Cmath.ceil(1.5));
            assertEquals(-1.0f, Cmath.ceilf(-1.5f));
            assertEquals(1.0, Cmath.floor(1.5));
            assertEquals(-2.0f, Cmath.floorf(-1.5f));
            assertEquals(-1.0, Cmath.trunc(-1.5));
            assertEquals(1.0f, Cmath.truncf(1.5f));
            assertEquals(3.0, Cmath.round(2.5));
            assertEquals(-3.0f, Cmath.roundf(-2.5f));
        }

        @Test
        void nearbyint_rint() throws Throwable { // in the default rounding direction, to nearest even
            assertEquals(2.0, Cmath.nearbyint(2.5));
            assertEquals(4.0f, Cmath.nearbyintf(3.5f));
            assertEquals(2.0, Cmath.rint(2.5));
            assertEquals(-4.0f, Cmath.rintf(-3.5f));
        }

        @Test
        void lrint_llrint_lround_llround() throws Throwable {
            assertEquals(2L, Cmath.lrint(2.5));
            assertEquals(-4L, Cmath.lrintf(-3.5f));
            assertEquals(2L, Cmath.llrint(2.5));
            assertEquals(1L << 40, Cmath.llrintf((float) (1L << 40)));
            assertEquals(3L, Cmath.lround(2.5));
            assertEquals(-4L, Cmath.lroundf(-3.5f));
            assertEquals(3L, Cmath.llround(2.5));
            assertEquals(-(1L << 40), Cmath.llroundf((float) -(1L << 40)));
        }

        @Test
        void roundeven() throws Throwable {
            available("roundeven", "roundevenf");
            assertEquals(2.0, Cmath.roundeven(2.5));
            assertEquals(4.0f, Cmath.roundevenf(3.5f));
        }

        @Test
        void fromfp() throws Throwable {
            available("fromfp", "fromfpf", "ufromfp", "ufromfpf", "fromfpx", "fromfpxf", "ufromfpx", "ufromfpxf");
            if (com.github.jinahya.ffmc.internal.Libc.glibcOlderThan(2, 43)) {
                // their handles throw instead of calling the older functions, which return an integer
                assertThrows(UnsatisfiedLinkError.class, () -> Cmath.fromfp(2.1, 0, 32L));
                assertThrows(UnsatisfiedLinkError.class, () -> Cmath.ufromfpxf(2.1f, 0, 32L));
                return;
            }
            final int upward = _M_FP_INT_UPWARD.value();
            final int downward = _M_FP_INT_DOWNWARD.value();
            final int towardzero = _M_FP_INT_TOWARDZERO.value();
            final int nearestfromzero = _M_FP_INT_TONEARESTFROMZERO.value();
            final int nearest = _M_FP_INT_TONEAREST.value();
            assertEquals(3.0, Cmath.fromfp(2.1, upward, 32L));
            assertEquals(2.0f, Cmath.fromfpf(2.9f, downward, 32L));
            assertEquals(-2.0, Cmath.fromfp(-2.9, towardzero, 32L));
            assertEquals(3.0, Cmath.fromfp(2.5, nearestfromzero, 32L));
            assertEquals(2.0, Cmath.fromfp(2.5, nearest, 32L));
            assertTrue(Double.isNaN(Cmath.fromfp(128.0, nearest, 8L))); // domain error; out of [-128, 127]
            assertTrue(Double.isNaN(Cmath.fromfp(1.0, nearest, 0L))); // domain error; zero width
            assertEquals(255.0, Cmath.ufromfp(255.0, nearest, 8L));
            assertTrue(Double.isNaN(Cmath.ufromfp(-3.0, upward, 32L))); // domain error
            assertEquals(3.0f, Cmath.ufromfpf(2.1f, upward, 0xFFFFFFFFL));
            assertEquals(-3.0, Cmath.fromfpx(-2.1, downward, 32L));
            assertEquals(2.0f, Cmath.fromfpxf(2.1f, towardzero, 32L));
            assertEquals(3.0, Cmath.ufromfpx(2.1, upward, 32L));
            assertEquals(2.0f, Cmath.ufromfpxf(2.5f, nearest, 32L));
        }

        @Test
        void fromfp_width() {
            assertThrows(IllegalArgumentException.class, () -> Cmath.fromfp(1.0, 0, -1L));
            assertThrows(IllegalArgumentException.class, () -> Cmath.ufromfpf(1.0f, 0, 0x100000000L));
            assertThrows(IllegalArgumentException.class, () -> Cmath.fromfpx(1.0, 0, Long.MIN_VALUE));
            assertThrows(IllegalArgumentException.class, () -> Cmath.ufromfpxf(1.0f, 0, Long.MAX_VALUE));
        }
    }

    // ------------------------------------------------------------------------------------------ 7.12.10 remainder

    @Nested
    class Remainder {

        @Test
        void fmod_remainder() throws Throwable {
            assertEquals(1.0, Cmath.fmod(7.0, 3.0));
            assertEquals(-1.0f, Cmath.fmodf(-7.0f, 3.0f));
            assertEquals(1.0, Cmath.remainder(7.0, 3.0));
            assertEquals(-1.0f, Cmath.remainderf(5.0f, 3.0f));
        }

        @Test
        void remquo() throws Throwable {
            try (var arena = Arena.ofConfined()) {
                final var quo = arena.allocate(JAVA_INT);
                assertEquals(1.0, Cmath.remquo(7.0, 3.0, quo));
                assertEquals(2, quo.get(JAVA_INT, 0L) & 0x7);
                assertEquals(-1.0f, Cmath.remquof(5.0f, 3.0f, quo));
                assertEquals(2, quo.get(JAVA_INT, 0L) & 0x7);
                assertEquals(-1.0, Cmath.remquo(-7.0, -3.0, quo));
                assertEquals(2, quo.get(JAVA_INT, 0L));
                assertThrows(IllegalArgumentException.class, () -> Cmath.remquo(1.0, 1.0, MemorySegment.NULL));
                assertThrows(IllegalArgumentException.class, () -> Cmath.remquof(1.0f, 1.0f, arena.allocate(1L)));
            }
        }
    }

    // --------------------------------------------------------------------------------------- 7.12.11 manipulation

    @Nested
    class Manipulation {

        @Test
        void copysign() throws Throwable {
            assertEquals(-2.0, Cmath.copysign(2.0, -0.0));
            assertEquals(2.0f, Cmath.copysignf(-2.0f, 1.0f));
        }

        @Test
        void nan() throws Throwable {
            try (var arena = Arena.ofConfined()) {
                assertTrue(Double.isNaN(Cmath.nan(arena, "")));
                assertTrue(Double.isNaN(Cmath.nan(arena, "123")));
                assertTrue(Float.isNaN(Cmath.nanf(arena, "")));
                assertTrue(Double.isNaN(Cmath.nan("")));
                assertTrue(Double.isNaN(Cmath.nan("123")));
                assertTrue(Float.isNaN(Cmath.nanf("123")));
                assertThrows(NullPointerException.class, () -> Cmath.nan((String) null));
                assertThrows(NullPointerException.class, () -> Cmath.nanf((String) null));
                assertTrue(Double.isNaN(Cmath.nan(arena.allocateFrom("1"))));
                assertTrue(Float.isNaN(Cmath.nanf(arena.allocateFrom("1"))));
                // checks
                assertThrows(NullPointerException.class, () -> Cmath.nan(null, ""));
                assertThrows(NullPointerException.class, () -> Cmath.nan(arena, null));
                assertThrows(IllegalArgumentException.class, () -> Cmath.nan(MemorySegment.NULL));
                final var unterminated = arena.allocate(2L).fill((byte) '1');
                assertThrows(IllegalArgumentException.class, () -> Cmath.nan(unterminated));
                assertThrows(IllegalArgumentException.class, () -> Cmath.nanf(unterminated));
            }
        }

        @Test
        void nextafter() throws Throwable {
            assertEquals(Math.nextUp(1.0), Cmath.nextafter(1.0, 2.0));
            assertEquals(2.0, Cmath.nextafter(2.0, 2.0));
            assertEquals(Double.MIN_VALUE, Cmath.nextafter(0.0, 1.0));
            assertEquals(Math.nextDown(1.0f), Cmath.nextafterf(1.0f, 0.0f));
        }

        @Test
        void nextup_nextdown() throws Throwable {
            available("nextup", "nextupf", "nextdown", "nextdownf");
            assertEquals(Math.nextUp(1.0), Cmath.nextup(1.0));
            assertEquals(Double.MIN_VALUE, Cmath.nextup(0.0));
            assertTrue(negativeZero(Cmath.nextup(-Double.MIN_VALUE)));
            assertEquals(Math.nextUp(1.0f), Cmath.nextupf(1.0f));
            assertEquals(Math.nextDown(1.0), Cmath.nextdown(1.0));
            assertEquals(-Double.MIN_VALUE, Cmath.nextdown(0.0));
            assertEquals(Math.nextDown(1.0f), Cmath.nextdownf(1.0f));
        }

        @Test
        void canonicalize() throws Throwable {
            try (var arena = Arena.ofConfined()) {
                final var cx = arena.allocate(JAVA_DOUBLE);
                final var x = arena.allocateFrom(JAVA_DOUBLE, 1.5);
                assertThrows(IllegalArgumentException.class, () -> Cmath.canonicalize(MemorySegment.NULL, x));
                assertThrows(IllegalArgumentException.class, () -> Cmath.canonicalize(cx, MemorySegment.NULL));
                assertThrows(IllegalArgumentException.class,
                             () -> Cmath.canonicalize(cx, arena.allocate(JAVA_FLOAT)));
                available("canonicalize", "canonicalizef");
                assertEquals(0, Cmath.canonicalize(cx, x));
                assertEquals(1.5, cx.get(JAVA_DOUBLE, 0L));
                final var cxf = arena.allocate(JAVA_FLOAT);
                assertEquals(0, Cmath.canonicalizef(cxf, arena.allocateFrom(JAVA_FLOAT, -2.5f)));
                assertEquals(-2.5f, cxf.get(JAVA_FLOAT, 0L));
                assertEquals(0, Cmath.canonicalize(x, x)); // may point to the same object
                assertEquals(1.5, x.get(JAVA_DOUBLE, 0L));
            }
        }
    }

    // ---------------------------------------------------------------------------------------- 7.12.12 max, min, dim

    @Nested
    class MaximumMinimumAndPositiveDifference {

        @Test
        void fdim_fmax_fmin() throws Throwable {
            assertEquals(2.0, Cmath.fdim(5.0, 3.0));
            assertTrue(positiveZero(Cmath.fdim(3.0, 5.0)));
            assertEquals(0.0f, Cmath.fdimf(3.0f, 5.0f));
            assertEquals(5.0, Cmath.fmax(5.0, 3.0));
            assertEquals(1.0, Cmath.fmax(Double.NaN, 1.0)); // a NaN is missing data
            assertEquals(5.0f, Cmath.fmaxf(3.0f, 5.0f));
            assertEquals(3.0, Cmath.fmin(5.0, 3.0));
            assertEquals(1.0f, Cmath.fminf(1.0f, Float.NaN));
        }

        @Test
        void fmaximum_fminimum() throws Throwable {
            available("fmaximum", "fmaximumf", "fminimum", "fminimumf");
            assertTrue(positiveZero(Cmath.fmaximum(-0.0, 0.0)));
            assertTrue(Double.isNaN(Cmath.fmaximum(Double.NaN, 1.0)));
            assertEquals(2.0f, Cmath.fmaximumf(1.0f, 2.0f));
            assertTrue(negativeZero(Cmath.fminimum(0.0, -0.0)));
            assertTrue(Float.isNaN(Cmath.fminimumf(1.0f, Float.NaN)));
        }

        @Test
        void fmaximum_mag_fminimum_mag() throws Throwable {
            available("fmaximum_mag", "fmaximum_magf", "fminimum_mag", "fminimum_magf");
            assertEquals(-3.0, Cmath.fmaximum_mag(-3.0, 2.0));
            assertEquals(3.0f, Cmath.fmaximum_magf(-3.0f, 3.0f));
            assertTrue(Double.isNaN(Cmath.fmaximum_mag(Double.NaN, 1.0)));
            assertEquals(2.0, Cmath.fminimum_mag(-3.0, 2.0));
            assertEquals(-3.0f, Cmath.fminimum_magf(-3.0f, 3.0f));
        }

        @Test
        void fmaximum_num_fminimum_num() throws Throwable {
            available("fmaximum_num", "fmaximum_numf", "fminimum_num", "fminimum_numf");
            assertEquals(1.0, Cmath.fmaximum_num(Double.NaN, 1.0));
            assertTrue(positiveZero(Cmath.fmaximum_num(-0.0, 0.0)));
            assertEquals(2.0f, Cmath.fmaximum_numf(1.0f, 2.0f));
            assertEquals(1.0, Cmath.fminimum_num(1.0, Double.NaN));
            assertEquals(1.0f, Cmath.fminimum_numf(1.0f, 2.0f));
        }

        @Test
        void fmaximum_mag_num_fminimum_mag_num() throws Throwable {
            available("fmaximum_mag_num", "fmaximum_mag_numf", "fminimum_mag_num", "fminimum_mag_numf");
            assertEquals(-3.0, Cmath.fmaximum_mag_num(-3.0, Double.NaN));
            assertEquals(-3.0f, Cmath.fmaximum_mag_numf(-3.0f, 2.0f));
            assertEquals(2.0, Cmath.fminimum_mag_num(Double.NaN, 2.0));
            assertEquals(2.0f, Cmath.fminimum_mag_numf(-3.0f, 2.0f));
        }
    }

    // -------------------------------------------------------------------------------------------------- 7.12.13 fma

    @Test
    void fma() throws Throwable {
        assertEquals(7.0, Cmath.fma(2.0, 3.0, 1.0));
        final double a = 1.0 + Math.ulp(1.0);
        assertEquals(Math.fma(a, a, -1.0), Cmath.fma(a, a, -1.0)); // rounded once
        assertNotEquals(0.0, Cmath.fma(a, a, -(a * a)));
        assertEquals(7.0f, Cmath.fmaf(2.0f, 3.0f, 1.0f));
    }

    // --------------------------------------------------------------------------------------------- 7.12.14 narrowing

    @Nested
    class RoundResultToNarrowerType {

        @Test
        void fadd_fsub_fmul_fdiv() throws Throwable {
            available("fadd", "fsub", "fmul", "fdiv");
            assertEquals(1.0f, Cmath.fadd(1.0, 1.0e-10));
            assertEquals(3.0f, Cmath.fadd(1.0, 2.0));
            assertEquals(-1.0f, Cmath.fsub(1.0, 2.0));
            assertEquals(6.0f, Cmath.fmul(2.0, 3.0));
            assertEquals(Float.POSITIVE_INFINITY, Cmath.fmul(1.0e30, 1.0e30)); // range error
            assertEquals((float) (1.0 / 3.0), Cmath.fdiv(1.0, 3.0));
            assertEquals(Float.POSITIVE_INFINITY, Cmath.fdiv(1.0, 0.0)); // pole error
        }

        @Test
        void ffma_fsqrt() throws Throwable {
            available("ffma", "fsqrt");
            assertEquals(7.0f, Cmath.ffma(2.0, 3.0, 1.0));
            assertEquals(1.5f, Cmath.fsqrt(2.25));
            assertTrue(Float.isNaN(Cmath.fsqrt(-1.0))); // domain error
        }
    }

    // --------------------------------------------------------------------------------------------- F.10.12 totalorder

    @Test
    void totalorder() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var nz = arena.allocateFrom(JAVA_DOUBLE, -0.0);
            final var pz = arena.allocateFrom(JAVA_DOUBLE, 0.0);
            assertThrows(IllegalArgumentException.class, () -> Cmath.totalorder(MemorySegment.NULL, pz));
            assertThrows(IllegalArgumentException.class, () -> Cmath.totalordermag(nz, arena.allocate(4L)));
            available("totalorder", "totalorderf", "totalordermag", "totalordermagf");
            if (com.github.jinahya.ffmc.internal.Libc.glibcOlderThan(2, 31)) {
                // their handles throw instead of passing pointers to the older by-value functions
                assertThrows(UnsatisfiedLinkError.class, () -> Cmath.totalorder(nz, pz));
                assertThrows(UnsatisfiedLinkError.class, () -> Cmath.totalordermagf(nz, pz));
                return;
            }
            assertNotEquals(0, Cmath.totalorder(nz, pz));
            assertEquals(0, Cmath.totalorder(pz, nz));
            final var n = arena.allocateFrom(JAVA_FLOAT, -2.0f);
            final var p = arena.allocateFrom(JAVA_FLOAT, 1.0f);
            assertNotEquals(0, Cmath.totalorderf(n, p));
            assertEquals(0, Cmath.totalordermagf(n, p));
            assertNotEquals(0, Cmath.totalordermagf(p, n));
            assertNotEquals(0, Cmath.totalordermag(nz, pz));
            assertNotEquals(0, Cmath.totalordermag(pz, nz)); // equal magnitudes
        }
    }

    // ------------------------------------------------------------------------------------------- F.10.13 payload

    @Test
    void payload() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var res = arena.allocate(JAVA_DOUBLE);
            assertThrows(IllegalArgumentException.class, () -> Cmath.setpayload(MemorySegment.NULL, 1.0));
            assertThrows(IllegalArgumentException.class, () -> Cmath.getpayloadf(MemorySegment.NULL));
            available("getpayload", "getpayloadf", "setpayload", "setpayloadf", "setpayloadsig", "setpayloadsigf");
            assertEquals(0, Cmath.setpayload(res, 42.0));
            assertTrue(Double.isNaN(res.get(JAVA_DOUBLE, 0L)));
            assertEquals(42.0, Cmath.getpayload(res));
            assertNotEquals(0, Cmath.setpayload(res, 0.5)); // not an integer
            assertTrue(positiveZero(res.get(JAVA_DOUBLE, 0L)));
            assertEquals(-1.0, Cmath.getpayload(res)); // not a NaN
            assertEquals(0, Cmath.setpayloadsig(res, 7.0));
            assertTrue(Double.isNaN(res.get(JAVA_DOUBLE, 0L)));
            assertEquals(7.0, Cmath.getpayload(res));
            final var resf = arena.allocate(JAVA_FLOAT);
            assertEquals(0, Cmath.setpayloadf(resf, 3.0f));
            assertEquals(3.0f, Cmath.getpayloadf(resf));
            assertEquals(0, Cmath.setpayloadsigf(resf, 5.0f));
            assertEquals(5.0f, Cmath.getpayloadf(resf));
        }
    }
}
