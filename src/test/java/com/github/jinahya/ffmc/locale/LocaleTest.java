package com.github.jinahya.ffmc.locale;

import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocaleTest {

    private static byte character(final MemorySegment lconv, final String name) {
        final var path = MemoryLayout.PathElement.groupElement(name);
        return lconv.get(ValueLayout.JAVA_BYTE, Locale.lconv().byteOffset(path));
    }

    @Test
    void macrosAreDistinct() {
        final var values = List.of(Locale.Macro.LC_ALL(), Locale.Macro.LC_COLLATE(), Locale.Macro.LC_CTYPE(),
                                   Locale.Macro.LC_MONETARY(), Locale.Macro.LC_NUMERIC(), Locale.Macro.LC_TIME());
        assertEquals(values.size(), new HashSet<>(values).size());
    }

    @Test
    void setlocaleQueries() throws Throwable {
        final var current = Locale.setlocale(Locale.Macro.LC_ALL(), MemorySegment.NULL);
        assertNotEquals(MemorySegment.NULL, current);
        assertTrue(!current.getString(0L).isEmpty());
        assertNotEquals(MemorySegment.NULL, Locale.setlocale(Locale.Macro.LC_NUMERIC(), MemorySegment.NULL));
    }

    @Test
    void setlocaleSetsAndRestores() throws Throwable {
        try (var arena = Arena.ofConfined()) {
            // copied at once; the next call may overwrite it
            final var saved = Locale.setlocale(Locale.Macro.LC_ALL(), MemorySegment.NULL).getString(0L);
            try {
                assertEquals("C", Locale.setlocale(arena, Locale.Macro.LC_ALL(), "C"));
                assertEquals("C", Locale.setlocale(Locale.Macro.LC_NUMERIC(), "C"));
                assertEquals("C", Locale.setlocale(Locale.Macro.LC_NUMERIC(), MemorySegment.NULL).getString(0L));
                // the "C" locale's conventions
                final var lconv = Locale.localeconv();
                assertTrue(lconv.isReadOnly());
                assertEquals("", Locale.localeconv("grouping").getString(0L));
                assertThrows(IllegalArgumentException.class, () -> Locale.localeconv("frac_digits"));
                assertEquals(Locale.lconv().byteSize(), lconv.byteSize());
                assertEquals(".", Locale.localeconv("decimal_point").getString(0L));
                assertEquals("", Locale.localeconv("thousands_sep").getString(0L));
                assertEquals("", Locale.localeconv("currency_symbol").getString(0L));
                assertEquals("", Locale.localeconv("int_curr_symbol").getString(0L));
                // CHAR_MAX: 127 where char is signed (macOS), 255 where unsigned (aarch64 Linux)
                final byte charMax = character(lconv, "frac_digits");
                assertTrue(charMax == Byte.MAX_VALUE || charMax == (byte) 0xFF, "CHAR_MAX: " + charMax);
                for (final var name : List.of("int_frac_digits", "p_cs_precedes", "n_sign_posn",
                                              "int_p_cs_precedes", "int_n_cs_precedes", "int_p_sep_by_space",
                                              "int_n_sign_posn")) {
                    assertEquals(charMax, character(lconv, name), name);
                }
                // an unknown locale is not honored, and the locale is not changed; but musl accepts any name
                if (com.github.jinahya.ffmc.internal.Libc.current().orElse(null)
                    != com.github.jinahya.ffmc.internal.Libc.MUSL) {
                    assertNull(Locale.setlocale(arena, Locale.Macro.LC_ALL(), "ffmc_SURELY.NOT-A-LOCALE"));
                    assertNull(Locale.setlocale(Locale.Macro.LC_ALL(), "ffmc_SURELY.NOT-A-LOCALE"));
                    assertEquals("C", Locale.setlocale(Locale.Macro.LC_ALL(), MemorySegment.NULL).getString(0L));
                }
            } finally {
                assertNotNull(Locale.setlocale(arena, Locale.Macro.LC_ALL(), saved));
            }
            assertEquals(saved, Locale.setlocale(Locale.Macro.LC_ALL(), MemorySegment.NULL).getString(0L));
        }
    }

    @Test
    void setlocaleChecksArguments() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class,
                         () -> Locale.setlocale(Locale.Macro.LC_ALL(), arena.allocateFrom("C").asSlice(0L, 1L)));
            assertThrows(NullPointerException.class,
                         () -> Locale.setlocale(Locale.Macro.LC_ALL(), (MemorySegment) null));
            assertThrows(NullPointerException.class, () -> Locale.setlocale(arena, Locale.Macro.LC_ALL(), null));
            assertThrows(NullPointerException.class, () -> Locale.setlocale(null, Locale.Macro.LC_ALL(), "C"));
            assertThrows(NullPointerException.class, () -> Locale.setlocale(Locale.Macro.LC_ALL(), (String) null));
        }
    }

    @Test
    void lconv() {
        final var layout = Locale.lconv();
        assertEquals(96L, layout.byteSize());
        assertEquals(0L, layout.byteOffset(MemoryLayout.PathElement.groupElement("decimal_point")));
        assertEquals(80L, layout.byteOffset(MemoryLayout.PathElement.groupElement("int_frac_digits")));
        assertEquals(93L, layout.byteOffset(MemoryLayout.PathElement.groupElement("int_n_sign_posn")));
    }
}
