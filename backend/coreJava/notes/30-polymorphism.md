# 30 - Polymorphism (Compile-time & Runtime)

## Overview
**Polymorphism** means "many forms" — the same method call can behave
differently depending on the actual object. Java supports **compile-time
(static) polymorphism** via overloading and **runtime (dynamic) polymorphism**
via overriding and dynamic dispatch.

## Why it matters
- Lets you write code against a supertype and plug in new subtypes.
- Powers frameworks (Spring beans, JPA repositories, servlet handlers).
- Essential for the Open/Closed principle.

## Diagram — Dynamic dispatch
```mermaid
classDiagram
    class Animal {
        +sound() void
    }
    class Dog {
        +sound() void
    }
    class Cat {
        +sound() void
    }
    Animal <|-- Dog
    Animal <|-- Cat

    note for Animal "Animal a = new Dog(); a.sound() → Dog.sound()"
```

## Method overloading (compile-time)
Same name, **different parameter list**, resolved at compile time.
```java
class Printer {
    void print(int x)    { System.out.println("int: " + x); }
    void print(String s) { System.out.println("String: " + s); }
    void print(int a, int b) { System.out.println(a + b); }
}
```
- Return type alone cannot distinguish overloads.
- Ambiguity possible with autoboxing/varargs.

## Method overriding (runtime)
Same signature in a subclass, resolved at runtime by the **actual object type**.
```java
class Animal {
    void sound() { System.out.println("Some sound"); }
}
class Dog extends Animal {
    @Override
    void sound() { System.out.println("Woof"); }
}
class Cat extends Animal {
    @Override
    void sound() { System.out.println("Meow"); }
}

Animal a = new Dog();
a.sound();          // Woof (dynamic dispatch)
```

## Overriding rules
- Same name, parameter list, return type (or covariant subtype).
- Access modifier cannot be **more restrictive**.
- Cannot override `final`, `static`, or `private` methods.
- Cannot throw broader checked exceptions.
- Use `@Override` to let the compiler verify.

## Overloading vs Overriding
| Aspect | Overloading | Overriding |
|--------|-------------|------------|
| Binding | Compile time | Runtime |
| Class | Same class (or inherited) | Subclass |
| Signature | Different parameters | Same parameters |
| Return type | Any | Same/covariant |
| Polymorphic | No | Yes |

## Upcasting & downcasting
```java
Animal a = new Dog();     // upcast (implicit)
Dog d = (Dog) a;          // downcast (explicit, may throw)
if (a instanceof Dog dog) {   // pattern matching (Java 16+)
    dog.sound();
}
```

## `super` and constructor chaining
```java
class Dog extends Animal {
    Dog() {
        super();          // call parent constructor
    }
    @Override
    void sound() {
        super.sound();    // call parent implementation
        System.out.println("Woof");
    }
}
```

## Common Pitfalls
- Expecting overloading to be dynamic (it is not).
- Calling an overridable method from a constructor (subclass state not ready).
- Confusing `instanceof` casts that throw `ClassCastException`.
- Static methods are hidden, not overridden.
- Private methods cannot be overridden.

## Revision Points
1. Overloading = compile-time, different params.
2. Overriding = runtime, same signature, dynamic dispatch.
3. Covariant return types are allowed.
4. `@Override` is your safety net.
5. Program to supertypes to exploit polymorphism.

## Practice Exercises

1. **Basic — Method overloading.** Create a `Calculator` with `add(int,int)`, `add(double,double)`, and `add(int,int,int)`. Call all three and print results. Expected: `5`, `5.5`, `9` for inputs (2,3), (2.2,3.3), (2,3,4).
2. **Intermediate — Runtime dispatch.** Create `Shape` with `area()` returning `0.0`, and subclasses `Circle(r)` and `Rectangle(w,h)` overriding `area()`. Store them in `List<Shape>` and loop to print areas. Expected: `28.274...` for r=3 and `12.0` for 3x4.
3. **Challenge — Downcast with pattern matching.** Given `List<Animal>` containing a `Dog` and `Cat` (each with `sound()` and `Dog` also has `fetch()`), loop and call `sound()` on all, but call `fetch()` only when `instanceof Dog d` matches. Expected: `Woof`, `Dog fetches!`, `Meow`.
