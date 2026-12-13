# 47 - Records & Sealed Types

## Overview
**Records** (Java 16) and **sealed** classes/interfaces (Java 17) are the two
language features that most change how Java models data and domains. Records
are compact immutable data carriers; sealed types constrain their inheritance
hierarchy. Together they enable **exhaustive pattern matching** and safer,
self-documenting domain models.

## Why it matters
- Records eliminate hundreds of lines of getters/`equals`/`hashCode` boilerplate.
- Sealed types make invalid states unrepresentable and hierarchies explicit.
- Combined with pattern switch, they replace verbose visitor patterns.

---

## Records in depth

### Canonical form
```java
public record Money(java.math.BigDecimal amount, String currency) {}
```
Generated automatically:
- `private final` fields `amount`, `currency`
- canonical constructor
- accessors `amount()`, `currency()` (no `get` prefix)
- `equals`, `hashCode`, `toString`

```mermaid
classDiagram
    class Money {
      <<record>>
      -BigDecimal amount
      -String currency
      +Money(amount, currency)
      +amount() BigDecimal
      +currency() String
      +equals(Object) boolean
      +hashCode() int
      +toString() String
    }
```

### Compact constructor (validation)
```java
public record Money(BigDecimal amount, String currency) {
    public Money {
        if (amount == null || amount.signum() < 0)
            throw new IllegalArgumentException("amount must be >= 0");
        if (currency == null || currency.length() != 3)
            throw new IllegalArgumentException("bad currency");
    }
}
```
No parameter list — it validates/normalizes before fields are assigned.

### Derived & custom members
```java
public record Point(int x, int y) {
    public Point(int v) { this(v, v); }       // delegating ctor
    public double magnitude() { return Math.hypot(x, y); }
    public Point move(int dx, int dy) { return new Point(x + dx, y + dy); }
    public static Point origin() { return new Point(0, 0); }
}
```

### Immutability is shallow
```java
record Team(String name, java.util.List<String> members) {}
Team t = new Team("A", java.util.List.of("x"));
// t.members().add(...) throws — List.of is immutable
// but if you pass an ArrayList, the caller can still mutate it!
```
Defensive copy in the compact constructor:
```java
public Team {
    members = java.util.List.copyOf(members);
}
```

### Records vs classes
| Aspect | Record | Class |
|--------|--------|-------|
| State | final fields from components | any |
| Boilerplate | generated | manual |
| Mutability | immutable | variable |
| Inheritance | cannot extend classes | yes |
| Extends | can implement interfaces | classes + interfaces |
| Use | DTOs, values, tuple-like | behavior-rich objects |

> Records **cannot** extend a class (they implicitly extend `Record`) and
> cannot add instance fields beyond their components.

---

## Sealed types in depth

```java
public sealed interface Payment permits Card, Upi, Cash {}

public final class Card implements Payment {
    public final String number;
    Card(String number) { this.number = number; }
}
public final class Upi implements Payment {
    public final String vpa;
    Upi(String vpa) { this.vpa = vpa; }
}
public final class Cash implements Payment {}
```

### Rules
- `permits` lists allowed direct subtypes (may be omitted if all are in the
  same file and declared together — compiler infers them).
- Each permitted subtype must declare itself `final`, `sealed`, or `non-sealed`.
- Sealed types can be classes or interfaces; records are implicitly `final`.

```mermaid
flowchart TD
    P["sealed interface Payment"] -->|final| Card
    P -->|final| Upi
    P -->|final| Cash
    P -.->|not permitted| Other["OtherPayment ❌ compile error"]
```

### `non-sealed` — reopen a branch
```java
public non-sealed class Base implements Payment {}
// Extensible again, but still counts as a known subtype for exhaustiveness.
```

### Nested sealed hierarchies
```java
public sealed interface Expr permits Expr.Num, Expr.Add {
    record Num(int v) implements Expr {}
    record Add(Expr left, Expr right) implements Expr {}
}
```
Records declared inside a sealed interface are implicitly permitted.

---

## Exhaustive pattern matching
Because the compiler knows every subtype, `switch` needs no `default`:
```java
static String describe(Payment p) {
    return switch (p) {
        case Card c -> "Card ending " + c.number.substring(c.number.length() - 4);
        case Upi u  -> "UPI " + u.vpa;
        case Cash c -> "Cash";
    };
}
```
Add a new permitted subtype and this switch **fails to compile** until handled —
a powerful safety net.

### Guards
```java
String label = switch (p) {
    case Card c when c.number.startsWith("4") -> "Visa";
    case Card c -> "Other card";
    case Upi u -> u.vpa;
    case Cash c -> "Cash";
};
```

### Expression evaluator (classic use)
```java
sealed interface Expr permits Num, Add, Mul {}
record Num(int v) implements Expr {}
record Add(Expr l, Expr r) implements Expr {}
record Mul(Expr l, Expr r) implements Expr {}

static int eval(Expr e) {
    return switch (e) {
        case Num n          -> n.v();
        case Add(Expr l, Expr r) -> eval(l) + eval(r); // record deconstruction
        case Mul(Expr l, Expr r) -> eval(l) * eval(r);
    };
}
```

---

## Where to use them
```mermaid
flowchart TD
    Q{"Modeling domain?"}
    Q -->|immutable value| Record["record"]
    Q -->|finite variants| Sealed["sealed interface"]
    Q -->|variants + data| Both["sealed interface + records"]
    Q -->|needs mutation/JPA| Plain["plain class"]
```

- **Records**: API DTOs, value objects, config snapshots, method return
  tuples, map keys (immutable + value equality).
- **Sealed**: discriminated unions, expression trees, result types
  (`Success`/`Failure`), state machines, plugin categories.

---

## Common Pitfalls
- Using records as JPA entities (need no-arg ctor + mutable state).
- Assuming records deep-copy mutable components (do defensive copies).
- Forgetting all sealed subtypes must be `final`/`sealed`/`non-sealed`.
- Expecting records to extend a class.
- Adding instance fields by hand to a record (not allowed).
- Using `permits` without declaring subtypes in the same package/module context.
- Overusing sealed for open extension points (defeats the purpose).

## Revision Points
1. Records auto-generate fields, ctor, accessors, `equals/hashCode/toString`.
2. Compact constructors validate/normalize without a parameter list.
3. Record immutability is **shallow** — copy mutable components.
4. Sealed types list permitted subtypes; subtypes are final/sealed/non-sealed.
5. Sealed + records + pattern switch = exhaustive, safe branching.
6. Records extend `Record`, implement interfaces, can't extend classes.

## Practice Exercises

1. **Basic — Validate a record.** Create `record Money(BigDecimal amount, String currency)` with a compact constructor rejecting negative amounts or non-3-letter currencies. Input: `new Money(-1, "USD")`. Expected: `IllegalArgumentException`.
2. **Intermediate — Defensive copy.** Define `record Team(String name, List<String> members)` copying via `List.copyOf`, then mutate the original list. Expected: the record's list is unchanged; the mutation has no effect on it.
3. **Challenge — Exhaustive payment switch.** With `sealed interface Payment permits Card, Upi, Cash`, write a `switch` describing each with no `default`. Expected: adding a new permitted subtype fails compilation until handled.
