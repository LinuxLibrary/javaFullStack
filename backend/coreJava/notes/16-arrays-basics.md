# 16 - Arrays (Single-dimensional)

## Overview
Arrays let you store multiple values of the same type in a contiguous block of memory. They provide fast indexed access but have a fixed size once created.

## Why it matters
Arrays are a fundamental data structure. Many algorithms and data structures are built on top of arrays, and understanding their limits (fixed size, O(1) access) is essential.

## Key Concepts
- Declaration: `int[] nums;`
- Initialization: `int[] nums = new int[5];` or `int[] nums = {1, 2, 3};`
- Access: `nums[i]` (0-based index).
- Length: `nums.length` (not a method).

## Common Pitfalls
- Accessing an index outside the valid range (`0` to `length - 1`) throws `ArrayIndexOutOfBoundsException`.
- Arrays are mutable; modifying one reference modifies the underlying data.

## How it works
Arrays are stored as a contiguous block of memory. The `length` property gives the number of elements. Accessing elements uses 0-based indexing, so the first element is `array[0]` and the last is `array[array.length - 1]`.

## Example snippet (sum calculation)
```java
int sum = 0;
for (int i = 0; i < nums.length; i++) {
    sum += nums[i];
}
```

## Example files
- [code/C37/Arrays.java](../code/C37/Arrays.java) (declare and initialize an array)
- [code/C37/SumOfAllElements.java](../code/C37/SumOfAllElements.java) (sum array elements)
- [code/C37/LargestNum.java](../code/C37/LargestNum.java) (find max element)
- [code/C37/SmallestNum.java](../code/C37/SmallestNum.java) (find min element)
- [code/C37/Count.java](../code/C37/Count.java) (count elements meeting a condition)

## Practice Exercises

1. **Basic — Sum of array elements.** Create `int[] nums = {10, 20, 30, 40};` and use a `for` loop with `nums.length` to compute the sum. Expected output: `Sum: 100`.
2. **Intermediate — Find min and max.** Given `int[] nums = {45, 12, 89, 3, 67}`, loop once to find both smallest and largest values. Expected output: `Min: 3, Max: 89`.
3. **Challenge — Count evens and odds.** Given `int[] nums = {4, 7, 9, 2, 10, 3}`, count even and odd numbers using `% 2` and indexed access. Expected output: `Even: 3, Odd: 3`.
