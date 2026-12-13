# 38 - Lambda Expressions & Functional Interfaces — Practice

Source: [38 - Lambda Expressions & Functional Interfaces](../../coreJava/notes/38-lambda-functional-interface.md)

## Practice Exercises

1. **Basic — Implement a functional interface.** Define `@FunctionalInterface interface Calculator { int operate(int a, int b); }`, create `add = (a, b) -> a + b`, and call `operate(2, 3)`. Expected output: `5`.
2. **Intermediate — Compose functions.** With `inc = x -> x + 1` and `dbl = x -> x * 2`, print `inc.andThen(dbl).apply(5)` and `((Predicate<String>) String::isEmpty).negate().test("hi")`. Expected: `12` then `true`.
3. **Challenge — Enum strategy.** Model a `Discount` enum (`NONE`, `FESTIVE`, `CLEARANCE`) holding a `UnaryOperator<Double>` and apply each to `100.0`. Expected: `100.0`, `90.0`, `50.0`.
