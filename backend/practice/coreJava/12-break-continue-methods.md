# 12 - `break` / `continue` / Labels & Basic Methods — Practice

Source: [12 - `break` / `continue` / Labels & Basic Methods](../../coreJava/notes/12-break-continue-methods.md)

## Practice Exercises

1. **Basic — Skip multiples of 3.** Use a `for` loop from 1 to 10 and `continue` to skip numbers where `i % 3 == 0`. Expected output: `1 2 4 5 7 8 10`.
2. **Intermediate — Stop at first negative (break).** Given an array-like sequence `5, 8, 3, -2, 9` (iterate through values), print numbers until a negative is found, then `break`. Expected output: `5 8 3` then `Stopped at negative`.
3. **Challenge — Labeled break in nested loops.** Search for value `7` in a 2D grid `{{1,2},{3,7},{5,6}}` using nested `for` loops; use a label (`outer:`) and `break outer;` when found. Also write a small `add(int a, int b)` method and print `add(3,4)`. Expected output: `Found 7 at (1,1)` and `Sum: 7`.
