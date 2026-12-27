package com.github.jinahya.ffmc.inttypes;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.inttypes.function._F_imaxabs;
import com.github.jinahya.ffmc.inttypes.function._F_imaxdiv;
import com.github.jinahya.ffmc.inttypes.function._F_strtoimax;
import com.github.jinahya.ffmc.inttypes.function._F_strtoumax;
import com.github.jinahya.ffmc.inttypes.function._F_wcstoimax;
import com.github.jinahya.ffmc.inttypes.function._F_wcstoumax;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.util.Objects;

import static com.github.jinahya.ffmc.internal.Segments.requireBytes;
import static com.github.jinahya.ffmc.internal.Segments.requireNonNULL;
import static com.github.jinahya.ffmc.internal.Segments.requireString;

/**
 * Functions from {@code <inttypes.h>}; those for the greatest-width integer types, {@code intmax_t} and
 * {@code uintmax_t}.
 * <p>
 * {@code intmax_t} and {@code uintmax_t} are 8 bytes ({@code long}) on 64-bit glibc, musl, and macOS, as measured with
 * {@code sizeof} on aarch64 (and on x86_64 for glibc and musl); they are bound as Java's {@code long}, a
 * {@code uintmax_t} as its bits.
 * <p>
 * Not bound: the format macros ({@code PRId64}, {@code PRIxMAX}, {@code SCNd32}, ...), which expand to string
 * literals of conversion specifiers, have no symbols, and are only meaningful when concatenated with a format string
 * at compile time; write the specifier (e.g. {@code "%" + "ld"}) for the platform instead, or use Java's formatting.
 */
public final class Inttypes {

    // -------------------------------------------------------------------------------------------------------- intmax_t

    /**
     * Returns the layout of {@code intmax_t}, the greatest-width signed integer type; also that of {@code uintmax_t}.
     *
     * @return the layout of {@code intmax_t}; {@link ValueLayout#JAVA_LONG}, 8 bytes on 64-bit glibc, musl, and macOS.
     */
    public static ValueLayout.OfLong intmax_t() {
        return ValueLayout.JAVA_LONG;
    }

    // --------------------------------------------------------------------------------------------------------- imaxabs

    private static long _imaxabs(final long j) throws Throwable {
        final long result = (long) _F_imaxabs.HANDLE.invokeExact(j);
        return result;
    }

    /**
     * Returns the absolute value of the specified {@code intmax_t} using C's {@code imaxabs}.
     * <p>
     * As in C, the absolute value of {@link Long#MIN_VALUE} ({@code INTMAX_MIN}) cannot be represented, and the result
     * is undefined; on common platforms, {@code INTMAX_MIN} itself is returned, as {@link Math#abs(long)} does.
     *
     * @param j the integer.
     * @return the absolute value of {@code j}.
     * @throws Throwable if the invocation fails.
     */
    public static long imaxabs(final long j) throws Throwable {
        return _imaxabs(j);
    }

    // --------------------------------------------------------------------------------------------------------- imaxdiv

    /**
     * The result of {@code imaxdiv}; C's {@code imaxdiv_t}, as a value.
     * <p>
     * C returns the structure by value; as it holds no pointer, it is copied into this record, which needs no arena,
     * and whose members are named rather than placed, as C allows them in either order.
     *
     * @param quot the quotient.
     * @param rem  the remainder.
     * @see Inttypes#imaxdiv(long, long)
     * @see Inttypes#imaxdiv_t()
     */
    public record imaxdiv_t(long quot, long rem) {
    }

    /**
     * Returns the layout of {@code imaxdiv_t}; a structure of the {@code intmax_t} members {@code quot} and
     * {@code rem}.
     * <p>
     * C allows the members in either order; they are {@code quot}, then {@code rem}, of 16 bytes in all, on glibc,
     * musl, and macOS, as measured with {@code offsetof} on aarch64.
     *
     * @return the layout of {@code imaxdiv_t}.
     * @throws UnsupportedOperationException if the layout is not known for the current platform.
     */
    public static StructLayout imaxdiv_t() {
        Libc.require("imaxdiv_t");
        return _F_imaxdiv.LAYOUT;
    }

    private static imaxdiv_t _imaxdiv(final long numer, final long denom) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var result = (MemorySegment) _F_imaxdiv.HANDLE.invokeExact((SegmentAllocator) arena, numer, denom);
            final var layout = _F_imaxdiv.LAYOUT;
            return new imaxdiv_t(
                    result.get(ValueLayout.JAVA_LONG, layout.byteOffset(MemoryLayout.PathElement.groupElement("quot"))),
                    result.get(ValueLayout.JAVA_LONG, layout.byteOffset(MemoryLayout.PathElement.groupElement("rem")))
            );
        }
    }

    /**
     * Computes the quotient and the remainder of the specified division, in a single operation, using C's
     * {@code imaxdiv}.
     * <p>
     * The quotient is truncated toward zero, and {@code quot * denom + rem == numer}; as with Java's {@code /} and
     * {@code %}, unlike {@link Math#floorDiv(long, long)}.
     *
     * @param numer the numerator.
     * @param denom the denominator.
     * @return the quotient and the remainder.
     * @throws IllegalArgumentException      if {@code denom} is {@code 0}, or the quotient cannot be represented
     *                                       ({@code INTMAX_MIN / -1}); undefined behaviour in C, which may crash the
     *                                       JVM.
     * @throws UnsupportedOperationException if the layout of {@code imaxdiv_t} is not known for the current platform.
     * @throws Throwable                     if the invocation fails.
     */
    public static imaxdiv_t imaxdiv(final long numer, final long denom) throws Throwable {
        if (denom == 0L) {
            throw new IllegalArgumentException("denom is 0");
        }
        if (numer == Long.MIN_VALUE && denom == -1L) {
            throw new IllegalArgumentException("numer(" + numer + ") / denom(" + denom + ") overflows");
        }
        Libc.require("imaxdiv_t");
        return _imaxdiv(numer, denom);
    }

    // ---------------------------------------------------------------------------------------------------------- checks

    /**
     * Checks the arguments of {@code strtoimax} and {@code strtoumax}.
     *
     * @param nptr   the string.
     * @param endptr the {@code char **}, or {@link MemorySegment#NULL}.
     */
    private static void checkStrto(final MemorySegment nptr, final MemorySegment endptr) {
        requireString(nptr, "nptr");
        requireEndptr(endptr);
    }

    /**
     * Checks the arguments of {@code wcstoimax} and {@code wcstoumax}.
     *
     * @param nptr   the wide string.
     * @param endptr the {@code wchar_t **}, or {@link MemorySegment#NULL}.
     */
    private static void checkWcsto(final MemorySegment nptr, final MemorySegment endptr) {
        requireWideString(nptr, "nptr");
        requireEndptr(endptr);
    }

    private static void requireEndptr(final MemorySegment endptr) {
        if (!Objects.requireNonNull(endptr, "endptr is null").equals(MemorySegment.NULL)) {
            requireWritableBytes(endptr, ValueLayout.ADDRESS.byteSize(), "endptr");
        }
    }

    /**
     * Checks that the specified segment, which C writes to, is large enough and not read-only.
     *
     * @param segment the segment to check.
     * @param n       the number of bytes required.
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
     * Checks that the specified segment holds a wide string terminated by a null wide character ({@code wchar_t} of
     * {@code 0}), aligned to {@code wchar_t}'s size from the start of the segment, within its bounds.
     *
     * @param s    the segment to check.
     * @param name the name of the parameter, for messages.
     * @return the {@code s}.
     */
    private static MemorySegment requireWideString(final MemorySegment s, final String name) {
        requireNonNULL(s, name);
        final long width = Handles.WCHAR_T.byteSize();
        final long size = s.byteSize();
        for (long i = 0L; i + width <= size; i += width) {
            final long c = switch ((int) width) {
                case Short.BYTES -> s.get(ValueLayout.JAVA_SHORT_UNALIGNED, i);
                case Integer.BYTES -> s.get(ValueLayout.JAVA_INT_UNALIGNED, i);
                default -> throw new AssertionError("unexpected size of wchar_t: " + width);
            };
            if (c == 0L) {
                return s;
            }
        }
        throw new IllegalArgumentException(name + " has no null wide character within its " + size + " byte(s)");
    }

    /**
     * Checks a {@code state} segment, to capture {@code errno} into.
     *
     * @param state the segment to check.
     * @return the {@code state}.
     */
    private static MemorySegment requireState(final MemorySegment state) {
        return requireBytes(state, Linker.Option.captureStateLayout().byteSize(), "state");
    }

    // ------------------------------------------------------------------------------------------------------- strtoimax

    private static long _strtoimax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_strtoimax.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _strtoimax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                   final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_strtoimax.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to an {@code intmax_t} using C's {@code strtoimax}.
     * <p>
     * The same as {@code strtoll}, but to {@code intmax_t}. Out-of-range values are clamped to {@link Long#MIN_VALUE}
     * ({@code INTMAX_MIN}) or {@link Long#MAX_VALUE} ({@code INTMAX_MAX}), with {@code errno} set to {@code ERANGE};
     * but {@code errno} is not observable here, as the JVM may change it before this method returns. Use
     * {@link #strtoimax(MemorySegment, MemorySegment, int, MemorySegment)} to capture it.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}. Compare its value's {@link MemorySegment#address() address} with
     *               {@code nptr}'s to learn how many bytes were converted; none if equal.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoimax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkStrto(nptr, endptr);
        return _strtoimax(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code intmax_t} using C's {@code strtoimax}, and
     * captures {@code errno} into the specified segment.
     * <p>
     * Read the captured {@code errno} with:
     * {@snippet :
     * var layout = Linker.Option.captureStateLayout();
     * var state = arena.allocate(layout);
     * long value = Inttypes.strtoimax(nptr, endptr, 10, state);
     * int errno = (int) layout.varHandle(MemoryLayout.PathElement.groupElement("errno")).get(state, 0L);
     * }
     * <p>
     * C sets {@code errno} on failure, but does not clear it on success; the value captured is meaningful only when the
     * result is {@link Long#MIN_VALUE} or {@link Long#MAX_VALUE}, where {@code ERANGE} tells an out-of-range input.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL} or smaller than the capture state
     *                                  layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoimax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireState(state);
        return _strtoimax(nptr, endptr, base, state);
    }

    /**
     * Converts the initial portion of the specified string to an {@code intmax_t} using C's {@code strtoimax}.
     * <p>
     * The same as {@code strtoll}, but to {@code intmax_t}. Out-of-range values are clamped to {@link Long#MIN_VALUE}
     * ({@code INTMAX_MIN}) or {@link Long#MAX_VALUE} ({@code INTMAX_MAX}). C's {@code endptr} is passed as a null pointer.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *              {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoimax(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtoimax(arena.allocateFrom(nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to an {@code intmax_t} using C's {@code strtoimax}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtoimax(Arena, String, int)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *             {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoimax(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtoimax(arena, nptr, base);
        }
    }

    // ------------------------------------------------------------------------------------------------------- strtoumax

    private static long _strtoumax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_strtoumax.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _strtoumax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                   final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_strtoumax.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified string to a {@code uintmax_t} using C's {@code strtoumax}.
     * <p>
     * The same as {@code strtoull}, but to {@code uintmax_t}. The result is returned as the bits of the
     * {@code uintmax_t}; read it with {@link Long#toUnsignedString(long)} or {@link Long#compareUnsigned(long, long)}.
     * A minus sign negates the value in the unsigned type; e.g. {@code "-1"} converts to {@code UINTMAX_MAX}.
     * Out-of-range values are clamped to {@code UINTMAX_MAX}, {@code -1L} (all bits set), with {@code errno} set to
     * {@code ERANGE}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoumax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkStrto(nptr, endptr);
        return _strtoumax(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code uintmax_t} using C's {@code strtoumax}, and
     * captures {@code errno} into the specified segment.
     * <p>
     * See {@link #strtoumax(MemorySegment, MemorySegment, int)} and
     * {@link #strtoimax(MemorySegment, MemorySegment, int, MemorySegment)}; the captured {@code errno} is meaningful
     * only when the result is {@code UINTMAX_MAX}.
     *
     * @param nptr   a segment holding the null-terminated string.
     * @param endptr a {@code char **} to store a pointer to the first character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null character within
     *                                  its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL} or smaller than the capture state
     *                                  layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long strtoumax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        checkStrto(nptr, endptr);
        requireState(state);
        return _strtoumax(nptr, endptr, base, state);
    }

    /**
     * Converts the initial portion of the specified string to a {@code uintmax_t} using C's {@code strtoumax}.
     * <p>
     * The result is returned as the bits of the {@code uintmax_t}; read it with {@link Long#toUnsignedString(long)}
     * or {@link Long#compareUnsigned(long, long)}. See {@link #strtoumax(MemorySegment, MemorySegment, int)}. C's {@code endptr} is passed as a null pointer.
     *
     * @param arena an arena for allocating the native copy of {@code nptr}.
     * @param nptr  the string; encoded as UTF-8.
     * @param base  the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *              {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoumax(final Arena arena, final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(arena, "arena is null");
        Objects.requireNonNull(nptr, "nptr is null");
        return _strtoumax(arena.allocateFrom(nptr), MemorySegment.NULL, base);
    }

    /**
     * Converts the initial portion of the specified string to a {@code uintmax_t} using C's {@code strtoumax}.
     * <p>
     * The string is copied into a temporary arena, freed before this method returns. See
     * {@link #strtoumax(Arena, String, int)}.
     *
     * @param nptr the string; encoded as UTF-8.
     * @param base the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *             {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws Throwable if the invocation fails.
     */
    public static long strtoumax(final String nptr, final int base) throws Throwable {
        Objects.requireNonNull(nptr, "nptr is null");
        try (var arena = Arena.ofConfined()) {
            return strtoumax(arena, nptr, base);
        }
    }

    // ------------------------------------------------------------------------------------------------------- wcstoimax

    private static long _wcstoimax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_wcstoimax.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _wcstoimax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                   final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_wcstoimax.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to an {@code intmax_t} using C's {@code wcstoimax}.
     * <p>
     * The wide-string counterpart of {@link #strtoimax(MemorySegment, MemorySegment, int)}; a wide string is an
     * array of {@code wchar_t} (4 bytes, UTF-32, on glibc, musl, and macOS) terminated by a null wide character.
     *
     * @param nptr   a segment holding the wide string, terminated by a null wide character within its bounds.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoimax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoimax(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified wide string to an {@code intmax_t} using C's {@code wcstoimax},
     * and captures {@code errno} into the specified segment.
     * <p>
     * See {@link #wcstoimax(MemorySegment, MemorySegment, int)} and
     * {@link #strtoimax(MemorySegment, MemorySegment, int, MemorySegment)}.
     *
     * @param nptr   a segment holding the wide string, terminated by a null wide character within its bounds.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL} or smaller than the capture state
     *                                  layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoimax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        requireState(state);
        return _wcstoimax(nptr, endptr, base, state);
    }

    // ------------------------------------------------------------------------------------------------------- wcstoumax

    private static long _wcstoumax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        final long result = (long) _F_wcstoumax.HANDLE.invokeExact(nptr, endptr, base);
        return result;
    }

    private static long _wcstoumax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                   final MemorySegment state)
            throws Throwable {
        final long result = (long) _F_wcstoumax.HANDLE_CAPTURING_ERRNO.invokeExact(state, nptr, endptr, base);
        return result;
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code uintmax_t} using C's {@code wcstoumax}.
     * <p>
     * The wide-string counterpart of {@link #strtoumax(MemorySegment, MemorySegment, int)}; the result is returned
     * as the bits of the {@code uintmax_t}. See {@link #wcstoimax(MemorySegment, MemorySegment, int)} for wide
     * strings.
     *
     * @param nptr   a segment holding the wide string, terminated by a null wide character within its bounds.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, or {@code endptr} is smaller than a pointer or read-only.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoumax(final MemorySegment nptr, final MemorySegment endptr, final int base)
            throws Throwable {
        checkWcsto(nptr, endptr);
        return _wcstoumax(nptr, endptr, base);
    }

    /**
     * Converts the initial portion of the specified wide string to a {@code uintmax_t} using C's {@code wcstoumax},
     * and captures {@code errno} into the specified segment.
     * <p>
     * See {@link #wcstoumax(MemorySegment, MemorySegment, int)} and
     * {@link #strtoumax(MemorySegment, MemorySegment, int, MemorySegment)}.
     *
     * @param nptr   a segment holding the wide string, terminated by a null wide character within its bounds.
     * @param endptr a {@code wchar_t **} to store a pointer to the first wide character not converted into; or
     *               {@link MemorySegment#NULL}.
     * @param base   the base; {@code 0}, for a base determined by the prefix of the string, or {@code 2} to
     *               {@code 36}.
     * @param state  a segment of {@link Linker.Option#captureStateLayout()} to capture {@code errno} into.
     * @return the bits of the converted value; or {@code 0} if no conversion could be performed.
     * @throws IllegalArgumentException if {@code nptr} is {@link MemorySegment#NULL} or has no null wide character
     *                                  within its bounds, {@code endptr} is smaller than a pointer or read-only, or
     *                                  {@code state} is {@link MemorySegment#NULL} or smaller than the capture state
     *                                  layout.
     * @throws Throwable                if the invocation fails.
     */
    public static long wcstoumax(final MemorySegment nptr, final MemorySegment endptr, final int base,
                                 final MemorySegment state)
            throws Throwable {
        checkWcsto(nptr, endptr);
        requireState(state);
        return _wcstoumax(nptr, endptr, base, state);
    }

    // -----------------------------------------------------------------------------------------------------------------

    private Inttypes() {
        throw new AssertionError("instantiation is not allowed");
    }
}
