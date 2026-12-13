# 28 - Generics — Practice

Source: [28 - Generics](../../coreJava/notes/28-generics.md)

## Practice Exercises

1. **Basic — Generic Box class.** Create `class Box<T>` with `set/get` and use it as `Box<String>` and `Box<Integer>`. Print both values. Expected output: `hello` and `42` with no casts.
2. **Intermediate — Bounded generic max.** Write `static <T extends Comparable<T>> T max(T a, T b)` that returns the larger value. Test with `max(3, 9)` and `max("apple", "mango")`. Expected: `9` and `mango`.
3. **Challenge — PECS wildcard method.** Write `static double sumNumbers(List<? extends Number> nums)` (producer/extends) that sums `doubleValue()` of elements. Call it with `List<Integer>` `[1,2,3]` and `List<Double>` `[1.5, 2.5]`. Expected: `6.0` and `4.0`.
