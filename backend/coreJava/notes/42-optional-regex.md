# 42 - Optional, Regular Expressions & Miscellaneous APIs

## Overview
This note covers small but important modern Java APIs: `Optional` (null-safety),
regular expressions (`java.util.regex`), `Random`/`SecureRandom`, and `System`
utilities.

## Optional
`Optional<T>` is a container that may or may not hold a value. It makes the
possibility of absence **explicit** in the type system.

```java
Optional<String> findName(long id) {
    return id == 1 ? Optional.of("Arjun") : Optional.empty();
}

String name = findName(1).orElse("Unknown");
findName(2).ifPresentOrElse(
    System.out::println,
    () -> System.out.println("not found"));
```

### Common methods
| Method | Purpose |
|--------|---------|
| `of(x)` | Wrap non-null (throws if null) |
| `ofNullable(x)` | Wrap may-be-null |
| `empty()` | Empty optional |
| `isPresent()` / `isEmpty()` | Check |
| `get()` | Unwrap (avoid; can throw) |
| `orElse(x)` | Default value |
| `orElseGet(supplier)` | Lazy default |
| `orElseThrow()` | Throw if empty |
| `map` / `flatMap` / `filter` | Transform chain |

```java
String upper = Optional.ofNullable(input)
    .filter(s -> !s.isBlank())
    .map(String::toUpperCase)
    .orElse("N/A");
```

### Anti-patterns
- Using `Optional` as a field or method parameter (prefer overloading /
  nullability annotations).
- Calling `get()` without `isPresent()`.
- `Optional.of(null)` → `NullPointerException`.
- Wrapping collections in `Optional` (return empty collection instead).

## Regular Expressions
The `java.util.regex` package provides `Pattern` and `Matcher`.

```java
Pattern email = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");
Matcher m = email.matcher("arjun@example.com");
System.out.println(m.matches());   // true
```

### Common regex syntax
| Token | Meaning |
|-------|---------|
| `.` | Any char |
| `\d` / `\w` / `\s` | Digit / word / whitespace |
| `*` `+` `?` | 0+, 1+, 0/1 |
| `{n,m}` | Repetition range |
| `^` `$` | Start / end |
| `[]` | Character class |
| `()` | Group |
| `|` | Alternation |
| `(?i)` | Case-insensitive flag |

```java
String text = "Call 98765 43210 or 12345 67890";
Matcher m = Pattern.compile("\\d{5}\\s\\d{5}").matcher(text);
while (m.find()) System.out.println(m.group());
```

### Precompile patterns
Compile once, reuse the `Pattern` (thread-safe); `Matcher` is not thread-safe.
```java
static final Pattern PHONE = Pattern.compile("\\d{10}");
```

### Replace / split
```java
"a1b2c3".replaceAll("\\d", "-");   // "a-b-c-"
"a,b;c".split("[,;]");             // [a, b, c]
```

## Random & SecureRandom
```java
Random r = new Random();
int dice = r.nextInt(6) + 1;       // 1..6

SecureRandom secure = new SecureRandom();
byte[] token = new byte[16];
secure.nextBytes(token);

// Java 17+ generator API
RandomGenerator gen = RandomGenerator.of("L64X128MixRandom");
```

- Use `Random` for simulations/games.
- Use `SecureRandom` for tokens, OTPs, passwords.

## System utilities
```java
long start = System.nanoTime();
System.out.println(System.getProperty("java.version"));
System.out.println(System.getenv("HOME"));
System.arraycopy(src, 0, dst, 0, len);
```

## Common Pitfalls
- Using `Optional.get()` unchecked.
- Recompiling `Pattern` in loops (performance).
- Catastrophic backtracking with greedy `.*.*` patterns.
- Using `Random` for security tokens.
- Confusing `matches()` (whole string) with `find()` (substring).

## Revision Points
1. `Optional` makes absence explicit — avoid `get()`.
2. Compile regex once; reuse `Pattern`.
3. `SecureRandom` for security-sensitive randomness.
4. `matches()` = full match, `find()` = search.
5. `System.arraycopy` is a fast bulk copy.

## Practice Exercises

1. **Basic — Optional default.** Implement `findName(long id)` returning `Optional.of("Arjun")` for `1` else `Optional.empty()`, then call `orElse("Unknown")` with `2`. Expected output: `Unknown`.
2. **Intermediate — Find phone numbers.** Compile `Pattern.compile("\\d{5}\\s\\d{5}")` once and `find()` all matches in `"Call 98765 43210 or 12345 67890"`. Expected: `98765 43210` then `12345 67890`.
3. **Challenge — Secure token.** Fill a 16-byte array with `SecureRandom.nextBytes`, hex-encode it, and validate against `[0-9a-f]{32}`. Expected: `valid=true` (token length 32).
