# 07 - Random OTP Generation — Practice

Source: [07 - Random OTP Generation](../../coreJava/notes/07-random-otp.md)

## Practice Exercises

1. **Basic — 6-digit OTP.** Generate a 6-digit OTP using `new Random()` and `100000 + random.nextInt(900000)`, then print it. Expected output: `OTP: <100000-999999>`.
2. **Intermediate — 4-digit PIN with leading-zero safety.** Generate a 4-digit numeric PIN in the range 1000-9999 using `1000 + random.nextInt(9000)` and print `PIN: <value>`; explain in code by choosing bounds (not by formatting) so it never produces 3 digits. Expected output: `PIN: <1000-9999>`.
3. **Challenge — Two OTPs with seeded randomness.** Create `Random r = new Random(42);` and generate two 6-digit OTPs in sequence to demonstrate deterministic output; print both. With seed `42`, expected output: `OTP1: 361221` and `OTP2: 279370` (deterministic for this seed/JDK sequence).
