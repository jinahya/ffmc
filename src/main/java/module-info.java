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
    requires static jakarta.validation;
    requires static transitive org.jspecify;

    exports com.github.jinahya.ffmc.ctype;
    exports com.github.jinahya.ffmc.fenv;
    exports com.github.jinahya.ffmc.inttypes;
    exports com.github.jinahya.ffmc.locale;
    exports com.github.jinahya.ffmc.math;
    exports com.github.jinahya.ffmc.stdbit;
    exports com.github.jinahya.ffmc.stddef;
    exports com.github.jinahya.ffmc.stdio;
    exports com.github.jinahya.ffmc.stdlib;
    exports com.github.jinahya.ffmc.string;
    exports com.github.jinahya.ffmc.threads;
    exports com.github.jinahya.ffmc.time;
    exports com.github.jinahya.ffmc.uchar;
    exports com.github.jinahya.ffmc.wchar;
    exports com.github.jinahya.ffmc.wctype;
}
