# 11 - Scope, Hoisting & Closures — Practice

Source: [11 - Scope, Hoisting & Closures](../../javascript/notes/11-scope-closures.md)

## Practice Exercises

1. **Basic — Counter.** Write `makeCounter()` that closes over `count` and returns an incrementing function. Expected: successive calls print `1`, `2`, `3`.
2. **Intermediate — Fix the loop.** Print `0 1 2` using `let`, then reproduce the `var` bug and fix it with an IIFE. Expected: both fixed versions print `0 1 2`.
3. **Challenge — Memoize and clean up.** Memoize a slow `square` function, keep a bank `balance` private, and store/`clearTimeout` a timer. Expected: repeated calls hit the cache, `balance` is inaccessible, and the timer is cleared.
