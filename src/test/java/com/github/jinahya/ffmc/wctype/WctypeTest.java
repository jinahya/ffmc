package com.github.jinahya.ffmc.wctype;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.internal.Libc;
import com.github.jinahya.ffmc.stdlib.Stdlib;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.charset.StandardCharsets;
import java.util.function.IntPredicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link Wctype}; only ASCII characters have expected results in every locale, and a few others in a UTF-8
 * locale.
 */
class WctypeTest {

    @FunctionalInterface
    interface WctypeFunction {

        int apply(int wc) throws Throwable;
    }

    record Classifier(String name, WctypeFunction function, IntPredicate expected) {

        String property() {
            return name.substring("isw".length());
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static boolean isupper(final int c) {
        return c >= 'A' && c <= 'Z';
    }

    private static boolean islower(final int c) {
        return c >= 'a' && c <= 'z';
    }

    private static boolean isdigit(final int c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isprint(final int c) {
        return c >= 0x20 && c <= 0x7E;
    }

    private static boolean isspace(final int c) {
        return c == ' ' || c == '\f' || c == '\n' || c == '\r' || c == '\t' || c == 0x0B;
    }

    static Stream<Classifier> classifiers() {
        return Stream.of(
                new Classifier("iswalnum", Wctype::iswalnum, c -> isupper(c) || islower(c) || isdigit(c)),
                new Classifier("iswalpha", Wctype::iswalpha, c -> isupper(c) || islower(c)),
                new Classifier("iswblank", Wctype::iswblank, c -> c == ' ' || c == '\t'),
                new Classifier("iswcntrl", Wctype::iswcntrl, c -> c <= 0x1F || c == 0x7F),
                new Classifier("iswdigit", Wctype::iswdigit, WctypeTest::isdigit),
                new Classifier("iswgraph", Wctype::iswgraph, c -> isprint(c) && c != ' '),
                new Classifier("iswlower", Wctype::iswlower, WctypeTest::islower),
                new Classifier("iswprint", Wctype::iswprint, WctypeTest::isprint),
                new Classifier("iswpunct", Wctype::iswpunct,
                               c -> isprint(c) && !isspace(c) && !isupper(c) && !islower(c) && !isdigit(c)),
                new Classifier("iswspace", Wctype::iswspace, WctypeTest::isspace),
                new Classifier("iswupper", Wctype::iswupper, WctypeTest::isupper),
                new Classifier("iswxdigit", Wctype::iswxdigit,
                               c -> isdigit(c) || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))
        );
    }

    /**
     * Values which are neither characters nor {@code WEOF}, as {@code wchar_t} values; accepted by each C library.
     */
    private static final int[] NON_CHARACTERS = {Integer.MIN_VALUE, -2, 0x110000, Integer.MAX_VALUE};

    private static boolean utf8() throws Throwable {
        return Stdlib.Macro.MB_CUR_MAX() > 1L;
    }

    @Test
    void WEOF() {
        assertEquals(-1, Wctype.Macro.WEOF());
    }

    @ParameterizedTest
    @MethodSource("classifiers")
    void classify(final Classifier classifier) throws Throwable {
        Assumptions.assumeTrue(Handles.available(classifier.name()));
        for (int c = 0; c <= 0x7F; c++) {
            assertEquals(classifier.expected().test(c), classifier.function().apply(c) != 0,
                         classifier.name() + "(" + c + ")");
        }
        assertEquals(0, classifier.function().apply(Wctype.Macro.WEOF()), classifier.name() + "(WEOF)");
        for (final int wc : NON_CHARACTERS) {
            assertEquals(0, classifier.function().apply(wc), classifier.name() + "(" + wc + ")");
        }
    }

    @ParameterizedTest
    @MethodSource("classifiers")
    void iswctype(final Classifier classifier) throws Throwable {
        Assumptions.assumeTrue(Handles.available("iswctype") && Handles.available("wctype"));
        try (var arena = Arena.ofConfined()) {
            final long desc = Wctype.wctype(arena, classifier.property());
            assertNotEquals(0L, desc, "wctype(" + classifier.property() + ")");
            for (int c = 0; c <= 0x7F; c++) {
                assertEquals(classifier.function().apply(c) != 0, Wctype.iswctype(c, desc) != 0,
                             "iswctype(" + c + ", wctype(" + classifier.property() + "))");
            }
            assertEquals(0, Wctype.iswctype(Wctype.Macro.WEOF(), desc));
            for (int c = 0x80; c <= 0x17F; c++) { // locale-specific; but the same
                assertEquals(classifier.function().apply(c) != 0, Wctype.iswctype(c, desc) != 0,
                             "iswctype(" + c + ", wctype(" + classifier.property() + "))");
            }
        }
    }

    @Test
    void iswctype_zero() throws Throwable {
        Assumptions.assumeTrue(Handles.available("iswctype"));
        for (int c = 0; c <= 0x7F; c++) {
            assertEquals(0, Wctype.iswctype(c, 0L));
        }
    }

    @Test
    void wctype_invalid() throws Throwable {
        Assumptions.assumeTrue(Handles.available("wctype"));
        try (var arena = Arena.ofConfined()) {
            assertEquals(0L, Wctype.wctype(arena, "nonexistent"));
            assertEquals(0L, Wctype.wctype("nonexistent"));
            assertEquals(Wctype.wctype(arena, "alpha"), Wctype.wctype("alpha"));
            assertEquals(0L, Wctype.wctype(arena, ""));
        }
    }

    @Test
    void wctype_segment() throws Throwable {
        Assumptions.assumeTrue(Handles.available("wctype"));
        try (var arena = Arena.ofConfined()) {
            assertEquals(Wctype.wctype(arena, "alpha"), Wctype.wctype(arena.allocateFrom("alpha")));
        }
    }

    @Test
    void wctype_iae() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class, () -> Wctype.wctype(MemorySegment.NULL));
            final var unterminated = arena.allocate(5L);
            unterminated.copyFrom(MemorySegment.ofArray("alpha".getBytes(StandardCharsets.US_ASCII)));
            assertThrows(IllegalArgumentException.class, () -> Wctype.wctype(unterminated));
            assertThrows(IllegalArgumentException.class, () -> Wctype.wctrans(unterminated));
            assertThrows(IllegalArgumentException.class, () -> Wctype.wctrans(MemorySegment.NULL));
            assertThrows(NullPointerException.class, () -> Wctype.wctype(null, "alpha"));
            assertThrows(NullPointerException.class, () -> Wctype.wctype(arena, null));
            assertThrows(NullPointerException.class, () -> Wctype.wctrans(null, "toupper"));
            assertThrows(NullPointerException.class, () -> Wctype.wctrans(arena, null));
            assertThrows(NullPointerException.class, () -> Wctype.wctype((String) null));
            assertThrows(NullPointerException.class, () -> Wctype.wctrans((String) null));
        }
    }

    @Test
    void desc_iae_darwin() {
        Assumptions.assumeTrue(Libc.current().filter(l -> l == Libc.DARWIN).isPresent());
        // wctype_t is uint32_t, and wctrans_t is int, on macOS
        assertThrows(IllegalArgumentException.class, () -> Wctype.iswctype('a', -1L));
        assertThrows(IllegalArgumentException.class, () -> Wctype.iswctype('a', 1L << 32));
        assertThrows(IllegalArgumentException.class, () -> Wctype.towctrans('a', 1L << 31));
        assertThrows(IllegalArgumentException.class, () -> Wctype.towctrans('a', Long.MIN_VALUE));
    }

    @Test
    void towlower_towupper() throws Throwable {
        Assumptions.assumeTrue(Handles.available("towlower") && Handles.available("towupper"));
        for (int c = 0; c <= 0x7F; c++) {
            assertEquals(isupper(c) ? c + ('a' - 'A') : c, Wctype.towlower(c), "towlower(" + c + ")");
            assertEquals(islower(c) ? c - ('a' - 'A') : c, Wctype.towupper(c), "towupper(" + c + ")");
        }
        assertEquals(Wctype.Macro.WEOF(), Wctype.towlower(Wctype.Macro.WEOF()));
        assertEquals(Wctype.Macro.WEOF(), Wctype.towupper(Wctype.Macro.WEOF()));
        for (final int wc : NON_CHARACTERS) {
            assertEquals(wc, Wctype.towlower(wc));
            assertEquals(wc, Wctype.towupper(wc));
        }
    }

    @Test
    void towctrans() throws Throwable {
        Assumptions.assumeTrue(Handles.available("towctrans") && Handles.available("wctrans"));
        try (var arena = Arena.ofConfined()) {
            final long tolower = Wctype.wctrans(arena, "tolower");
            final long toupper = Wctype.wctrans(arena, "toupper");
            assertNotEquals(0L, tolower);
            assertNotEquals(0L, toupper);
            assertEquals(tolower, Wctype.wctrans(arena.allocateFrom("tolower")));
            assertEquals(0L, Wctype.wctrans(arena, "nonexistent"));
            assertEquals(0L, Wctype.wctrans("nonexistent"));
            assertEquals(toupper, Wctype.wctrans("toupper"));
            for (int c = 0; c <= 0x17F; c++) {
                assertEquals(Wctype.towlower(c), Wctype.towctrans(c, tolower), "towctrans(" + c + ", tolower)");
                assertEquals(Wctype.towupper(c), Wctype.towctrans(c, toupper), "towctrans(" + c + ", toupper)");
                assertEquals(c, Wctype.towctrans(c, 0L), "towctrans(" + c + ", 0)");
            }
            assertEquals(Wctype.Macro.WEOF(), Wctype.towctrans(Wctype.Macro.WEOF(), toupper));
        }
    }

    @Test
    void unicode() throws Throwable {
        Assumptions.assumeTrue(utf8(), "not a UTF-8 locale");
        Assumptions.assumeTrue(Handles.available("towupper"));
        assertNotEquals(0, Wctype.iswalpha(0xE9)); // é
        assertNotEquals(0, Wctype.iswlower(0xE9));
        assertNotEquals(0, Wctype.iswupper(0xC9)); // É
        assertEquals(0xC9, Wctype.towupper(0xE9));
        assertEquals(0xE9, Wctype.towlower(0xC9));
        assertEquals(0x0391, Wctype.towupper(0x03B1)); // α -> Α
        assertNotEquals(0, Wctype.iswprint(0x1F600)); // 😀
        assertEquals(0, Wctype.iswalpha(0x1F600));
    }
}
