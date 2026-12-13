# 17 - Advanced Arrays (2D, Jagged, Varargs) — Practice

Source: [17 - Advanced Arrays (2D, Jagged, Varargs)](../../coreJava/notes/17-advanced-arrays.md)

## Practice Exercises

1. **Basic — Row sums of a 2D matrix.** Given `int[][] m = {{1,2,3},{4,5,6},{7,8,9}}`, print the sum of each row using nested loops. Expected output: `Row 0: 6`, `Row 1: 15`, `Row 2: 24`.
2. **Intermediate — Jagged array average.** Create a jagged `int[][]` like `{{10, 20}, {30}, {40, 50, 60}}` and compute the average of all elements (handle different row lengths with `row.length`). Expected output: `Average: 35.0`.
3. **Challenge — Varargs max finder.** Write `static int max(int... nums)` that returns the maximum value (throw `IllegalArgumentException` if no args). Test with `max(3, 9, 2, 9, 5)` and `max(-4, -1)`. Expected: `9` and `-1`.
