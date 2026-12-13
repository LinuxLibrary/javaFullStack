# 01 - JavaScript Basics — Practice

Source: [01 - JavaScript Basics](../../javascript/notes/01-javascript-basics.md)

## Practice Exercises

1. **Basic — Safe default with nullish coalescing.** Given `const config = { retries: 0, timeout: null };`, log `config.retries ?? 3` and `config.timeout ?? 5000`. Expected output: `0` and `5000`.
2. **Intermediate — Block scope check.** Run a loop with `let i` from 1 to 3 that pushes `() => i` into an array, then log `funcs[0]()` and `funcs[2]()`. Expected output: `1` and `3`.
3. **Challenge — Type-safe comparison.** Write `isStrictEqual(a, b)` that returns `true` only for strict equality, but also treats `NaN` as equal to `NaN` using `Object.is`. Test with `(NaN, NaN)` and `(0, -0)`. Expected output: `true` and `false`.
