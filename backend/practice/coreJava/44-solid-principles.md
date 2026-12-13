# 44 - SOLID Principles — Practice

Source: [44 - SOLID Principles](../../coreJava/notes/44-solid-principles.md)

## Practice Exercises

1. **Basic — Split responsibilities (SRP).** Refactor an `Invoice` that calculates, calls `saveToDb()`, and calls `toHtml()` into `Invoice`, `InvoiceRepository`, and `InvoiceHtmlRenderer`. Expected: three classes, each with one reason to change.
2. **Intermediate — Open/Closed discounts.** Program to a `Discount` interface, then add `FestiveDiscount` and `ClearanceDiscount` without editing existing classes. Expected: `new ClearanceDiscount().apply(100) == 50.0` while old code compiles unchanged.
3. **Challenge — Invert a dependency (DIP).** Change `OrderService` from `new MySqlOrderRepository()` to constructor-injected `OrderRepository`, then pass a fake. Expected: service works with `FakeRepo` and `MySql` unchanged.
