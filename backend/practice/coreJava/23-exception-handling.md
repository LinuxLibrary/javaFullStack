# 23 - Exception Handling — Practice

Source: [23 - Exception Handling](../../coreJava/notes/23-exception-handling.md)

## Practice Exercises

1. **Basic — Safe division.** Write a method `divide(int a, int b)` that catches `ArithmeticException` and returns `OptionalInt.empty()` on divide-by-zero, otherwise the result. Test `divide(10,2)` and `divide(10,0)`. Expected: `OptionalInt[5]`, `OptionalInt.empty`.
2. **Intermediate — Custom checked exception.** Create `InvalidAgeException extends Exception` and a method `register(String name, int age)` that throws it when age < 18 or > 120. In `main`, catch it and print `Registration failed: <message>`. Test age 15. Expected: `Registration failed: Age must be between 18 and 120: 15`.
3. **Challenge — try-with-resources + rethrow.** Write a method that reads the first line of a file using `try (BufferedReader br = Files.newBufferedReader(Path.of(path)))` and returns it. If an `IOException` occurs, wrap and rethrow as `new RuntimeException("Unable to read " + path, e)` preserving the cause. Verify the cause is non-null in a catch block. Expected: message contains path and `getCause()` is an `IOException`.
