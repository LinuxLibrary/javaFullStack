# 08 - Nested Conditionals (Leap Year, Day Mapping, Largest Number) — Practice

Source: [08 - Nested Conditionals (Leap Year, Day Mapping, Largest Number)](../../coreJava/notes/08-nested-conditionals.md)

## Practice Exercises

1. **Basic — Day name from number.** Read a day number (input: `3`) and use an `if / else if / else` chain to print the day name; print `Invalid day` for values outside 1-7. Expected output: `Wednesday`.
2. **Intermediate — Leap year checker.** Read a year (input: `1900`, then `2000`) and apply nested rules: divisible by 100 requires divisibility by 400, otherwise divisible by 4 is a leap year. Expected output: `1900 -> Not a leap year`, `2000 -> Leap year`.
3. **Challenge — Largest of three using nested if.** Read three numbers `45, 12, 45` and determine the largest using nested `if` (not `Math.max`), handling the tie case clearly. Expected output: `Largest: 45` (and report `Tie for largest` when top two are equal).
