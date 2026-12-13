# 23 - Exception Handling

## Overview
Exceptions are events that disrupt the normal flow of a program. Java uses a
structured model: `Throwable` is the root, split into `Error`, `Exception`, and
the checked/unchecked distinction. Proper handling makes programs robust.

## Why it matters
- Graceful failure and recovery (network, file, DB errors).
- Clear error reporting to users and logs.
- `try-with-resources` guarantees resource cleanup.
- Well-designed custom exceptions make APIs self-documenting.

## Key Concepts
- **Checked exceptions** (extend `Exception`, not `RuntimeException`) must be
  handled or declared.
- **Unchecked exceptions** (`RuntimeException`, `Error`) are programming bugs or
  fatal conditions.
- `try` / `catch` / `finally` / `throw` / `throws`.
- `try-with-resources` auto-closes `AutoCloseable` resources.
- Multi-catch: `catch (IOException | SQLException e)`.
- Custom exceptions extend `Exception` or `RuntimeException`.

## Diagram — Throwable hierarchy
```mermaid
flowchart TD
    T[Throwable] --> E[Error]
    T --> Ex[Exception]
    Ex --> C[Checked exceptions]
    Ex --> R[RuntimeException - unchecked]
    E --> OOM[OutOfMemoryError]
    E --> SO[StackOverflowError]
    C --> IO[IOException]
    C --> SQLE[SQLException]
    C --> CNF[ClassNotFoundException]
    R --> NPE[NullPointerException]
    R --> AIOOB[ArrayIndexOutOfBoundsException]
    R --> IAE[IllegalArgumentException]
    R --> AE[ArithmeticException]
```

## try / catch / finally
```java
try {
    int result = 10 / divisor;
    System.out.println(result);
} catch (ArithmeticException e) {
    System.out.println("Cannot divide by zero: " + e.getMessage());
} finally {
    System.out.println("This always runs");
}
```

### Execution order
```mermaid
sequenceDiagram
    participant P as Program
    participant T as try
    participant C as catch
    participant F as finally
    P->>T: execute try block
    T-->>C: exception thrown (if any)
    C-->>F: handle
    T-->>F: no exception
    F-->>P: continue
```

## try-with-resources
```java
try (BufferedReader reader = Files.newBufferedReader(path);
     Connection conn = dataSource.getConnection()) {
    // use reader & conn
} catch (IOException | SQLException e) {
    log.error("Failed", e);
}
// both resources closed automatically, in reverse order
```

## Custom exceptions
```java
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(double amount) {
        super("Insufficient balance for withdrawal of " + amount);
    }
}
```
- Extend `RuntimeException` for recoverable business rules callers may ignore.
- Extend `Exception` when the caller must decide how to handle it.

## Best practices
- Catch the **most specific** exception first.
- Never catch `Exception`/`Throwable` and swallow it silently.
- Do not use exceptions for normal control flow.
- Include context in messages; preserve the cause: `throw new ServiceException("...", e)`.
- Log the exception **once**, at the boundary that handles it.
- Prefer validation (`Objects.requireNonNull`) over relying on NPE.

## Common Pitfalls
- Empty catch blocks → hidden bugs.
- Losing the original cause (`throw new X(e.getMessage())`).
- Returning from `finally` (overrides earlier return/exception).
- Assuming `finally` always runs — `System.exit()` or a crashed JVM skips it.

## Revision Points
1. `Throwable` → `Error` / `Exception`.
2. Checked = must handle; unchecked = optional.
3. `try-with-resources` is preferred for cleanup.
4. Preserve causes with chained exceptions.
5. Throw early, catch late.

## Practice Exercises

1. **Basic — Safe division.** Write a method `divide(int a, int b)` that catches `ArithmeticException` and returns `OptionalInt.empty()` on divide-by-zero, otherwise the result. Test `divide(10,2)` and `divide(10,0)`. Expected: `OptionalInt[5]`, `OptionalInt.empty`.
2. **Intermediate — Custom checked exception.** Create `InvalidAgeException extends Exception` and a method `register(String name, int age)` that throws it when age < 18 or > 120. In `main`, catch it and print `Registration failed: <message>`. Test age 15. Expected: `Registration failed: Age must be between 18 and 120: 15`.
3. **Challenge — try-with-resources + rethrow.** Write a method that reads the first line of a file using `try (BufferedReader br = Files.newBufferedReader(Path.of(path)))` and returns it. If an `IOException` occurs, wrap and rethrow as `new RuntimeException("Unable to read " + path, e)` preserving the cause. Verify the cause is non-null in a catch block. Expected: message contains path and `getCause()` is an `IOException`.
