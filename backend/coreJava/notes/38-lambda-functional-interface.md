# 38 - Lambda Expressions & Functional Interfaces

## Overview
A **lambda** is a concise way to implement a functional interface (an interface
with a single abstract method). Lambdas bring functional programming to Java and
power the Streams API.

## Why it matters
- Less boilerplate than anonymous classes.
- Enables passing behavior as data (callbacks, strategies).
- Foundation for `java.util.function` and `Stream`.

## Diagram — Lambda as a functional interface
```mermaid
flowchart LR
    L["(a, b) -> a + b"] --> FI["@FunctionalInterface BinaryOperator&lt;Integer&gt;"]
    FI --> M["int apply(int a, int b)"]
```

## Functional interface
```java
@FunctionalInterface
interface Calculator {
    int operate(int a, int b);
}

Calculator add = (a, b) -> a + b;
Calculator mul = (a, b) -> a * b;
System.out.println(add.operate(2, 3)); // 5
```
- Exactly one abstract method.
- Can have `default`/`static` methods.
- `@FunctionalInterface` triggers a compile-time check.

## Lambda syntax
```java
() -> 42                          // no params
x -> x * 2                        // one param (parens optional)
(a, b) -> a + b                   // multiple params
(String s) -> s.length()          // typed
s -> {                            // block body
    System.out.println(s);
    return s.length();
}
```

## Built-in functional interfaces (`java.util.function`)
| Interface | Method | Meaning |
|-----------|--------|---------|
| `Function<T,R>` | `R apply(T)` | transform |
| `BiFunction<T,U,R>` | `R apply(T,U)` | two-arg transform |
| `Predicate<T>` | `boolean test(T)` | condition |
| `Consumer<T>` | `void accept(T)` | side effect |
| `Supplier<T>` | `T get()` | factory |
| `UnaryOperator<T>` | `T apply(T)` | same-type transform |
| `BinaryOperator<T>` | `T apply(T,T)` | same-type combine |
| `Runnable` | `void run()` | no arg, no return |
| `Callable<V>` | `V call()` | no arg, returns |

```java
Function<String, Integer> len = String::length;
Predicate<String> empty = String::isEmpty;
Consumer<String> print = System.out::println;
Supplier<List<String>> factory = ArrayList::new;
BinaryOperator<Integer> sum = Integer::sum;
```

## Method references
| Type | Syntax | Example |
|------|--------|---------|
| Static method | `Class::staticMethod` | `Integer::parseInt` |
| Instance method on object | `obj::method` | `System.out::println` |
| Instance method on type | `Class::instanceMethod` | `String::toUpperCase` |
| Constructor | `Class::new` | `ArrayList::new` |

## Variable capture
Lambdas can capture local variables only if they are **effectively final**.
```java
int factor = 3;
Function<Integer, Integer> times = x -> x * factor; // ok, never reassigned
```
They can freely use instance/static fields.

## Functional composition
```java
Function<Integer, Integer> inc = x -> x + 1;
Function<Integer, Integer> dbl = x -> x * 2;

System.out.println(inc.andThen(dbl).apply(5));   // (5+1)*2 = 12
System.out.println(inc.compose(dbl).apply(5));   // (5*2)+1 = 11
System.out.println(((Predicate<String>) String::isEmpty)
        .negate().test("hi"));                   // true
```

## Strategy pattern with lambdas
```java
enum Discount {
    NONE(v -> v),
    FESTIVE(v -> v * 0.9),
    CLEARANCE(v -> v * 0.5);

    private final UnaryOperator<Double> op;
    Discount(UnaryOperator<Double> op) { this.op = op; }
    double apply(double v) { return op.apply(v); }
}
```

## Common Pitfalls
- Using lambdas where a named method improves readability.
- Capturing mutable locals (compile error).
- Bloating lambdas with complex logic → extract a method.
- Confusing `Function` with `BiFunction`/`UnaryOperator`.
- Ignoring checked exceptions inside lambdas (CompletableFuture wraps them).

## Revision Points
1. Lambda = implementation of a functional interface.
2. `java.util.function` provides the common shapes.
3. Method references are shorthand for lambdas.
4. Captured locals must be effectively final.
5. Lambdas + Streams = declarative data processing.

## Practice Exercises

1. **Basic — Implement a functional interface.** Define `@FunctionalInterface interface Calculator { int operate(int a, int b); }`, create `add = (a, b) -> a + b`, and call `operate(2, 3)`. Expected output: `5`.
2. **Intermediate — Compose functions.** With `inc = x -> x + 1` and `dbl = x -> x * 2`, print `inc.andThen(dbl).apply(5)` and `((Predicate<String>) String::isEmpty).negate().test("hi")`. Expected: `12` then `true`.
3. **Challenge — Enum strategy.** Model a `Discount` enum (`NONE`, `FESTIVE`, `CLEARANCE`) holding a `UnaryOperator<Double>` and apply each to `100.0`. Expected: `100.0`, `90.0`, `50.0`.
