# 17 - Advanced Arrays (2D, Jagged, Varargs)

## Overview
This note covers multidimensional arrays (including jagged arrays) and variable-length argument lists (varargs), plus returning arrays from methods.

## Why it matters
Multidimensional arrays and varargs are common in real applications (grids, matrices, and flexible argument lists). Understanding them helps you model and process complex data.

## Key Concepts
- 2D arrays are arrays of arrays (e.g., `int[][] matrix = new int[3][4];`).
- Iterate using nested loops: outer loop for rows, inner loop for columns.
- Jagged arrays have rows with different lengths (e.g., `new int[][] { {1}, {2,3} }`).
- Varargs (`int... nums`) allows methods to accept zero or more arguments.

## Common Pitfalls
- Assuming all rows in a 2D array have the same length (not true for jagged arrays).
- Returning an array reference allows callers to mutate internal state unless you copy the array.

## How it works
A 2D array is really an array of arrays. You can think of it as rows pointing to independent arrays. Varargs (`int... args`) are syntactic sugar: the compiler creates an array behind the scenes, allowing callers to pass a comma-separated list of values.

## Example snippet (2D traversal)
```java
for (int i = 0; i < matrix.length; i++) {
    for (int j = 0; j < matrix[i].length; j++) {
        System.out.print(matrix[i][j] + " ");
    }
    System.out.println();
}
```

## Example snippet (varargs)
```java
int sum(int... nums) {
    int total = 0;
    for (int n : nums) total += n;
    return total;
}
```

## Example files
- [code/C38/Arrays2D.java](../code/C38/Arrays2D.java) (2D array traversal)
- [code/C38/JaggedArray.java](../code/C38/JaggedArray.java) (jagged array example)
- [code/C38/ForLoopArrays.java](../code/C38/ForLoopArrays.java) (for-loop traversal of arrays)
- [code/C38/ReturnArray.java](../code/C38/ReturnArray.java) (method returns an array)
- [code/C38/VarArgs.java](../code/C38/VarArgs.java) (use of variable arguments in methods)
- [code/C38/Sum.java](../code/C38/Sum.java) (sum values, likely using arrays or varargs)

## Practice Exercises

1. **Basic — Row sums of a 2D matrix.** Given `int[][] m = {{1,2,3},{4,5,6},{7,8,9}}`, print the sum of each row using nested loops. Expected output: `Row 0: 6`, `Row 1: 15`, `Row 2: 24`.
2. **Intermediate — Jagged array average.** Create a jagged `int[][]` like `{{10, 20}, {30}, {40, 50, 60}}` and compute the average of all elements (handle different row lengths with `row.length`). Expected output: `Average: 35.0`.
3. **Challenge — Varargs max finder.** Write `static int max(int... nums)` that returns the maximum value (throw `IllegalArgumentException` if no args). Test with `max(3, 9, 2, 9, 5)` and `max(-4, -1)`. Expected: `9` and `-1`.
