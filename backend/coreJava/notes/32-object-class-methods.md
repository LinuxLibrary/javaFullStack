# 32 - The Object Class (equals, hashCode, toString, clone)

## Overview
`java.lang.Object` is the root of the class hierarchy. Every class inherits its
methods. Overriding them correctly is fundamental for collections, debugging,
cloning, and frameworks.

## Why it matters
- `HashMap`/`HashSet` rely on `equals` and `hashCode`.
- Logging relies on `toString`.
- `clone` and `finalize` have subtle contracts.
- Frameworks use reflection on `Object` methods.

## Diagram — Object methods
```mermaid
flowchart TD
    Object --> E[equals]
    Object --> H[hashCode]
    Object --> T[toString]
    Object --> C[clone]
    Object --> G[getClass]
    Object --> F[finalize deprecated]
    Object --> N[notify / notifyAll / wait]
```

## `equals`
Default is reference equality (`==`). Override for value equality.

### The contract
- **Reflexive**: `x.equals(x)` is true.
- **Symmetric**: `x.equals(y)` ⇔ `y.equals(x)`.
- **Transitive**: if `x.equals(y)` and `y.equals(z)` then `x.equals(z)`.
- **Consistent**: same result on repeated calls (for unchanged objects).
- `x.equals(null)` is false.

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    User u = (User) o;
    return age == u.age && Objects.equals(name, u.name);
}
```

## `hashCode`
- Default: identity-based hash (varies between runs).
- Contract: if `a.equals(b)` then `a.hashCode() == b.hashCode()`.
- The reverse is **not** required (collisions are allowed).
- Must be consistent with `equals`.

```java
@Override
public int hashCode() {
    return Objects.hash(name, age);
}
```

## `toString`
Default prints `ClassName@hashCodeHex`. Override for readable logs.
```java
@Override
public String toString() {
    return "User{name='" + name + "', age=" + age + "}";
}
```

## `clone`
- `Object.clone()` is `protected` and does a **shallow** copy.
- To support cloning publicly: implement `Cloneable` and override `clone()`.
- Prefer copy constructors or static factory methods over `Cloneable`.

```java
class Point implements Cloneable {
    int x, y;
    @Override
    public Point clone() {
        try {
            return (Point) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
```

### Shallow vs deep
```mermaid
flowchart LR
    subgraph Shallow
        O1[Original] --> R1[shared Address]
        C1[Clone] --> R1
    end
    subgraph Deep
        O2[Original] --> R2[Address A]
        C2[Clone] --> R3[Address B copy]
    end
```

## `getClass`, `wait`, `notify`, `finalize`
- `getClass()` returns runtime class (not overridable).
- `wait`/`notify`/`notifyAll` are for inter-thread coordination (must own the
  monitor).
- `finalize()` is deprecated and unreliable — use try-with-resources /
  `Cleaner`.

## Common Pitfalls
- Overriding `equals` but not `hashCode`.
- Using mutable fields in `hashCode`.
- `equals` using `instanceof` with subclasses breaks symmetry sometimes; use
  `getClass()` when strict.
- Deep clone forgotten → shared mutable state.
- Calling `wait`/`notify` without holding the lock → `IllegalMonitorStateException`.

## Revision Points
1. `equals`/`hashCode` must be consistent.
2. `toString` for debugging.
3. `clone` is shallow by default; prefer copy constructors.
4. `finalize` is deprecated.
5. `Objects.equals` and `Objects.hash` simplify implementations.

## Practice Exercises

1. **Basic — Override toString.** Create a `Book` class with `title` and `price` and override `toString()` to return `Book{title='Java', price=499.0}`. Print the object directly. Expected output: `Book{title='Java', price=499.0}`.
2. **Intermediate — equals and hashCode contract.** Create `Point(int x,int y)` overriding `equals` and `hashCode` (use `Objects.hash`). Show that `new Point(1,2).equals(new Point(1,2))` is true and both have the same hash code. Also put them in a `HashSet` and verify size is 1. Expected: `true`, same hash, set size `1`.
3. **Challenge — Shallow clone pitfall.** Create `Person` with a mutable `int[] scores`. Implement `clone()` via `super.clone()` (shallow). Clone an object, change `clone.scores[0]`, and show the original also changed. Then fix with a deep copy of the array. Expected: shallow copy shows original mutated; deep copy keeps original `[90, 80]`.
