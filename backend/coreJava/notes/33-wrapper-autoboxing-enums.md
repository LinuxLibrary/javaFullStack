# 33 - Wrapper Classes, Autoboxing & Enums

## Overview
Java has primitive types (`int`, `double`, ...) and **wrapper classes**
(`Integer`, `Double`, ...) that make primitives usable as objects. **Autoboxing**
converts automatically between them. **Enums** are a special class type for a
fixed set of constants.

## Why it matters
- Generics and collections require objects (`List<Integer>`, not `List<int>`).
- Wrappers provide utility methods (`Integer.parseInt`, `Double.isNaN`).
- Enums give type-safe constants with behavior.
- Autoboxing pitfalls cause subtle `NullPointerException`s and `==` bugs.

## Diagram — Primitive ↔ Wrapper
```mermaid
flowchart LR
    int -->|"autoboxing - valueOf"| Integer
    Integer -->|"unboxing - intValue"| int
    double -->|autoboxing| Double
    boolean -->|autoboxing| Boolean
```

## Wrapper classes
| Primitive | Wrapper |
|-----------|---------|
| byte | Byte |
| short | Short |
| int | Integer |
| long | Long |
| float | Float |
| double | Double |
| char | Character |
| boolean | Boolean |

```java
Integer i = Integer.valueOf(42);   // preferred (caches -128..127)
int n = i.intValue();
int parsed = Integer.parseInt("123");
String hex = Integer.toHexString(255); // "ff"
```

## Autoboxing & unboxing
```java
List<Integer> nums = new ArrayList<>();
nums.add(5);              // autobox: Integer.valueOf(5)
int first = nums.get(0);  // unbox: intValue()
```

## The `==` trap
```java
Integer a = 127, b = 127;
System.out.println(a == b);   // true  (cached)
Integer c = 128, d = 128;
System.out.println(c == d);   // false (not cached)
System.out.println(c.equals(d)); // true
```
The `Integer` cache covers -128..127 by default. **Always use `.equals()`** for
wrapper value comparison.

## Wrapper cache
```mermaid
flowchart LR
    v["Integer.valueOf(x)"] -->|"-128 <= x <= 127"| cache["return cached instance"]
    v -->|"outside range"| new["new Integer(x)"]
```

## Parsing & formatting
```java
int x = Integer.parseInt("42");
double d = Double.parseDouble("3.14");
String s = String.valueOf(42);        // "42"
String f = String.format("%.2f", 3.14159); // "3.14"
```

## Enums
An enum is a special class with a fixed set of instances.

```java
public enum Status {
    PENDING, ACTIVE, SUSPENDED, DELETED
}

Status s = Status.ACTIVE;
System.out.println(s.name());     // ACTIVE
System.out.println(s.ordinal());  // 1
```

### Enum with fields and methods
```java
public enum Planet {
    MERCURY(3.303e+23, 2.4397e6),
    EARTH(5.976e+24, 6.37814e6);

    private final double mass;
    private final double radius;

    Planet(double mass, double radius) {
        this.mass = mass;
        this.radius = radius;
    }

    public double surfaceGravity() {
        return 6.67300E-11 * mass / (radius * radius);
    }
}
```

### Enum with abstract behavior
```java
public enum Operation {
    ADD { public int apply(int a, int b) { return a + b; } },
    MUL { public int apply(int a, int b) { return a * b; } };

    public abstract int apply(int a, int b);
}
```

### Using enums in `switch`
```java
switch (s) {
    case ACTIVE -> System.out.println("On");
    case DELETED -> System.out.println("Gone");
    default -> System.out.println("Other");
}
```

## Common Pitfalls
- Comparing wrappers with `==`.
- Unboxing `null` → `NullPointerException`:
  ```java
  Integer x = null;
  int y = x;   // NPE
  ```
- Assuming enum `ordinal()` is stable across releases (do not persist it).
- Overusing wrappers in hot loops (boxing overhead).
- `Double.NaN == Double.NaN` is false — use `Double.isNaN`.

## Revision Points
1. Wrappers make primitives objects; generics need them.
2. Autoboxing uses `valueOf`, which caches small values.
3. Compare wrappers with `.equals()`.
4. Enums are type-safe, can hold fields/methods/abstract behavior.
5. Beware unboxing `null`.

## Practice Exercises

1. **Basic — Autobox into a list.** Create `List<Integer> nums`, `add(5)` and `add(10)`, then unbox the first element into an `int`. Expected output: `5`.
2. **Intermediate — Cache trap.** Compare `Integer.valueOf(127)` pairs and `Integer.valueOf(128)` pairs using `==` and `.equals()`. Expected: `true false true`.
3. **Challenge — Enum calculator.** Define `enum Operation` with `ADD`/`SUB`/`MUL` and an abstract `apply(int a, int b)`. Loop over `Operation.values()` applying `6` and `3`. Expected: `9 3 18`.
