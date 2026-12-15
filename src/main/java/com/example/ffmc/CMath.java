package com.example.ffmc;

import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;

import static com.example.ffmc.Libc.downcall;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;

/**
 * Functions from {@code <math.h>}.
 */
public final class CMath {

    private static final MethodHandle SQRT =
            downcall("sqrt", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE));

    private static final MethodHandle POW =
            downcall("pow", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_DOUBLE, JAVA_DOUBLE));

    private CMath() {
    }

    /** {@code double sqrt(double)}. */
    public static double sqrt(double x) {
        try {
            return (double) SQRT.invokeExact(x);
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }

    /** {@code double pow(double, double)}. */
    public static double pow(double x, double y) {
        try {
            return (double) POW.invokeExact(x, y);
        } catch (Throwable t) {
            throw new AssertionError(t);
        }
    }
}
