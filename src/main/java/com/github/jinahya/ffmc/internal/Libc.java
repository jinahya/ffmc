package com.github.jinahya.ffmc.internal;

import java.lang.foreign.Linker;
import java.util.Locale;
import java.util.Optional;

/**
 * C libraries whose platform-specific values (macros, sizes of opaque types) are known.
 * <p>
 * Values per C library are taken by compiling a C program against each library's headers, on glibc (Debian or Ubuntu),
 * musl (Alpine), and macOS (libSystem), and are compared with the Java results on each platform.
 */
public enum Libc {

    /**
     * The GNU C Library.
     */
    GLIBC,

    /**
     * musl.
     */
    MUSL,

    /**
     * macOS's libSystem.
     */
    DARWIN;

    private static final Optional<Libc> CURRENT;

    static {
        final var os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.startsWith("mac") || os.startsWith("darwin")) {
            CURRENT = Optional.of(DARWIN);
        } else if (os.startsWith("linux")) {
            // glibc exports gnu_get_libc_version; musl does not
            CURRENT = Optional.of(
                    Linker.nativeLinker().defaultLookup().find("gnu_get_libc_version").isPresent() ? GLIBC : MUSL);
        } else {
            CURRENT = Optional.empty();
        }
    }

    /**
     * Returns the C library of the current platform.
     *
     * @return the C library of the current platform; empty if not known.
     */
    public static Optional<Libc> current() {
        return CURRENT;
    }

    /**
     * Returns the C library of the current platform, or throws.
     *
     * @param what what is not known otherwise, for the message; e.g. {@code "BUFSIZ"}.
     * @return the C library of the current platform.
     * @throws UnsupportedOperationException if the C library of the current platform is not known.
     */
    public static Libc require(final String what) {
        return CURRENT.orElseThrow(
                () -> new UnsupportedOperationException(what + " is not known for this platform"));
    }
}
