# 44 - SOLID Principles

## Overview
SOLID is a set of five object-oriented design principles that make software more
maintainable, extensible, and testable. They are the foundation of clean
architecture and frameworks like Spring.

## The five principles
| Letter | Principle | One-liner |
|--------|-----------|-----------|
| S | Single Responsibility | One reason to change |
| O | Open/Closed | Open for extension, closed for modification |
| L | Liskov Substitution | Subtypes must be substitutable |
| I | Interface Segregation | Many small interfaces > one fat one |
| D | Dependency Inversion | Depend on abstractions |

## Diagram — SOLID at a glance
```mermaid
flowchart TD
    S["S: Single Responsibility"] --> Good["Cohesive, focused classes"]
    O["O: Open/Closed"] --> Good
    L["L: Liskov Substitution"] --> Good
    I["I: Interface Segregation"] --> Good
    D["D: Dependency Inversion"] --> Good
    Good --> Result["Maintainable, testable design"]
```

## S — Single Responsibility
A class should have one, and only one, reason to change.
```java
// Bad: mixing persistence and formatting
class Invoice {
    void calculate() {}
    void saveToDb() {}          // different concern
    String toHtml() {}          // different concern
}

// Good: split responsibilities
class Invoice { void calculate() {} }
class InvoiceRepository { void save(Invoice i) {} }
class InvoiceHtmlRenderer { String render(Invoice i) { return ""; } }
```

## O — Open/Closed
Entities should be open for extension but closed for modification.
```java
interface Discount { double apply(double price); }

class FestiveDiscount implements Discount {
    public double apply(double price) { return price * 0.9; }
}
// Add new discounts without editing existing code.
```

## L — Liskov Substitution
Subtypes must be usable wherever the base type is expected.

Classic violation: `Square extends Rectangle` — setting width changes height.
```java
// Prefer a common Shape abstraction over inheritance here.
interface Shape { double area(); }
class Rectangle implements Shape { /* width, height */ }
class Square implements Shape { /* side */ }
```

## I — Interface Segregation
Clients should not be forced to depend on methods they do not use.
```java
// Bad
interface Worker { void work(); void eat(); }

// Good
interface Workable { void work(); }
interface Eatable { void eat(); }
```

## D — Dependency Inversion
High-level modules should depend on abstractions, not concretions.
```java
// Bad
class OrderService {
    private final MySqlOrderRepository repo = new MySqlOrderRepository();
}

// Good
interface OrderRepository { void save(Order o); }

class OrderService {
    private final OrderRepository repo;
    OrderService(OrderRepository repo) { this.repo = repo; }
}
```
This is exactly what Spring's dependency injection enables.

## How SOLID shows up in Spring
```mermaid
flowchart LR
    Controller --> ServiceInterface
    ServiceInterface --> ServiceImpl
    ServiceImpl --> RepositoryInterface
    RepositoryInterface --> JpaRepository["JPA implementation"]
```

## Common Pitfalls
- Applying SOLID dogmatically → over-engineering.
- Confusing SRP "single class" with "single method".
- Using inheritance where composition is better (LSP risk).
- Creating interfaces with no real abstraction (premature).

## Revision Points
1. SRP: one reason to change.
2. OCP: extend behavior without editing.
3. LSP: substitutable subtypes.
4. ISP: small, focused interfaces.
5. DIP: depend on abstractions, inject dependencies.

## Practice Exercises

1. **Basic — Split responsibilities (SRP).** Refactor an `Invoice` that calculates, calls `saveToDb()`, and calls `toHtml()` into `Invoice`, `InvoiceRepository`, and `InvoiceHtmlRenderer`. Expected: three classes, each with one reason to change.
2. **Intermediate — Open/Closed discounts.** Program to a `Discount` interface, then add `FestiveDiscount` and `ClearanceDiscount` without editing existing classes. Expected: `new ClearanceDiscount().apply(100) == 50.0` while old code compiles unchanged.
3. **Challenge — Invert a dependency (DIP).** Change `OrderService` from `new MySqlOrderRepository()` to constructor-injected `OrderRepository`, then pass a fake. Expected: service works with `FakeRepo` and `MySql` unchanged.
