package com.example.ffmc;

import java.lang.foreign.AddressLayout;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_BYTE;

/**
 * Shared linker plumbing. Package-private: not part of the API.
 */
final class Libc {

    static final Linker LINKER = Linker.nativeLinker();

    private static final SymbolLookup LOOKUP = LINKER.defaultLookup();

    /** {@code size_t}, taken from the platform ABI rather than assumed. */
    static final ValueLayout.OfLong C_SIZE_T =
            (ValueLayout.OfLong) LINKER.canonicalLayouts().get("size_t");

    /**
     * {@code char*} returned by C: an address whose target is unbounded, so
     * strings can be read with {@link MemorySegment#getString(long)} without
     * calling the restricted {@code reinterpret}.
     */
    static final AddressLayout C_STRING =
            ADDRESS.withTargetLayout(MemoryLayout.sequenceLayout(Long.MAX_VALUE, JAVA_BYTE));

    private Libc() {
    }

    static MemorySegment symbol(String name) {
        return LOOKUP.find(name)
                .orElseThrow(() -> new UnsatisfiedLinkError("unresolved symbol: " + name));
    }

    static java.lang.invoke.MethodHandle downcall(String name, FunctionDescriptor descriptor,
                                                  Linker.Option... options) {
        return LINKER.downcallHandle(symbol(name), descriptor, options);
    }

    /** Reads a C string, mapping {@code NULL} to {@code null}. */
    static String stringOrNull(MemorySegment cString) {
        return cString.address() == 0L ? null : cString.getString(0);
    }
}
