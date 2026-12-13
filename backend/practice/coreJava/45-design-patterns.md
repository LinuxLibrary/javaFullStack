# 45 - Design Patterns (Creational, Structural, Behavioral) — Practice

Source: [45 - Design Patterns (Creational, Structural, Behavioral)](../../coreJava/notes/45-design-patterns.md)

## Practice Exercises

1. **Basic — Enum singleton.** Implement `Config.INSTANCE` as an `enum` Singleton exposing `get(String key)` backed by `System.getProperty`. Expected: two lookups return the same instance and value.
2. **Intermediate — Factory with switch.** Build `NotificationFactory.create(String type)` returning `EmailNotification`/`SmsNotification` via a switch expression, throwing `IllegalArgumentException` otherwise. Expected: `create("email")` → `EmailNotification`.
3. **Challenge — Pluggable strategy.** Define `PaymentStrategy` and inject it into `Checkout`; swap `CardPayment` for `UpiPayment` at runtime. Expected: `Checkout` prints `paid 100 via UPI`.
