# 06 - Bitwise Arithmetic (Two's Complement) — Practice

Source: [06 - Bitwise Arithmetic (Two's Complement)](../../coreJava/notes/06-bitwise-arithmetic.md)

## Practice Exercises

1. **Basic — Observe bitwise NOT.** Read an integer `n=5` and print `n`, `~n`, and `~n + 1` to see two's complement behavior. Expected output: `n=5, ~n=-6, ~n+1=-5`.
2. **Intermediate — Subtract without `-`.** Read `a=20`, `b=7` and compute subtraction using `a + (~b + 1)` (no `-` operator). Print the result. Expected output: `13`.
3. **Challenge — Add and subtract using bitwise logic.** Given `a=9`, `b=4`, compute `a - b` using two's complement and also show `~(a - b) + 1` gives the negated result. Expected output: `9 - 4 = 5` and `Negated: -5` (computed via bitwise complement, not `-` literal on the operands).
