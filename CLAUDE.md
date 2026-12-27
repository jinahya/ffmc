# CLAUDE.md

## Branches

`sketch` is a sketch branch: work in progress, committed and pushed as it goes. Keep it; never delete it, rewrite
its pushed history, or merge it into another branch unless asked.

## Package layout

Each header package (`stdlib`, `stdio`, ...) holds the public API, its static class. Its helpers go in three
subpackages, which `module-info.java` does not export (never add them to `exports`); so their classes and members are
`public`, for the header package to reach them, and hidden from users:

- `<header>.function`: `_F_<name>`, the downcall handle of each C function; and helpers of the handles
  (`stdbit.function._ZeroExtend`).
- `<header>.macro`: `_M_<name>`, the function a macro expands to a call of; and `_Values`, the values known per C
  library (macros, sizes, layouts).
- `<header>.type`: `_T_<name>`, the layout of each C type.

## Java forms: pure Java mapping, like `Stdlib.getenv`

The static class of each header (`Stdlib`, `Stdio`, ...) is the only API. Next to the segment form of a function (taking
and returning `MemorySegment`s), a function that takes or returns a C string also has two Java forms, modelled on
`Stdlib.getenv(Arena, String)` and `Stdlib.getenv(String)`:

- `f(Arena arena, ...)`: `Objects.requireNonNull` on `arena` and each object parameter; strings copied with plain
  `arena.allocateFrom(String)`; the private raw wrapper `_f` called; the result converted (`char *` to `String`, C's
  `NULL` to `null`).
- `f(...)`: opens `Arena.ofConfined()` in try-with-resources and calls the first.

Rules:

- **Trust C; protect nothing.** The Java forms use only the JDK and the binding: no helpers of `internal.Segments`, no
  `require*`/`check*` guards, no read-only views, no embedded-NUL check. A wrong argument is the caller's undefined
  behaviour, as in C. (Shared helpers and guards may come back later; the segment forms still have theirs.)
- An output buffer is not a parameter: the Java form allocates it and returns a `String` (sized with a `NULL`/`0` first
  call where C allows, e.g. `snprintf`, `strxfrm`; otherwise C's size parameter is kept, e.g. `fgets`'s `n`,
  `strftime`'s `maxsize`).
- A result pointing into an input (`strchr`, `strstr`, ...) becomes the rest of that string, or `null`.
- `endptr` is omitted (`NULL` passed). `FILE *` stays a `MemorySegment`. Wide strings use `Wchar`'s
  `allocateFrom`/`getString`.
- No Java form where it would be meaningless or need pointer semantics: `strcpy`/`strcat` and wide versions, `mem*`,
  `strtok`, `strdup`, the `scanf` family, `mbstate_t` functions; nor where it would clash with the segment form by
  return type alone (`strerror(int)`; `asctime` has only the `Arena` form).

## Checking C signatures (including parameter names)

Before binding a C function, take its signature — return type, parameter types, and parameter names — from the
sources below, in this order of precedence. Java parameter names must be the C parameter names, exactly.

1. **The C standard**: the function's *Synopsis*. Normative for every function of the C standard library. The ISO
   standard is not free; use the WG14 drafts, whose content matches the published standards:
   - C23: [N3220](https://www.open-std.org/jtc1/sc22/wg14/www/docs/n3220.pdf)
   - C17: [N2176](https://www.open-std.org/jtc1/sc22/wg14/www/docs/n2176.pdf)
   - C11: [N1570](https://www.open-std.org/jtc1/sc22/wg14/www/docs/n1570.pdf)
2. **POSIX** (IEEE Std 1003.1-2024, Issue 8): one page per function, e.g.
   [malloc](https://pubs.opengroup.org/onlinepubs/9799919799/functions/malloc.html); replace `malloc` with the
   function's name. Normative for POSIX-only functions (`getline`, `strdup`, ...). For C standard functions, use it as a
   cross-check only: its parameter names may differ, e.g. `calloc(size_t nelem, size_t elsize)` in POSIX versus
   `calloc(size_t nmemb, size_t size)` in the C standard; the C standard wins.
3. **Not for names** (informative only): [cppreference](https://en.cppreference.com/w/c) (renames some parameters,
   e.g. `num` for `calloc`), the [glibc manual](https://www.gnu.org/software/libc/manual/),
   [Linux man-pages](https://man7.org/linux/man-pages/), macOS `man 3 <name>`, and the system headers (which use
   reserved names such as `__size`).

When citing a section, name the edition; sections were renumbered in C23:

| Header       | C11 / C17 (N1570, N2176) | C23 (N3220) |
|--------------|--------------------------|-------------|
| `<stdio.h>`  | §7.21                    | §7.23       |
| `<stdlib.h>` | §7.22                    | §7.24       |
| `<string.h>` | §7.24                    | §7.26       |
| `<math.h>`   | §7.12                    | §7.12       |
| memory management (`malloc`, `calloc`, `realloc`, `free`) | §7.22.3 | §7.24.3 |
| pseudo-random sequence generation (`rand`, `srand`)       | §7.22.2 | §7.24.2 |

Verified against the C standard drafts so far: `malloc(size)`, `calloc(nmemb, size)`, `realloc(ptr, size)`,
`free(ptr)`, `rand(void)`, `srand(seed)`, `puts(s)`, `fputs(s, stream)`, `fflush(stream)`, `ferror(stream)`,
`clearerr(stream)`, `feof(stream)`; and the rest of `<stdio.h>`, from both N1570 and N3220: `remove(filename)`,
`rename(old, new)` (`new_` in Java, a keyword), `tmpfile(void)`, `tmpnam(s)`, `fclose(stream)`,
`fopen(filename, mode)`, `freopen(filename, mode, stream)`, `setbuf(stream, buf)`, `setvbuf(stream, buf, mode, size)`,
`fprintf(stream, format, ...)`, `fscanf(stream, format, ...)`, `printf(format, ...)`, `scanf(format, ...)`,
`snprintf(s, n, format, ...)`, `sprintf(s, format, ...)`, `sscanf(s, format, ...)`, `fgetc(stream)`,
`fgets(s, n, stream)`, `fputc(c, stream)`, `getc(stream)`, `getchar(void)`, `putc(c, stream)`, `putchar(c)`,
`ungetc(c, stream)`, `fread(ptr, size, nmemb, stream)`, `fwrite(ptr, size, nmemb, stream)`, `fgetpos(stream, pos)`,
`fseek(stream, offset, whence)`, `fsetpos(stream, pos)`, `ftell(stream)`, `rewind(stream)`, `perror(s)`;
from `<stdlib.h>`: `abs(j)`, `getenv(name)`, `strtoll(nptr, endptr, base)`, `qsort(base, nmemb, size, compar)`;
from `<string.h>`: `strlen(s)`, `strcmp(s1, s2)`, `strerror(errnum)`; from `<math.h>`: `sqrt(x)`, `pow(x, y)`.
Bound from N3220 Synopses by batch 1 (C23): all of `<ctype.h>` (`int isalnum(int c)`, ...); the rest of `<string.h>`
and `<stdlib.h>`; the `double`/`float` functions of `<math.h>`. Note `powr(double y, double x)`: N3220's Synopsis
names the base `y`, though its Description says "x raised to the power y"; the Synopsis names are kept.
Bound from N3220 Synopses by batch 2 (C23): all of `<fenv.h>` (but the decimal rounding functions), `<inttypes.h>`,
`<locale.h>`, `<time.h>`, `<uchar.h>`, `<wchar.h>` (but the `va_list` ones), and `<wctype.h>`.
Bound from N3220 Synopses by batch 3 (C23): all of `<stdbit.h>` and `<threads.h>` (with `call_once`).
