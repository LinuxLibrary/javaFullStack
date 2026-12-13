# 28 - Generics

## Overview
Generics let classes, interfaces and methods operate on **types supplied by the
caller**, providing compile-time type safety and eliminating casts. They are a
compile-time feature; type information is mostly erased at runtime.

## Why it matters
- Catch type errors at compile time instead of `ClassCastException` at runtime.
- Reusable, self-documenting APIs (`List<String>`, `Map<K,V>`).
- The Collections Framework is built entirely on generics.

## Diagram — Type safety with and without generics
```mermaid
flowchart LR
    subgraph Raw["Without generics (raw List)"]
        A["add(\"text\")"] --> B["add(42)"]
        B --> C["Object refs in list"]
        C --> D["cast to String → ClassCastException"]
    end
    subgraph Gen["With generics List&lt;String&gt;"]
        E["add(\"text\")"] --> F["add(42) → compile error"]
        F --> G["get() returns String, no cast"]
    end
```

## Generic classes
```java
public class Box<T> {
    private T value;
    public void set(T value) { this.value = value; }
    public T get() { return value; }

    public <U> Pair<T, U> pairWith(U other) {
        return new Pair<>(value, other);
    }
}

Box<String> b = new Box<>();
b.set("hello");
String s = b.get();       // no cast
```

## Generic methods
```java
public static <T extends Comparable<T>> T max(List<T> list) {
    T best = list.get(0);
    for (T item : list)
        if (item.compareTo(best) > 0) best = item;
    return best;
}
```

## Bounded type parameters
```java
<T extends Number>             // T is Number or subclass
<T extends CharSequence>       // interface bound
<T extends Comparable<T>>      // recursive bound
```

## Wildcards
| Wildcard | Meaning | Allows |
|----------|---------|--------|
| `?` | any type | read only (as Object) |
| `? extends T` | T or subtype (upper bound) | **read** T |
| `? super T` | T or supertype (lower bound) | **write** T |

**PECS principle**: **P**roducer **E**xtends, **C**onsumer **S**uper.

```java
void printAll(List<? extends Number> nums) {  // producer
    for (Number n : nums) System.out.println(n);
}

void addInts(List<? super Integer> list) {    // consumer
    list.add(1);
    list.add(2);
}
```

## Type erasure
```java
List<String> a = new ArrayList<>();
List<Integer> b = new ArrayList<>();
System.out.println(a.getClass() == b.getClass()); // true
```
- Generic type parameters are removed and replaced by their bounds (usually
  `Object`).
- Consequences: no `new T()`, no `T[]`, no `instanceof List<String>`, no
  overloading by generic type.

## Generic constraints (cannot do)
```java
class X<T> { T[] arr = new T[10]; }   // compile error
if (obj instanceof List<String>) {}   // compile error
List<int> list;                       // primitives not allowed
```

## Common Pitfalls
- Using raw types (`List list`) and losing type safety.
- Confusing `List<Object>` with `List<?>`.
- `ClassCastException` from unchecked casts / heap pollution (mix of raw +
  generic types).
- Trying to create generic arrays.
- Not following PECS in utility APIs.

## Revision Points
1. Generics = compile-time type safety.
2. Bounds: `<T extends X>`.
3. Wildcards: `? extends X` read, `? super X` write.
4. Type erasure removes generics at runtime.
5. Prefer `List<String>` over raw `List`.

## Practice Exercises

1. **Basic — Generic Box class.** Create `class Box<T>` with `set/get` and use it as `Box<String>` and `Box<Integer>`. Print both values. Expected output: `hello` and `42` with no casts.
2. **Intermediate — Bounded generic max.** Write `static <T extends Comparable<T>> T max(T a, T b)` that returns the larger value. Test with `max(3, 9)` and `max("apple", "mango")`. Expected: `9` and `mango`.
3. **Challenge — PECS wildcard method.** Write `static double sumNumbers(List<? extends Number> nums)` (producer/extends) that sums `doubleValue()` of elements. Call it with `List<Integer>` `[1,2,3]` and `List<Double>` `[1.5, 2.5]`. Expected: `6.0` and `4.0`.
