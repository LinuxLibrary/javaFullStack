# 13 - Methods & Return Types

## Overview
Methods are the building blocks of Java programs. They allow you to encapsulate behavior, avoid duplication, and create reusable abstractions.

## Why it matters
Methods enable modular design, which makes code easier to test, read, and maintain. Return values let methods communicate results back to callers.

## Key Concepts
- Method signature: `access modifiers` + `return type` + `name` + `(parameters)`.
- `void` methods perform actions and do not return a value.
- Non-void methods must return a value matching the declared type.
- Methods can be `static` (class-level) or instance methods (require an object instance).

## Common Pitfalls
- Forgetting to return a value from a non-void method leads to a compile-time error.
- Not using parameters can reduce method reusability.

## How it works
Methods define a contract: input parameters (if any) and an output type. When a method is called, execution jumps to the method body and returns to the caller when it completes, optionally passing back a value.

## Example snippet (returning a value)
```java
int add(int a, int b) {
    return a + b;
}

// usage
int sum = add(2, 3);
```

## Example files
- [code/C32/MethodVoid.java](../code/C32/MethodVoid.java) (void methods, no return)
- [code/C32/MethodReturnType.java](../code/C32/MethodReturnType.java) (methods returning values)
- [code/C32/SBI.java](../code/C32/SBI.java) (simple class with methods for bank-like operations)

## Practice Exercises

1. **Basic — Void greeting method.** Write a `static void greet(String name)` method that prints `Hello, <name>!` and call it with `"Arjun"`. Expected output: `Hello, Arjun!`.
2. **Intermediate — Return type method.** Write `static int square(int n)` that returns `n * n` and print the result for `n=9`. Expected output: `Square: 81`.
3. **Challenge — Simple banking methods.** Create a class with instance methods `deposit(double balance, double amount)` returning the new balance and `withdraw(double balance, double amount)` returning the new balance (or the original if insufficient). For start `1000`, deposit `500`, withdraw `300`, withdraw `1500`, expected outputs: `1500.0`, `1200.0`, `Insufficient balance` / balance stays `1200.0`.
