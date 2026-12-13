# 33 - Wrapper Classes, Autoboxing & Enums — Practice

Source: [33 - Wrapper Classes, Autoboxing & Enums](../../coreJava/notes/33-wrapper-autoboxing-enums.md)

## Practice Exercises

1. **Basic — Autobox into a list.** Create `List<Integer> nums`, `add(5)` and `add(10)`, then unbox the first element into an `int`. Expected output: `5`.
2. **Intermediate — Cache trap.** Compare `Integer.valueOf(127)` pairs and `Integer.valueOf(128)` pairs using `==` and `.equals()`. Expected: `true false true`.
3. **Challenge — Enum calculator.** Define `enum Operation` with `ADD`/`SUB`/`MUL` and an abstract `apply(int a, int b)`. Loop over `Operation.values()` applying `6` and `3`. Expected: `9 3 18`.
