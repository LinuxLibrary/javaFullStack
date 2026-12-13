# 29 - Abstraction, Interfaces and Abstract Classes — Practice

Source: [29 - Abstraction, Interfaces and Abstract Classes](../../coreJava/notes/29-abstraction-interfaces.md)

## Practice Exercises

1. **Basic — Interface contract.** Define `interface Playable { void play(); }` and implement it in `Guitar` and `Piano` classes, each printing a different message. Call `play()` through a `Playable` reference. Expected: `Strumming guitar` / `Playing piano`.
2. **Intermediate — Abstract class with shared state.** Create abstract `Employee` with field `name`, constructor, concrete `getName()`, and abstract `double salary()`. Implement `FullTime(50000)` and `PartTime(500, 20 days)`. Print name and salary for each. Expected: `Asha 50000.0`, `Ravi 10000.0`.
3. **Challenge — Multiple interfaces + default method.** Define `interface Refundable { default String policy(){ return "7-day refund"; } }` and `interface Shippable { double shippingCost(); }`. Create `Product` implementing both and override `shippingCost()` to return `49.0`. Call both methods via interface references. Expected: `7-day refund` and `49.0`.
