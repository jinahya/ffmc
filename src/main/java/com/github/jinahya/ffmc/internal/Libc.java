package com.github.jinahya.ffmc.internal;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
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
     * Tests whether the current C library is glibc older than the specified version, as {@code gnu_get_libc_version}
     * tells.
     *
     * @param major the major version.
     * @param minor the minor version.
     * @return {@code true} if the current C library is glibc, and its version is older than {@code major.minor};
     *         {@code false} otherwise.
     */
    public static boolean glibcOlderThan(final int major, final int minor) {
        if (CURRENT.orElse(null) != GLIBC) {
            return false;
        }
        final String version;
        try {
            final var handle = Linker.nativeLinker().downcallHandle(
                    Linker.nativeLinker().defaultLookup().find("gnu_get_libc_version").orElseThrow(),
                    FunctionDescriptor.of(ValueLayout.ADDRESS.withTargetLayout(
                            MemoryLayout.sequenceLayout(Long.MAX_VALUE, ValueLayout.JAVA_BYTE))));
            version = ((MemorySegment) handle.invokeExact()).getString(0L);
        } catch (final Throwable t) {
            throw new IllegalStateException("failed to get the version of glibc", t);
        }
        final var parts = version.split("\\.");
        final int actualMajor = Integer.parseInt(parts[0]);
        final int actualMinor = parts.length > 1 ? Integer.parseInt(parts[1].replaceAll("\\D.*", "")) : 0;
        return actualMajor < major || (actualMajor == major && actualMinor < minor);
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
