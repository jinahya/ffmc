package com.github.jinahya.ffmc.math;

/**
 * Functions from {@code <math.h>}.
 * <p>
 * Named after C++'s {@code <cmath>}, as {@code Math} would shadow {@link java.lang.Math}.
 */
public final class Cmath {

    // -----------------------------------------------------------------------------------------------------------------

    private static double _pow(final double x, final double y) throws Throwable {
        final double result = (double) _F_pow.HANDLE.invokeExact(x, y);
        return result;
    }

    /**
     * Returns {@code x} raised to the power {@code y} using C's {@code pow}.
     * <p>
     * A domain or range error sets {@code errno}, or raises a floating-point exception, as {@code math_errhandling}
     * says; neither is observable here.
     *
     * @param x the base.
     * @param y the exponent.
     * @return {@code x} raised to the power {@code y}.
     * @throws Throwable if the invocation fails.
     */
    public static double pow(final double x, final double y) throws Throwable {
        return _pow(x, y);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private static double _sqrt(final double x) throws Throwable {
        final double result = (double) _F_sqrt.HANDLE.invokeExact(x);
        return result;
    }

    /**
     * Returns the nonnegative square root of {@code x} using C's {@code sqrt}.
     *
     * @param x the value; a domain error occurs if negative, with a NaN returned on IEC 60559 platforms.
     * @return the nonnegative square root of {@code x}.
     * @throws Throwable if the invocation fails.
     */
    public static double sqrt(final double x) throws Throwable {
        return _sqrt(x);
    }

    private Cmath() {
        throw new AssertionError("instantiation is not allowed");
    }
}
