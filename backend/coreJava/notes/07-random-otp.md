# 07 - Random OTP Generation

## Overview
This note covers how to generate a fixed-width numeric one-time password (OTP) using Java's pseudo-random number generators. The example demonstrates a simple approach to create a 6-digit code.

## Why it matters
Generating random and formatted values is a common task in utilities, games, and input validation. Understanding ranges and bounds prevents subtle off-by-one errors.

## Key Concepts
- `java.util.Random` generates pseudo-random values. It is not cryptographically secure but is fine for simple practice programs.
- To create a fixed-width number of digits:
  - Determine the smallest value (`min`) and the size of the range.
  - Use `min + random.nextInt(range)`.
  - Example for 6 digits: `100000 + random.nextInt(900000)`.

## Common Pitfalls
- `Random.nextInt(0)` throws `IllegalArgumentException`.
- `nextInt(999999)` yields `0..999998`, so it doesn’t guarantee 6 digits. Always use proper bounds.
- For real-world security, use `java.security.SecureRandom`.

## How it works
`Random` generates a deterministic sequence of values based on an initial seed. By default, Java seeds it with the current time in milliseconds, so you get different numbers each run. When you need repeatable results (for testing), provide a fixed seed.

## Example snippet
```java
Random random = new Random();
int otp = 100000 + random.nextInt(900000); // 100000..999999
System.out.println("OTP for account verification is : " + otp);
```

## Example files
- [code/C25/Otp.java](../code/C25/Otp.java) (generate a 6-digit OTP)

## Practice Exercises

1. **Basic — 6-digit OTP.** Generate a 6-digit OTP using `new Random()` and `100000 + random.nextInt(900000)`, then print it. Expected output: `OTP: <100000-999999>`.
2. **Intermediate — 4-digit PIN with leading-zero safety.** Generate a 4-digit numeric PIN in the range 1000-9999 using `1000 + random.nextInt(9000)` and print `PIN: <value>`; explain in code by choosing bounds (not by formatting) so it never produces 3 digits. Expected output: `PIN: <1000-9999>`.
3. **Challenge — Two OTPs with seeded randomness.** Create `Random r = new Random(42);` and generate two 6-digit OTPs in sequence to demonstrate deterministic output; print both. With seed `42`, expected output: `OTP1: 361221` and `OTP2: 279370` (deterministic for this seed/JDK sequence).
