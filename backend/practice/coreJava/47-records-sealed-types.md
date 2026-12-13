# 47 - Records & Sealed Types — Practice

Source: [47 - Records & Sealed Types](../../coreJava/notes/47-records-sealed-types.md)

## Practice Exercises

1. **Basic — Validate a record.** Create `record Money(BigDecimal amount, String currency)` with a compact constructor rejecting negative amounts or non-3-letter currencies. Input: `new Money(-1, "USD")`. Expected: `IllegalArgumentException`.
2. **Intermediate — Defensive copy.** Define `record Team(String name, List<String> members)` copying via `List.copyOf`, then mutate the original list. Expected: the record's list is unchanged; the mutation has no effect on it.
3. **Challenge — Exhaustive payment switch.** With `sealed interface Payment permits Card, Upi, Cash`, write a `switch` describing each with no `default`. Expected: adding a new permitted subtype fails compilation until handled.
