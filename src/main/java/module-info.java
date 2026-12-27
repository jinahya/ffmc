import org.jspecify.annotations.NullMarked;

/**
 * Java bindings for a subset of the standard C library, implemented with the
 * Foreign Function &amp; Memory API.
 * <p>
 * Applications must grant native access to this module, e.g.
 * {@code --enable-native-access=ffmc}.
 */
@NullMarked
module ffmc {
    requires static transitive org.jspecify;

    exports com.github.jinahya.ffmc;
    exports com.github.jinahya.ffmc.fenv.macro;
    exports com.github.jinahya.ffmc.fenv.type;
    exports com.github.jinahya.ffmc.inttypes.type;
    exports com.github.jinahya.ffmc.locale.macro;
    exports com.github.jinahya.ffmc.locale.type;
    exports com.github.jinahya.ffmc.math.macro;
    exports com.github.jinahya.ffmc.stdbit.macro;
    exports com.github.jinahya.ffmc.stddef.type;
    exports com.github.jinahya.ffmc.stdio.macro;
    exports com.github.jinahya.ffmc.stdio.type;
    exports com.github.jinahya.ffmc.stdlib.macro;
    exports com.github.jinahya.ffmc.stdlib.type;
    exports com.github.jinahya.ffmc.threads.macro;
    exports com.github.jinahya.ffmc.threads.type;
    exports com.github.jinahya.ffmc.time.macro;
    exports com.github.jinahya.ffmc.time.type;
    exports com.github.jinahya.ffmc.uchar.type;
    exports com.github.jinahya.ffmc.wchar.macro;
    exports com.github.jinahya.ffmc.wchar.type;
    exports com.github.jinahya.ffmc.wctype.macro;
}
