package com.github.jinahya.ffmc.fenv;

import com.github.jinahya.ffmc.internal.Handles;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests of {@link Fenv}; each test that changes the floating-point environment restores it, with {@code fegetenv} and
 * {@code fesetenv}, in a {@code finally}, and does no Java floating-point arithmetic meanwhile.
 */
class FenvTest {

    @FunctionalInterface
    private interface Body {

        void run(Arena arena) throws Throwable;
    }

    /**
     * Runs the specified body, restoring the floating-point environment afterwards.
     */
    private static void withSavedEnv(final Body body) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            final var saved = arena.allocate(Fenv.fenv_t());
            assertEquals(0, Fenv.fegetenv(saved));
            try {
                body.run(arena);
            } finally {
                assertEquals(0, Fenv.fesetenv(saved));
            }
        }
    }

    /**
     * Initializes the holder of each function first; the initialization (the linking of a downcall handle) may
     * change the status flags of the thread, e.g. restore those of an earlier state.
     */
    @BeforeAll
    static void initializeHandles() throws Throwable {
        withSavedEnv(arena -> {
            final var flag = arena.allocate(Fenv.fexcept_t());
            final var env = arena.allocate(Fenv.fenv_t());
            Fenv.feclearexcept(0);
            Fenv.feraiseexcept(0);
            Fenv.fetestexcept(0);
            Fenv.fegetexceptflag(flag, 0);
            Fenv.fesetexceptflag(flag, 0);
            Fenv.fegetround();
            Fenv.fesetround(Fenv.fegetround());
            Fenv.fegetenv(env);
            Fenv.feholdexcept(env);
            Fenv.feupdateenv(env);
            if (Handles.available("fesetexcept")) {
                Fenv.fesetexcept(0);
                Fenv.fetestexceptflag(flag, 0);
            }
        });
    }

    private static int excepts() {
        return Fenv.Macro.FE_INVALID() | Fenv.Macro.FE_DIVBYZERO() | Fenv.Macro.FE_OVERFLOW()
               | Fenv.Macro.FE_UNDERFLOW() | Fenv.Macro.FE_INEXACT();
    }

    @Test
    void macros() {
        final var excepts = List.of(Fenv.Macro.FE_INVALID(), Fenv.Macro.FE_DIVBYZERO(), Fenv.Macro.FE_OVERFLOW(),
                                    Fenv.Macro.FE_UNDERFLOW(), Fenv.Macro.FE_INEXACT());
        for (final int e : excepts) {
            assertEquals(1, Integer.bitCount(e), "exception " + e);
            assertEquals(e, e & Fenv.Macro.FE_ALL_EXCEPT());
        }
        assertEquals(excepts.size(), new HashSet<>(excepts).size());
        final var rounds = List.of(Fenv.Macro.FE_TONEAREST(), Fenv.Macro.FE_UPWARD(), Fenv.Macro.FE_DOWNWARD(),
                                   Fenv.Macro.FE_TOWARDZERO());
        assertEquals(rounds.size(), new HashSet<>(rounds).size());
        rounds.forEach(r -> assertTrue(r >= 0));
        assertNotEquals(MemorySegment.NULL, Fenv.Macro.FE_DFL_ENV());
    }

    @Test
    void fegetroundIsToNearest() throws Throwable {
        assertEquals(Fenv.Macro.FE_TONEAREST(), Fenv.fegetround());
    }

    @Test
    void fesetround() throws Throwable {
        withSavedEnv(arena -> {
            assertEquals(0, Fenv.fesetround(Fenv.Macro.FE_UPWARD()));
            assertEquals(Fenv.Macro.FE_UPWARD(), Fenv.fegetround());
            assertEquals(0, Fenv.fesetround(Fenv.Macro.FE_TOWARDZERO()));
            assertEquals(Fenv.Macro.FE_TOWARDZERO(), Fenv.fegetround());
            assertNotEquals(0, Fenv.fesetround(-12345)); // not a rounding direction; not changed
            assertEquals(Fenv.Macro.FE_TOWARDZERO(), Fenv.fegetround());
        });
        assertEquals(Fenv.Macro.FE_TONEAREST(), Fenv.fegetround());
    }

    // The JVM may itself change the status flags of the thread between two downcalls (e.g. its own arithmetic raises
    // "inexact"); so each sequence below is of back-to-back downcalls, with segments allocated and macros read
    // beforehand, and only the bits raised by the test itself are checked afterwards.

    @Test
    void exceptions() throws Throwable {
        withSavedEnv(arena -> {
            final int all = excepts();
            final int divbyzero = Fenv.Macro.FE_DIVBYZERO();
            final var flag = arena.allocate(Fenv.fexcept_t());
            final int cleared = Fenv.feclearexcept(all);
            final int none = Fenv.fetestexcept(divbyzero);
            final int raised = Fenv.feraiseexcept(divbyzero);
            final int one = Fenv.fetestexcept(divbyzero);
            final int got = Fenv.fegetexceptflag(flag, all);
            final int cleared2 = Fenv.feclearexcept(all);
            final int none2 = Fenv.fetestexcept(divbyzero);
            final int set = Fenv.fesetexceptflag(flag, divbyzero);
            final int one2 = Fenv.fetestexcept(divbyzero);
            assertEquals(List.of(0, 0, 0, divbyzero, 0, 0, 0, 0, divbyzero),
                         List.of(cleared, none, raised, one, got, cleared2, none2, set, one2));
        });
    }

    @Test
    void fetestexceptflag() throws Throwable {
        assumeTrue(Handles.available("fetestexceptflag"));
        withSavedEnv(arena -> {
            final int all = excepts();
            final int divbyzero = Fenv.Macro.FE_DIVBYZERO();
            final var flag = arena.allocate(Fenv.fexcept_t());
            Fenv.feclearexcept(all);
            Fenv.feraiseexcept(divbyzero);
            final int got = Fenv.fegetexceptflag(flag, all);
            final int tested = Fenv.fetestexceptflag(flag, divbyzero);
            assertEquals(List.of(0, divbyzero), List.of(got, tested));
        });
    }

    @Test
    void fesetexcept() throws Throwable {
        assumeTrue(Handles.available("fesetexcept"));
        withSavedEnv(arena -> {
            final int all = excepts();
            final int overflow = Fenv.Macro.FE_OVERFLOW();
            Fenv.feclearexcept(all);
            final int set = Fenv.fesetexcept(overflow);
            final int tested = Fenv.fetestexcept(overflow);
            assertEquals(List.of(0, overflow), List.of(set, tested));
        });
    }

    @Test
    void feholdexceptAndFeupdateenv() throws Throwable {
        withSavedEnv(arena -> {
            final int all = excepts();
            final int invalid = Fenv.Macro.FE_INVALID();
            final int divbyzero = Fenv.Macro.FE_DIVBYZERO();
            final var env = arena.allocate(Fenv.fenv_t());
            Fenv.feclearexcept(all);
            Fenv.feraiseexcept(invalid);
            final int held = Fenv.feholdexcept(env); // saves, and clears the flags
            final int none = Fenv.fetestexcept(invalid | divbyzero);
            Fenv.feraiseexcept(divbyzero);
            final int updated = Fenv.feupdateenv(env); // restores INVALID, and raises DIVBYZERO again
            final int both = Fenv.fetestexcept(invalid | divbyzero);
            assertEquals(List.of(0, 0, 0, invalid | divbyzero), List.of(held, none, updated, both));
        });
    }

    @Test
    void fesetenvDefault() throws Throwable {
        withSavedEnv(arena -> {
            final int downward = Fenv.Macro.FE_DOWNWARD();
            final int tonearest = Fenv.Macro.FE_TONEAREST();
            final int divbyzero = Fenv.Macro.FE_DIVBYZERO();
            final var dfl = Fenv.Macro.FE_DFL_ENV();
            final int rounded = Fenv.fesetround(downward);
            final int raised = Fenv.feraiseexcept(divbyzero);
            final int set = Fenv.fesetenv(dfl);
            final int round = Fenv.fegetround();
            final int tested = Fenv.fetestexcept(divbyzero);
            assertEquals(List.of(0, 0, 0, tonearest, 0), List.of(rounded, raised, set, round, tested));
        });
    }

    @Test
    void modes() throws Throwable {
        assumeTrue(Handles.available("fegetmode"));
        withSavedEnv(arena -> {
            final var mode = arena.allocate(Fenv.femode_t());
            assertEquals(0, Fenv.fegetmode(mode));
            assertEquals(0, Fenv.fesetround(Fenv.Macro.FE_UPWARD()));
            assertEquals(0, Fenv.fesetmode(mode));
            assertEquals(Fenv.Macro.FE_TONEAREST(), Fenv.fegetround());
            assertEquals(0, Fenv.fesetround(Fenv.Macro.FE_UPWARD()));
            assertEquals(0, Fenv.fesetmode(Fenv.Macro.FE_DFL_MODE()));
            assertEquals(Fenv.Macro.FE_TONEAREST(), Fenv.fegetround());
        });
    }

    @Test
    void femodeUnsupportedWithoutIt() {
        assumeTrue(!Handles.available("fegetmode"));
        assertThrows(UnsupportedOperationException.class, Fenv::femode_t);
    }

    @Test
    void checksArguments() {
        try (var arena = Arena.ofConfined()) {
            assertThrows(IllegalArgumentException.class, () -> Fenv.fegetenv(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Fenv.fegetenv(arena.allocate(1L)));
            assertThrows(IllegalArgumentException.class, () -> Fenv.fesetenv(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Fenv.feupdateenv(arena.allocate(1L)));
            assertThrows(IllegalArgumentException.class, () -> Fenv.feholdexcept(MemorySegment.NULL));
            assertThrows(IllegalArgumentException.class, () -> Fenv.fegetexceptflag(arena.allocate(1L), 0));
            assertThrows(IllegalArgumentException.class, () -> Fenv.fesetexceptflag(MemorySegment.NULL, 0));
            assertThrows(IllegalArgumentException.class, () -> Fenv.fetestexceptflag(MemorySegment.NULL, 0));
            // a bit not in FE_ALL_EXCEPT
            final int bad = Integer.lowestOneBit(~Fenv.Macro.FE_ALL_EXCEPT());
            assertThrows(IllegalArgumentException.class, () -> Fenv.feclearexcept(bad));
            assertThrows(IllegalArgumentException.class, () -> Fenv.feraiseexcept(bad));
            assertThrows(IllegalArgumentException.class, () -> Fenv.fetestexcept(bad));
        }
    }

    @Test
    void rejectsReadOnlyOutputs() {
        try (var arena = Arena.ofConfined()) {
            final var env = arena.allocate(Fenv.fenv_t()).asReadOnly();
            assertEquals("envp is read-only",
                         assertThrows(IllegalArgumentException.class, () -> Fenv.fegetenv(env)).getMessage());
            assertThrows(IllegalArgumentException.class, () -> Fenv.feholdexcept(env));
            final var flag = arena.allocate(Fenv.fexcept_t()).asReadOnly();
            assertEquals("flagp is read-only",
                         assertThrows(IllegalArgumentException.class, () -> Fenv.fegetexceptflag(flag, 0))
                                 .getMessage());
        }
    }

    @Test
    void readOnlyInputsAreAccepted() throws Throwable {
        withSavedEnv(arena -> {
            final var env = arena.allocate(Fenv.fenv_t());
            assertEquals(0, Fenv.fegetenv(env));
            assertEquals(0, Fenv.fesetenv(env.asReadOnly()));
        });
    }
}
