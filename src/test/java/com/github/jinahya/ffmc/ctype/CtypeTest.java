package com.github.jinahya.ffmc.ctype;

import com.github.jinahya.ffmc.internal.Handles;
import com.github.jinahya.ffmc.stdio.Stdio;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.function.IntPredicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link Ctype}; only ASCII characters have expected results, as the others depend on the current C locale.
 */
class CtypeTest {

    @FunctionalInterface
    interface CtypeFunction {

        int apply(int c) throws Throwable;
    }

    record Classifier(String name, CtypeFunction function, IntPredicate expected) {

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
                new Classifier("isalnum", Ctype::isalnum, c -> isupper(c) || islower(c) || isdigit(c)),
                new Classifier("isalpha", Ctype::isalpha, c -> isupper(c) || islower(c)),
                new Classifier("isblank", Ctype::isblank, c -> c == ' ' || c == '\t'),
                new Classifier("iscntrl", Ctype::iscntrl, c -> c <= 0x1F || c == 0x7F),
                new Classifier("isdigit", Ctype::isdigit, CtypeTest::isdigit),
                new Classifier("isgraph", Ctype::isgraph, c -> isprint(c) && c != ' '),
                new Classifier("islower", Ctype::islower, CtypeTest::islower),
                new Classifier("isprint", Ctype::isprint, CtypeTest::isprint),
                new Classifier("ispunct", Ctype::ispunct,
                               c -> isprint(c) && !isspace(c) && !isupper(c) && !islower(c) && !isdigit(c)),
                new Classifier("isspace", Ctype::isspace, CtypeTest::isspace),
                new Classifier("isupper", Ctype::isupper, CtypeTest::isupper),
                new Classifier("isxdigit", Ctype::isxdigit,
                               c -> isdigit(c) || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))
        );
    }

    @ParameterizedTest
    @MethodSource("classifiers")
    void classify(final Classifier classifier) throws Throwable {
        Assumptions.assumeTrue(Handles.available(classifier.name()));
        for (int c = 0; c <= 0x7F; c++) {
            assertEquals(classifier.expected().test(c), classifier.function().apply(c) != 0,
                         classifier.name() + "(" + c + ")");
        }
        assertEquals(0, classifier.function().apply(Stdio.Macro.EOF()), classifier.name() + "(EOF)");
        for (int c = 0x80; c <= 0xFF; c++) {
            final var d = c;
            assertDoesNotThrow(() -> classifier.function().apply(d)); // locale-specific
        }
    }

    @ParameterizedTest
    @MethodSource("classifiers")
    void classify_iae_invalid(final Classifier classifier) {
        for (final int c : new int[] {-2, -128, 0x100, Integer.MIN_VALUE, Integer.MAX_VALUE}) {
            assertThrows(IllegalArgumentException.class, () -> classifier.function().apply(c),
                         classifier.name() + "(" + c + ")");
        }
    }

    @Test
    void tolower() throws Throwable {
        Assumptions.assumeTrue(Handles.available("tolower"));
        for (int c = 0; c <= 0x7F; c++) {
            assertEquals(isupper(c) ? c + ('a' - 'A') : c, Ctype.tolower(c), "tolower(" + c + ")");
        }
        assertEquals(Stdio.Macro.EOF(), Ctype.tolower(Stdio.Macro.EOF()));
        for (int c = 0x80; c <= 0xFF; c++) {
            Ctype.tolower(c); // locale-specific
        }
    }

    @Test
    void toupper() throws Throwable {
        Assumptions.assumeTrue(Handles.available("toupper"));
        for (int c = 0; c <= 0x7F; c++) {
            assertEquals(islower(c) ? c - ('a' - 'A') : c, Ctype.toupper(c), "toupper(" + c + ")");
        }
        assertEquals(Stdio.Macro.EOF(), Ctype.toupper(Stdio.Macro.EOF()));
        for (int c = 0x80; c <= 0xFF; c++) {
            Ctype.toupper(c); // locale-specific
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {-2, -128, 0x100, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void tolower_toupper_iae_invalid(final int c) {
        assertThrows(IllegalArgumentException.class, () -> Ctype.tolower(c));
        assertThrows(IllegalArgumentException.class, () -> Ctype.toupper(c));
    }
}
