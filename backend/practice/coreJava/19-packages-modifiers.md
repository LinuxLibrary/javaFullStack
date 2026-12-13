# Java Packages and Modifiers – Complete Notes — Practice

Source: [Java Packages and Modifiers – Complete Notes](../../coreJava/notes/19-packages-modifiers.md)

## Practice Exercises

1. **Basic — Package and public API.** Create `package demo.util;` class `Greeter` with a `public String hello(String name)` returning `"Hello, <name>"`. From another class in `demo.app`, import and call it with `"Ravi"`. Expected output: `Hello, Ravi`.
2. **Intermediate — Access modifier visibility.** In package `p1`, define `class Base` with `private int a=1; int b=2; protected int c=3; public int d=4;` and print which fields are accessible from (a) another class in `p1` and (b) a subclass in `p2`. Expected: in `p1` see `b,c,d`; in `p2` subclass see `c,d` only.
3. **Challenge — Encapsulation with `final` and `static`.** Build a `com.bank.Account` class with a `private double balance`, a `private static int accountCount`, a `public static final String BANK = "JFS Bank"`, and methods `deposit`/`withdraw` that reject negative amounts. Create two accounts, deposit 500 into one, and print count and bank name. Expected: `Accounts: 2`, `Bank: JFS Bank`, balance becomes `500.0`.
