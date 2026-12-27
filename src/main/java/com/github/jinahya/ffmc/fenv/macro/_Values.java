package com.github.jinahya.ffmc.fenv.macro;

import com.github.jinahya.ffmc.internal.Libc;

import java.util.Locale;
import java.util.Optional;

/**
 * Values for {@code <fenv.h>}, per C library and architecture known; see {@link Libc}.
 * <p>
 * Unlike most macros, those of {@code <fenv.h>} are bits of the floating-point unit's control and status registers,
 * and differ per architecture as well as per C library. The values were taken by compiling a C program, printing the
 * {@code FE_*} macros, {@code sizeof} and {@code _Alignof} of {@code fenv_t}, {@code fexcept_t}, and {@code femode_t},
 * and the expansions of {@code FE_DFL_ENV} and {@code FE_DFL_MODE}, against each library's headers, on aarch64: glibc
 * 2.41 (Debian; {@code gcc:latest}), musl 1.2.6 (Alpine), and macOS (arm64, libSystem); and on x86_64, for glibc and
 * musl only, likewise in Docker's {@code linux/amd64} platform (emulated). macOS on x86_64 is not known.
 * <table>
 *   <caption>Values per C library, on aarch64</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th><th>macOS</th></tr>
 *   <tr><td>{@code FE_INVALID}, {@code FE_DIVBYZERO}, {@code FE_OVERFLOW}, {@code FE_UNDERFLOW},
 *       {@code FE_INEXACT}</td><td colspan="3">1, 2, 4, 8, 16</td></tr>
 *   <tr><td>{@code FE_ALL_EXCEPT}</td><td>31</td><td>31</td><td>159 (with {@code FE_FLUSHTOZERO}, 128)</td></tr>
 *   <tr><td>{@code FE_TONEAREST}, {@code FE_UPWARD}, {@code FE_DOWNWARD}, {@code FE_TOWARDZERO}</td>
 *       <td colspan="3">0, 0x400000, 0x800000, 0xc00000</td></tr>
 *   <tr><td>{@code FE_TONEARESTFROMZERO}</td><td colspan="3">not defined</td></tr>
 *   <tr><td>{@code fenv_t} (size / alignment)</td><td>8 / 4</td><td>8 / 4</td><td>16 / 8</td></tr>
 *   <tr><td>{@code fexcept_t}</td><td>4 / 4</td><td>4 / 4</td><td>2 / 2</td></tr>
 *   <tr><td>{@code femode_t}</td><td>4 / 4</td><td>not declared</td><td>not declared</td></tr>
 *   <tr><td>{@code FE_DFL_ENV}</td><td>{@code ((const fenv_t *) -1l)}</td><td>{@code ((const fenv_t *) -1)}</td>
 *       <td>{@code &_FE_DFL_ENV}</td></tr>
 *   <tr><td>{@code FE_DFL_MODE}</td><td>{@code ((const femode_t *) -1L)}</td><td>not defined</td>
 *       <td>not defined</td></tr>
 * </table>
 * <table>
 *   <caption>Values per C library, on x86_64</caption>
 *   <tr><th></th><th>glibc</th><th>musl</th></tr>
 *   <tr><td>{@code FE_INVALID}, {@code FE_DIVBYZERO}, {@code FE_OVERFLOW}, {@code FE_UNDERFLOW},
 *       {@code FE_INEXACT}</td><td colspan="2">1, 4, 8, 16, 32</td></tr>
 *   <tr><td>{@code FE_ALL_EXCEPT}</td><td>61</td><td>63 (with {@code FE_DENORM}, 2)</td></tr>
 *   <tr><td>{@code FE_TONEAREST}, {@code FE_UPWARD}, {@code FE_DOWNWARD}, {@code FE_TOWARDZERO}</td>
 *       <td colspan="2">0, 0x800, 0x400, 0xc00</td></tr>
 *   <tr><td>{@code fenv_t} (size / alignment)</td><td>32 / 4</td><td>32 / 4</td></tr>
 *   <tr><td>{@code fexcept_t}</td><td>2 / 2</td><td>2 / 2</td></tr>
 *   <tr><td>{@code femode_t}</td><td>8 / 4</td><td>not declared</td></tr>
 *   <tr><td>{@code FE_DFL_ENV}</td><td colspan="2">{@code ((const fenv_t *) -1)}</td></tr>
 *   <tr><td>{@code FE_DFL_MODE}</td><td>{@code ((const femode_t *) -1L)}</td><td>not defined</td></tr>
 * </table>
 */
public enum _Values {

    GLIBC_AARCH64(Libc.GLIBC, "aarch64", new int[] {1, 2, 4, 8, 16, 31}, new int[] {0, 0x400000, 0x800000, 0xc00000},
                  8, 4, 4, 4, 4, 4, true, true),

    MUSL_AARCH64(Libc.MUSL, "aarch64", new int[] {1, 2, 4, 8, 16, 31}, new int[] {0, 0x400000, 0x800000, 0xc00000},
                 8, 4, 4, 4, 0, 0, true, false),

    DARWIN_AARCH64(Libc.DARWIN, "aarch64", new int[] {1, 2, 4, 8, 16, 159},
                   new int[] {0, 0x400000, 0x800000, 0xc00000}, 16, 8, 2, 2, 0, 0, false, false),

    GLIBC_X86_64(Libc.GLIBC, "x86_64", new int[] {1, 4, 8, 16, 32, 61}, new int[] {0, 0x800, 0x400, 0xc00},
                 32, 4, 2, 2, 8, 4, true, true),

    MUSL_X86_64(Libc.MUSL, "x86_64", new int[] {1, 4, 8, 16, 32, 63}, new int[] {0, 0x800, 0x400, 0xc00},
                32, 4, 2, 2, 0, 0, true, false);

    /**
     * The name of the global variable {@code FE_DFL_ENV} points to on macOS.
     */
    public static final String DARWIN_FE_DFL_ENV = "_FE_DFL_ENV";

    /**
     * Returns the architecture of the current platform, normalized; e.g. {@code "aarch64"} for {@code os.arch}'s
     * {@code "aarch64"} or {@code "arm64"}, and {@code "x86_64"} for {@code "amd64"} or {@code "x86_64"}.
     *
     * @return the architecture of the current platform.
     */
    public static String arch() {
        final var arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        return switch (arch) {
            case "aarch64", "arm64" -> "aarch64";
            case "amd64", "x86_64", "x86-64" -> "x86_64";
            default -> arch;
        };
    }

    /**
     * The values of the C library and architecture of the current platform; empty if not known.
     */
    private static final Optional<_Values> CURRENT;

    static {
        final var arch = arch();
        final var libc = Libc.current();
        Optional<_Values> current = Optional.empty();
        for (final var values : values()) {
            if (libc.isPresent() && values.libc == libc.get() && values.arch.equals(arch)) {
                current = Optional.of(values);
            }
        }
        CURRENT = current;
    }

    /**
     * Returns the values of the C library and architecture of the current platform.
     *
     * @return the values of the current platform; empty if not known.
     */
    public static Optional<_Values> current() {
        return CURRENT;
    }

    /**
     * Returns the values of the C library and architecture of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "FE_UPWARD"}.
     * @return the values of the current platform.
     * @throws UnsupportedOperationException if the C library or the architecture of the current platform is not
     *                                       known.
     */
    public static _Values require(final String what) {
        return CURRENT.orElseThrow(() -> new UnsupportedOperationException(
                what + " is not known for this platform (" + Libc.current().map(Enum::name).orElse("unknown libc")
                + ", " + arch() + ")"));
    }

    /**
     * Creates the values of a platform.
     *
     * @param libc       the C library.
     * @param arch       the architecture, as {@link #arch()} returns.
     * @param excepts    {@code FE_INVALID}, {@code FE_DIVBYZERO}, {@code FE_OVERFLOW}, {@code FE_UNDERFLOW},
     *                   {@code FE_INEXACT}, and {@code FE_ALL_EXCEPT}.
     * @param rounds     {@code FE_TONEAREST}, {@code FE_UPWARD}, {@code FE_DOWNWARD}, and {@code FE_TOWARDZERO}.
     * @param fenvSize   {@code sizeof(fenv_t)}.
     * @param fenvAlign  {@code _Alignof(fenv_t)}.
     * @param fexcSize   {@code sizeof(fexcept_t)}.
     * @param fexcAlign  {@code _Alignof(fexcept_t)}.
     * @param femodeSize {@code sizeof(femode_t)}; {@code 0} if not declared.
     * @param femodeAlgn {@code _Alignof(femode_t)}; {@code 0} if not declared.
     * @param dflEnv     whether {@code FE_DFL_ENV} is {@code ((const fenv_t *) -1)}.
     * @param dflMode    whether {@code FE_DFL_MODE} is {@code ((const femode_t *) -1)}.
     */
    _Values(final Libc libc, final String arch, final int[] excepts, final int[] rounds, final int fenvSize,
            final int fenvAlign, final int fexcSize, final int fexcAlign, final int femodeSize, final int femodeAlgn,
            final boolean dflEnv, final boolean dflMode) {
        this.libc = libc;
        this.arch = arch;
        this.feInvalid = excepts[0];
        this.feDivbyzero = excepts[1];
        this.feOverflow = excepts[2];
        this.feUnderflow = excepts[3];
        this.feInexact = excepts[4];
        this.feAllExcept = excepts[5];
        this.feTonearest = rounds[0];
        this.feUpward = rounds[1];
        this.feDownward = rounds[2];
        this.feTowardzero = rounds[3];
        this.fenvSize = fenvSize;
        this.fenvAlignment = fenvAlign;
        this.fexceptSize = fexcSize;
        this.fexceptAlignment = fexcAlign;
        this.femodeSize = femodeSize;
        this.femodeAlignment = femodeAlgn;
        this.dflEnvMinusOne = dflEnv;
        this.dflModeMinusOne = dflMode;
    }

    public final Libc libc;

    public final String arch;

    public final int feInvalid;

    public final int feDivbyzero;

    public final int feOverflow;

    public final int feUnderflow;

    public final int feInexact;

    public final int feAllExcept;

    public final int feTonearest;

    public final int feUpward;

    public final int feDownward;

    public final int feTowardzero;

    public final int fenvSize;

    public final int fenvAlignment;

    public final int fexceptSize;

    public final int fexceptAlignment;

    /**
     * {@code sizeof(femode_t)}; {@code 0} if not declared.
     */
    public final int femodeSize;

    public final int femodeAlignment;

    /**
     * Whether {@code FE_DFL_ENV} is {@code ((const fenv_t *) -1)}; otherwise, the address of
     * {@link #DARWIN_FE_DFL_ENV}.
     */
    public final boolean dflEnvMinusOne;

    /**
     * Whether {@code FE_DFL_MODE} is {@code ((const femode_t *) -1)}; otherwise, not defined.
     */
    public final boolean dflModeMinusOne;
}
