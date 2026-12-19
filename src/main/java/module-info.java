/**
 * Java bindings for a subset of the standard C library, implemented with the
 * Foreign Function &amp; Memory API.
 * <p>
 * Applications must grant native access to this module, e.g.
 * {@code --enable-native-access=ffmc}.
 */
module ffmc {
    exports com.github.jinahya.ffmc.ctype;
    exports com.github.jinahya.ffmc.math;
    exports com.github.jinahya.ffmc.stddef;
    exports com.github.jinahya.ffmc.stdio;
    exports com.github.jinahya.ffmc.stdlib;
    exports com.github.jinahya.ffmc.string;
}
