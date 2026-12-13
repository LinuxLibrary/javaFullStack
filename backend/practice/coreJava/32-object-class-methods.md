# 32 - The Object Class (equals, hashCode, toString, clone) — Practice

Source: [32 - The Object Class (equals, hashCode, toString, clone)](../../coreJava/notes/32-object-class-methods.md)

## Practice Exercises

1. **Basic — Override toString.** Create a `Book` class with `title` and `price` and override `toString()` to return `Book{title='Java', price=499.0}`. Print the object directly. Expected output: `Book{title='Java', price=499.0}`.
2. **Intermediate — equals and hashCode contract.** Create `Point(int x,int y)` overriding `equals` and `hashCode` (use `Objects.hash`). Show that `new Point(1,2).equals(new Point(1,2))` is true and both have the same hash code. Also put them in a `HashSet` and verify size is 1. Expected: `true`, same hash, set size `1`.
3. **Challenge — Shallow clone pitfall.** Create `Person` with a mutable `int[] scores`. Implement `clone()` via `super.clone()` (shallow). Clone an object, change `clone.scores[0]`, and show the original also changed. Then fix with a deep copy of the array. Expected: shallow copy shows original mutated; deep copy keeps original `[90, 80]`.
