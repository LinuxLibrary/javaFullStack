# 46 - Modern Java Features (8 → 21)

## Overview
Java has shipped a steady stream of language features since Java 8. This note
consolidates the most important modern features you'll use daily: `var`, switch
expressions, text blocks, `instanceof` pattern matching, records, sealed classes,
pattern matching for switch, and a few library additions. They reduce
boilerplate and make Java more expressive while preserving type safety.

## Why it matters
- Modern Java (11/17/21 LTS) is the standard for new projects (Spring Boot 3+).
- Records and sealed types model data and domains far more cleanly.
- Switch expressions and pattern matching eliminate error-prone boilerplate.

---

## Feature timeline
```mermaid
flowchart LR
    J8["Java 8<br/>lambdas, streams"] --> J11["Java 11 LTS<br/>var, HttpClient"]
    J11 --> J17["Java 17 LTS<br/>records, sealed, text blocks"]
    J17 --> J21["Java 21 LTS<br/>pattern switch, virtual threads"]
```

---

## `var` — local variable type inference (Java 10)
```java
var list = new ArrayList<String>();   // inferred: ArrayList<String>
var map = new HashMap<String, Integer>();
for (var entry : map.entrySet()) { /* ... */ }
```
- Local variables, loop variables, try-with-resources only — **not** fields,
  parameters, or return types.
- The variable is still **statically typed**; `var` is just less typing.
- Use when the type is obvious from the right-hand side; avoid when it hides
  intent (`var result = process();`).

---

## Text blocks (Java 15)
Multi-line strings without escaping:
```java
String json = """
    {
      "name": "Alice",
      "age": 30
    }
    """;
```
- Opens with `"""` + newline; incidental indentation is stripped.
- `\` at line end suppresses the newline; `\s` keeps a trailing space.

---

## Switch expressions (Java 14)
```java
String kind = switch (day) {
    case MON, TUE, WED, THU, FRI -> "weekday";
    case SAT, SUN               -> "weekend";
};
```
- Arrow form: no fall-through, no `break` needed.
- `yield` returns a value from a block arm:
  ```java
  int len = switch (s) {
      case null -> 0;
      default -> {
          int n = s.length();
          yield n;
      }
  };
  ```
- Multiple labels with commas; `case null` is allowed (Java 21).

---

## `instanceof` pattern matching (Java 16)
```java
// Before
if (obj instanceof String) {
    String s = (String) obj;
    System.out.println(s.length());
}

// After
if (obj instanceof String s) {
    System.out.println(s.length());   // s is in scope, no cast
}
```
Also works with negation and `&&`:
```java
if (!(obj instanceof String s)) return;
// s usable here
```

---

## Records (Java 16) — immutable data carriers
```java
public record Point(int x, int y) {
    // compact constructor for validation
    public Point {
        if (x < 0 || y < 0) throw new IllegalArgumentException();
    }
    public double dist() { return Math.hypot(x, y); }
}
```
- Auto-generates: private final fields, canonical constructor, accessors
  (`x()`, `y()`), `equals`, `hashCode`, `toString`.
- **Immutable** (final fields); ideal for DTOs, value objects, API models.
- Can implement interfaces, add methods/static methods, define additional
  constructors that delegate to the canonical one.
- Not for JPA entities (they need a no-arg constructor + mutable fields).

```mermaid
classDiagram
    class Point {
      <<record>>
      +int x
      +int y
      +Point(x,y)
      +x() int
      +y() int
      +equals() hashCode() toString()
    }
```

---

## Sealed classes/interfaces (Java 17)
Restrict which types may extend/implement:
```java
public sealed interface Shape
    permits Circle, Square, Triangle {}

public record Circle(double r) implements Shape {}
public record Square(double side) implements Shape {}
public record Triangle(double b, double h) implements Shape {}
```
- Subtypes must be `final`, `sealed`, or `non-sealed`.
- Enables **exhaustive** switch (compiler knows all cases).
- Great with records for closed algebraic data types.

```mermaid
flowchart TD
    Shape["sealed interface Shape"] --> Circle
    Shape --> Square
    Shape --> Triangle
    Circle -->|final record| X1["closed"]
    Square -->|final record| X2["closed"]
```

---

## Pattern matching for `switch` (Java 21)
```java
double area = switch (shape) {
    case Circle c   -> Math.PI * c.r() * c.r();
    case Square s   -> s.side() * s.side();
    case Triangle t -> 0.5 * t.b() * t.h();
};
```
- Type patterns, guards (`case Circle c when c.r() > 10 -> ...`), and
  **exhaustiveness** for sealed types (no `default` needed).
- Record deconstruction (Java 21 preview → newer):
  ```java
  case Point(int x, int y) -> x + y;
  ```

---

## Library additions worth knowing
| Feature | Example |
|---------|---------|
| `Optional` (8) | `opt.orElseThrow()` |
| `List.of`/`Map.of` (9) | immutable collections |
| `var` (10) | local inference |
| `String.isBlank/strip/repeat` (11) | text helpers |
| `Files.readString/writeString` (11) | file I/O one-liners |
| `HttpClient` (11) | modern HTTP client |
| `Stream.toList` (16) | unmodifiable list |
| `Optional.isEmpty` (11) | contrast with `isPresent` |
| Virtual threads (21) | `Thread.ofVirtual().start(...)` |

```java
List<String> names = List.of("a", "b");        // immutable
String text = Files.readString(Path.of("f.txt"));
List<Integer> xs = Stream.of(1, 2, 3).map(i -> i * 2).toList();
```

---

## Choose the right feature
```mermaid
flowchart TD
    Data{"Carrying immutable data?"} -->|yes| Record["record"]
    Data -->|no| Closed{"Fixed set of subtypes?"}
    Closed -->|yes| Sealed["sealed interface + records"]
    Closed -->|no| Branch{"Multi-way branching?"}
    Branch -->|yes| SwitchExpr["switch expression / pattern switch"]
    Branch -->|no| Local["var for obvious local types"]
```

## Common Pitfalls
- Using `var` when the type isn't obvious (hurts readability).
- Expecting records to be mutable (they are shallowly immutable).
- Using records as JPA/ORM entities (need no-arg ctor + mutability).
- Forgetting all permitted subtypes must be `final`/`sealed`/`non-sealed`.
- Assuming `switch` patterns are exhaustive without a sealed hierarchy.
- Relying on text-block indentation being significant (it's stripped).

## Revision Points
1. `var` is local-only and still statically typed.
2. Text blocks remove escaping for multi-line strings.
3. Switch expressions return values; arrows avoid fall-through.
4. Records generate accessors, `equals`, `hashCode`, `toString`.
5. Sealed types restrict subclasses and enable exhaustive switches.
6. Pattern matching removes casts and centralizes type-based logic.

## Practice Exercises

1. **Basic — `var` and text block.** Use `var` for an `ArrayList<String>` and a text block holding a two-line JSON snippet; print both. Expected: type inferred as `ArrayList<String>`; JSON keeps its newlines.
2. **Intermediate — Switch expression.** Map a `DayOfWeek` (and `null`) to `"weekday"`/`"weekend"`/`"none"` using an arrow `switch` expression with `case null`. Expected: `SAT → weekend`, `null → none`.
3. **Challenge — Sealed + record + pattern switch.** Define `sealed interface Shape permits Circle, Square`, records for each, and a `switch` computing `area` with no `default`. Expected: `Circle(2)` → `12.56` (rounded).
