# 11 - `for` Loops & Common Numeric Patterns

## Overview
`for` loops are used when the number of iterations is known or can be derived. This section covers using `for` loops for number sequences, checking mathematical properties (prime, palindrome, etc.), and generating simple text patterns.

## Why it matters
`for` loops are the workhorse of iterative processing, from searching lists to generating output patterns and aggregating values.

## Key Concepts
- `for (init; condition; update)` is the standard loop structure in Java.
- Use modulo `%` to test divisibility (e.g., `num % 2 == 0` for even numbers).
- Nested `for` loops are useful for 2D patterns and multi-level iteration.

## Common Pitfalls
- Off-by-one errors are common (e.g., iterating `i <= n` vs `i < n`).
- Avoid recalculating expensive operations inside the loop if not needed.
- Break out of the loop early with `break` when a result is found (e.g., early prime detection).

## How it works
The `for` loop has three parts: initialization, condition, and update. The condition is checked before each iteration, the body runs if true, then the update expression executes.

## Example snippet (prime check)
```java
boolean isPrime = true;
for (int i = 2; i <= num / 2; i++) {
    if (num % i == 0) {
        isPrime = false;
        break;
    }
}
```

## Example files
- [code/C29-For/For.java](../code/C29-For/For.java) (basic `for` loop usage)
- [code/C29-For/Prime.java](../code/C29-For/Prime.java) (prime number check)
- [code/C29-For/Palindrome.java](../code/C29-For/Palindrome.java) (reverse and compare numbers)
- [code/C29-For/Armstrong.java](../code/C29-For/Armstrong.java) (Armstrong number check)
- [code/C29-For/NumberReverse.java](../code/C29-For/NumberReverse.java) (reverse digits)
- [code/C29-For/Square.java](../code/C29-For/Square.java) (printing square patterns)
- [code/C29-For/SumOfDigits.java](../code/C29-For/SumOfDigits.java) (sum digits of a number)
- [code/C29-For/Perfect.java](../code/C29-For/Perfect.java) (perfect number check)
- [code/C29-For/HCF.java](../code/C29-For/HCF.java) and [code/C29-For/LCM.java](../code/C29-For/LCM.java) (gcd/lcm calculations)

## Practice Exercises

1. **Basic — Multiplication table.** Read `n=7` and use a `for` loop to print its table from 1 to 10. Expected output: `7 x 1 = 7` ... `7 x 10 = 70`.
2. **Intermediate — Prime check with early break.** Read `n=29` and test divisibility in a `for` loop from 2 to `n/2`; use `break` when a divisor is found. Expected output: `29 is Prime`.
3. **Challenge — Palindrome number.** Read `n=1221`, reverse it using a `for`/`while` digit loop (`% 10`, `/ 10`), and compare with the original. Expected output: `1221 is a Palindrome` (for `123` expected: `123 is Not a Palindrome`).
