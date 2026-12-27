package com.github.jinahya.ffmc.wctype.macro;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;

import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.Optional;

/**
 * Values for {@code <wctype.h>}, per C library known; see {@link Libc}.
 * <p>
 * The values were taken by compiling a C program, printing {@code sizeof}, {@code _Alignof}, and the signedness
 * ({@code (T)-1 < (T)0}) of {@code wint_t}, {@code wctype_t}, and {@code wctrans_t}, and the value of {@code WEOF},
 * against each library's headers, on aarch64: glibc 2.41 (Debian; {@code gcc:latest}), musl 1.2.6 (Alpine), and macOS
 * 27 (arm64, libSystem); and by reading the typedefs in the headers.
 * <table>
 *   <caption>Values per C library</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code wint_t}</td><td>{@code unsigned int}</td><td>{@code unsigned int}</td><td>{@code int}</td></tr>
 *   <tr><td>{@code WEOF}</td><td>{@code 0xFFFFFFFFu}</td><td>{@code 0xFFFFFFFFu}</td><td>{@code -1}</td></tr>
 *   <tr><td>{@code wctype_t}</td><td>{@code unsigned long int}</td><td>{@code unsigned long}</td>
 *       <td>{@code __uint32_t} ({@code unsigned long} if not LP64)</td></tr>
 *   <tr><td>{@code wctrans_t}</td><td>{@code const __int32_t *}</td><td>{@code const int *}</td>
 *       <td>{@code int}</td></tr>
 * </table>
 * <p>
 * On glibc, {@code wctype_t} and {@code wctrans_t} hold addresses of tables (e.g. {@code wctype("alpha")} returned
 * {@code 0xffff82e99b00}); on musl, small integers ({@code 1} through {@code 12}) and small integers cast to pointers;
 * on macOS, bit masks ({@code wctype("alpha")} is {@code 0x100}) and small integers.
 */
public enum _Values {

    GLIBC(false, Handles.C_LONG.byteSize(), false, ValueLayout.ADDRESS.byteSize(), false),

    MUSL(false, Handles.C_LONG.byteSize(), false, ValueLayout.ADDRESS.byteSize(), false),

    // __uint32_t on LP64; unsigned long, also 4 bytes, otherwise
    DARWIN(true, Integer.BYTES, false, Integer.BYTES, true);

    /**
     * The values of the C library of the current platform; empty if not known.
     */
    private static final Optional<_Values> CURRENT = Libc.current().map(l -> valueOf(l.name()));

    /**
     * Returns the values of the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "wctype_t"}.
     * @return the values of the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }

    /**
     * Returns the layout of a 4- or 8-byte integer.
     *
     * @param bytes the size; {@code 4} or {@code 8}.
     * @return the layout of {@code bytes}.
     */
    private static ValueLayout integer(final long bytes) {
        return bytes == Integer.BYTES ? ValueLayout.JAVA_INT : ValueLayout.JAVA_LONG;
    }

    /**
     * Returns the layout of {@code wctype_t} of the current platform; {@link ValueLayout#JAVA_LONG} if not known, for
     * a handle which is never invoked.
     *
     * @return the layout of {@code wctype_t}.
     */
    public static ValueLayout wctype_t() {
        return CURRENT.map(v -> integer(v.wctypeTBytes)).orElse(ValueLayout.JAVA_LONG);
    }

    /**
     * Returns the layout of {@code wctrans_t} of the current platform; {@link ValueLayout#JAVA_LONG} if not known, for
     * a handle which is never invoked. A pointer {@code wctrans_t} is passed as an integer of its size, as the calling
     * conventions of the platforms known pass both in the same registers.
     *
     * @return the layout of {@code wctrans_t}.
     */
    public static ValueLayout wctrans_t() {
        return CURRENT.map(v -> integer(v.wctransTBytes)).orElse(ValueLayout.JAVA_LONG);
    }

    /**
     * Adapts the specified handle, returning {@code wctype_t} or {@code wctrans_t}, so that it returns a {@code long};
     * an {@code int} result is sign- or zero-extended per the signedness of the type.
     *
     * @param handle the handle.
     * @param signed whether the type is signed.
     * @return the adapted handle.
     */
    public static MethodHandle longResult(final MethodHandle handle, final boolean signed) {
        return signed ? Handles.signedResult(handle) : Handles.unsignedResult(handle);
    }

    /**
     * Returns whether {@code wctype_t} of the current platform is signed; {@code false} if not known.
     *
     * @return whether {@code wctype_t} is signed.
     */
    public static boolean wctypeTSigned() {
        return CURRENT.map(v -> v.wctypeTSigned).orElse(false);
    }

    /**
     * Returns whether {@code wctrans_t} of the current platform is signed; {@code false} if not known.
     *
     * @return whether {@code wctrans_t} is signed.
     */
    public static boolean wctransTSigned() {
        return CURRENT.map(v -> v.wctransTSigned).orElse(false);
    }

    _Values(final boolean wintTSigned, final long wctypeTBytes, final boolean wctypeTSigned, final long wctransTBytes,
            final boolean wctransTSigned) {
        this.wintTSigned = wintTSigned;
        this.wctypeTBytes = wctypeTBytes;
        this.wctypeTSigned = wctypeTSigned;
        this.wctransTBytes = wctransTBytes;
        this.wctransTSigned = wctransTSigned;
    }

    /**
     * Checks that the specified value fits in an integer of the specified size and signedness.
     *
     * @param value  the value.
     * @param bytes  the size of the integer; {@code 4} or {@code 8}.
     * @param signed the signedness of the integer.
     * @param name   the name of the parameter, for messages.
     * @param type   the name of the type, for messages.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code value} does not fit.
     */
    private static long requireFits(final long value, final long bytes, final boolean signed, final String name,
                                    final String type) {
        if (bytes == Integer.BYTES && (signed ? value != (int) value : (value >>> Integer.SIZE) != 0L)) {
            throw new IllegalArgumentException(
                    name + "(" + value + ") does not fit in a 4-byte " + (signed ? "signed" : "unsigned") + " " + type);
        }
        return value;
    }

    /**
     * Checks that the specified value fits in {@code wctype_t}.
     *
     * @param value the value.
     * @param name  the name of the parameter, for messages.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code value} does not fit in {@code wctype_t}.
     */
    public long requireValidWctype_t(final long value, final String name) {
        return requireFits(value, wctypeTBytes, wctypeTSigned, name, "wctype_t");
    }

    /**
     * Checks that the specified value fits in {@code wctrans_t}.
     *
     * @param value the value.
     * @param name  the name of the parameter, for messages.
     * @return the {@code value}.
     * @throws IllegalArgumentException if {@code value} does not fit in {@code wctrans_t}.
     */
    public long requireValidWctrans_t(final long value, final String name) {
        return requireFits(value, wctransTBytes, wctransTSigned, name, "wctrans_t");
    }

    /**
     * Whether {@code wint_t} is signed; it is 4 bytes on each C library known, and {@code WEOF} is
     * {@code (wint_t)-1}, i.e. {@code -1} as a Java {@code int}.
     */
    public final boolean wintTSigned;

    /**
     * {@code sizeof(wctype_t)}.
     */
    public final long wctypeTBytes;

    /**
     * Whether {@code wctype_t} is signed.
     */
    public final boolean wctypeTSigned;

    /**
     * {@code sizeof(wctrans_t)}.
     */
    public final long wctransTBytes;

    /**
     * Whether {@code wctrans_t} is signed.
     */
    public final boolean wctransTSigned;
}
