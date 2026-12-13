# 26 - Set, HashSet, LinkedHashSet and TreeSet

## Overview
A `Set` is a collection that contains **no duplicate elements**. The three main
implementations differ in ordering and performance: `HashSet` (unordered,
fastest), `LinkedHashSet` (insertion order), `TreeSet` (sorted).

## Why it matters
- De-duplication is a common requirement (unique usernames, tags, IDs).
- Set operations (union, intersection, difference) model many algorithms.
- `TreeSet` provides ordered navigation (range, ceiling, floor).

## Diagram — Set implementations
```mermaid
flowchart TD
    Set --> HS[HashSet<br/>hash table<br/>no order]
    Set --> LHS[LinkedHashSet<br/>hash table + linked list<br/>insertion order]
    Set --> SortedSet
    SortedSet --> TS[TreeSet<br/>red-black tree<br/>sorted order]
```

## HashSet internals
- Backed by a `HashMap` where the value is a dummy `PRESENT` object.
- `add(e)` → `map.put(e, PRESENT)`.
- Uniqueness is determined by `hashCode()` **and** `equals()`.
- A good `hashCode` distributes elements across buckets → O(1) average.
- Java 8+ converts long collision chains into balanced trees (O(log n) worst).

```java
Set<String> set = new HashSet<>();
set.add("Java");
set.add("Spring");
set.add("Java");        // ignored
System.out.println(set.size());   // 2
System.out.println(set.contains("Spring")); // true
```

## LinkedHashSet
- Preserves **insertion order** using an additional doubly-linked list.
- Slightly more memory and slower than `HashSet`, but predictable iteration.

```java
Set<String> ordered = new LinkedHashSet<>();
ordered.add("b"); ordered.add("a"); ordered.add("c");
System.out.println(ordered);   // [b, a, c]
```

## TreeSet
- Backed by a `TreeMap` (red-black tree).
- Elements are sorted by natural order (`Comparable`) or a `Comparator`.
- Navigation methods: `first()`, `last()`, `headSet()`, `tailSet()`,
  `ceiling()`, `floor()`, `higher()`, `lower()`.

```java
TreeSet<Integer> ts = new TreeSet<>();
ts.add(30); ts.add(10); ts.add(20);
System.out.println(ts);          // [10, 20, 30]
System.out.println(ts.ceiling(15)); // 20
System.out.println(ts.floor(15));   // 10
```

### Custom comparator
```java
Set<String> byLength = new TreeSet<>(Comparator.comparingInt(String::length));
byLength.add("ccc"); byLength.add("a"); byLength.add("bb");
System.out.println(byLength);    // [a, bb, ccc]
```

## hashCode/equals contract
```java
@Override
public int hashCode() { return Objects.hash(id, name); }

@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof User)) return false;
    User u = (User) o;
    return id == u.id && Objects.equals(name, u.name);
}
```
If `equals` is overridden but `hashCode` is not, duplicates leak into hash-based
sets/maps.

## Complexity
| Op | HashSet | LinkedHashSet | TreeSet |
|----|---------|---------------|---------|
| add | O(1) | O(1) | O(log n) |
| contains | O(1) | O(1) | O(log n) |
| iteration | unordered | insertion | sorted |
| memory | low | medium | medium/high |

## Common Pitfalls
- Mutating an object after adding it to a `HashSet` (hash changes → lost).
- Adding non-`Comparable` objects to a `TreeSet` without a comparator.
- Assuming `HashSet` preserves any order.
- Using `==` semantics for duplicate detection.

## Revision Points
1. `Set` forbids duplicates.
2. `HashSet` = fastest, unordered.
3. `LinkedHashSet` = insertion order.
4. `TreeSet` = sorted, `NavigableSet` operations.
5. `hashCode`/`equals` must be consistent.

## Practice Exercises

1. **Basic — Deduplicate with HashSet.** Given `List<Integer> nums = List.of(5,1,3,5,2,1,3)`, add them to a `HashSet` and print the set and its size. Expected: size `4`, elements `{1,2,3,5}` (order not guaranteed).
2. **Intermediate — TreeSet navigation.** Insert `[50, 10, 30, 40, 20]` into a `TreeSet<Integer>`. Print the sorted set, `first()`, `last()`, `floor(35)`, and `ceiling(35)`. Expected: `[10,20,30,40,50]`, first `10`, last `50`, floor `30`, ceiling `40`.
3. **Challenge — Unique objects by equals/hashCode.** Create a `record Student(int id, String name)` (or a class with overridden `equals`/`hashCode` on `id`) and add `new Student(1,"A")`, `new Student(2,"B")`, `new Student(1,"A-dup")` to a `HashSet`. Print size and contents to confirm the duplicate id is rejected. Expected: size `2` containing ids 1 and 2.
