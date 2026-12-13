# 31 - Inner Classes and Nested Types

## Overview
Java allows classes to be declared inside other classes. These **nested types**
help group tightly-coupled code, hide implementation details, and enable
callbacks. There are four kinds: static nested, inner (non-static), local, and
anonymous.

## Why it matters
- Encapsulation: a helper class that only makes sense with its outer class.
- Event handlers / callbacks are often anonymous classes or lambdas.
- Understanding the implicit outer reference prevents memory leaks.

## Diagram — Nested type taxonomy
```mermaid
flowchart TD
    Nested[Nested Types] --> Static[Static nested class]
    Nested --> Inner[Inner class - non-static]
    Inner --> Member[Member inner]
    Inner --> Local[Local class]
    Inner --> Anon[Anonymous class]
```

## Static nested class
- No implicit reference to the outer instance.
- Can access static members of the outer class.
- Behaves like a top-level class scoped inside another.

```java
class Outer {
    static int count = 0;
    static class Nested {
        void show() { System.out.println(count); }
    }
}
new Outer.Nested().show();   // no Outer instance required
```

## Member (non-static) inner class
- Holds an implicit `Outer.this` reference.
- Can access all members (including private) of the outer instance.

```java
class Outer {
    private int x = 10;
    class Inner {
        void show() { System.out.println(x); }  // accesses Outer.this.x
    }
}
Outer o = new Outer();
Outer.Inner i = o.new Inner();
i.show();   // 10
```

## Local class
Declared inside a method; scope is the block.
```java
void method() {
    int local = 5;
    class Helper {
        void run() { System.out.println(local); }  // effectively final
    }
    new Helper().run();
}
```

## Anonymous class
A one-off subclass / interface implementation.
```java
Runnable r = new Runnable() {
    @Override
    public void run() { System.out.println("Running"); }
};
r.run();

// modern equivalent
Runnable r2 = () -> System.out.println("Running");
```

## Diagram — memory reference of member inner class
```mermaid
flowchart LR
    OuterObj["Outer instance"] -->|this| InnerObj["Inner instance"]
    InnerObj -->|Outer.this| OuterObj
```

## Static vs non-static nested
| Feature | Static nested | Inner |
|---------|---------------|-------|
| Outer instance | Not required | Required |
| Outer.this | No | Yes |
| Instantiation | `new Outer.Nested()` | `outer.new Inner()` |
| Memory leak risk | Low | Outer retained |

## Common Pitfalls
- Non-static inner classes retain the outer instance → leaks in long-lived
  callbacks/listeners.
- Local/anonymous classes can capture only **effectively final** locals.
- Serializing non-static inner classes (outer also serialized).
- Shadowing: `x` vs `Outer.this.x`.

## Revision Points
1. Static nested = no outer reference.
2. Inner = implicit outer reference.
3. Local = inside method, effectively-final captures.
4. Anonymous = single-use implementation (often replaced by lambdas).

## Practice Exercises

1. **Basic — Static nested class.** Create `Outer` with a static field `msg = "Hello"` and a `static class Nested` with `print()` that reads `msg`. Call `new Outer.Nested().print()` without creating an `Outer`. Expected output: `Hello`.
2. **Intermediate — Member inner class accessing outer state.** Create `Wallet` with `private int money = 100` and inner class `Checker` with `show()` printing the money via `Wallet.this.money`. Instantiate with `new Wallet().new Checker().show()`. Expected: `100`.
3. **Challenge — Anonymous class vs lambda.** Define `interface Greeting { String greet(String name); }`. Implement it once with an anonymous class returning `"Hello, " + name` and once with a lambda returning `"Hi, " + name`. Invoke both with `"Arjun"`. Expected: `Hello, Arjun` and `Hi, Arjun`.
