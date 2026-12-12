# 29 - Abstraction, Interfaces and Abstract Classes

## Overview
**Abstraction** hides implementation details and exposes only what is necessary.
Java provides two primary tools: **abstract classes** (partial implementation,
single inheritance) and **interfaces** (a contract, multiple inheritance of
type). Choosing correctly shapes a good design.

## Why it matters
- Decouples "what" from "how" → easier testing and extension.
- Enables polymorphism and dependency injection.
- Interfaces are the backbone of Spring, JDBC, Collections, etc.

## Diagram — Abstract class vs interface
```mermaid
classDiagram
    class Shape {
        <<abstract>>
        +area() double
        +describe() String
    }
    class Drawable {
        <<interface>>
        +draw()
    }
    class Printable {
        <<interface>>
        +print()
    }
    class Circle {
        -radius
        +area()
        +draw()
        +print()
    }
    Shape <|-- Circle
    Drawable <|.. Circle
    Printable <|.. Circle
```

## Abstract class
```java
public abstract class Shape {
    protected String color;

    public Shape(String color) { this.color = color; }

    public abstract double area();          // must be implemented

    public String describe() {              // concrete shared behavior
        return "A " + color + " shape with area " + area();
    }
}
```

Characteristics:
- Can have **state** (fields), constructors, concrete + abstract methods.
- Cannot be instantiated.
- A class extends **only one** abstract class.
- Useful for a base with shared code and a template.

## Interface
```java
public interface Drawable {
    void draw();                                   // public abstract

    default void highlight() {                     // default (Java 8)
        System.out.println("Highlighting...");
    }

    static Drawable none() {                       // static (Java 8)
        return () -> {};
    }

    private void helper() { /* Java 9 */ }          // private helper
}
```

Characteristics:
- Methods are `public abstract` by default.
- Fields are `public static final` (constants).
- A class implements **many** interfaces.
- Since Java 8: `default` and `static` methods.
- Since Java 9: `private` methods.
- Cannot hold instance state (except via static fields).

## When to use which
| Use | Abstract class | Interface |
|-----|----------------|-----------|
| Shared state/code | ✅ | ❌ |
| Multiple inheritance of type | ❌ | ✅ |
| Contract / capability | possible | ✅ preferred |
| Constructors | ✅ | ❌ |
| Evolving API (default methods) | ✅ | ✅ |

**Rule of thumb**: define a contract as an interface; use an abstract class when
subclasses must share implementation/state.

## Polymorphism via abstraction
```java
List<Shape> shapes = List.of(new Circle(2), new Square(3));
for (Shape s : shapes) {
    System.out.println(s.describe());  // dynamic dispatch to area()
}
```

## Interface evolution (default methods)
Adding a method to an interface breaks implementers unless it is `default`:
```java
interface Repository<T> {
    T findById(long id);
    default List<T> findAll() { return List.of(); } // backward compatible
}
```

## Common Pitfalls
- Forgetting `@Override` (catches signature mistakes).
- Diamond problem with conflicting default methods → must override explicitly.
- Putting mutable state in interfaces (impossible; use abstract class).
- Overusing abstractions for simple code (YAGNI).

## Revision Points
1. Abstract class = partial implementation, single inheritance, state.
2. Interface = contract, multiple implementation, default/static/private methods.
3. Program to an interface, not an implementation.
4. Default methods allow backward-compatible interface evolution.
