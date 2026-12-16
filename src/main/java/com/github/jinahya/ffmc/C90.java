package com.github.jinahya.ffmc;

import com.github.jinahya.ffmc.stdlib.Stdlib;

import java.lang.foreign.MemorySegment;

public class C90 {

    public static MemorySegment realloc(final MemorySegment ptr, final long size) throws Throwable {
        return Stdlib.realloc(ptr, size);
    }

    private C90() {
        throw new AssertionError("instantiation is not allowed");
    }
}
