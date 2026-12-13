# 31 - Inner Classes and Nested Types — Practice

Source: [31 - Inner Classes and Nested Types](../../coreJava/notes/31-inner-classes.md)

## Practice Exercises

1. **Basic — Static nested class.** Create `Outer` with a static field `msg = "Hello"` and a `static class Nested` with `print()` that reads `msg`. Call `new Outer.Nested().print()` without creating an `Outer`. Expected output: `Hello`.
2. **Intermediate — Member inner class accessing outer state.** Create `Wallet` with `private int money = 100` and inner class `Checker` with `show()` printing the money via `Wallet.this.money`. Instantiate with `new Wallet().new Checker().show()`. Expected: `100`.
3. **Challenge — Anonymous class vs lambda.** Define `interface Greeting { String greet(String name); }`. Implement it once with an anonymous class returning `"Hello, " + name` and once with a lambda returning `"Hi, " + name`. Invoke both with `"Arjun"`. Expected: `Hello, Arjun` and `Hi, Arjun`.
