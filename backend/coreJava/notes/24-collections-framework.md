# 24 - Java Collections Framework (Overview)

## Overview
The Collections Framework is a unified architecture for storing and manipulating
groups of objects. It provides interfaces (`Collection`, `List`, `Set`, `Queue`,
`Map`), implementations, and algorithms (`Collections` utility).

## Why it matters
- Most real applications manipulate collections: lists of users, sets of tags,
  maps of configuration.
- Choosing the right data structure drives performance and correctness.
- The framework is consistent, generic, and interoperable.

## Diagram — Collections hierarchy
```mermaid
flowchart TD
    Iterable --> Collection
    Collection --> List
    Collection --> Set
    Collection --> Queue
    List --> ArrayList
    List --> LinkedList
    List --> Vector
    Set --> HashSet
    Set --> LinkedHashSet
    Set --> SortedSet
    SortedSet --> TreeSet
    Queue --> Deque
    Deque --> ArrayDeque
    Queue --> PriorityQueue
    Map --> HashMap
    Map --> LinkedHashMap
    Map --> SortedMap
    SortedMap --> TreeMap
    Map --> Hashtable
```

## Key Concepts
- `Collection` is the base for `List`, `Set`, `Queue` (not `Map`).
- `List`: ordered, allows duplicates.
- `Set`: no duplicates.
- `Queue`/`Deque`: FIFO / double-ended.
- `Map`: key → value pairs, unique keys.
- Iterate with `for-each` or `Iterator`; modifying during iteration requires
  `Iterator.remove()` or `removeIf`.

## Choosing the right collection
| Need | Use |
|------|-----|
| Indexed access, frequent reads | `ArrayList` |
| Frequent insert/delete at ends | `LinkedList` / `ArrayDeque` |
| Unique elements | `HashSet` |
| Unique + sorted | `TreeSet` |
| Unique + insertion order | `LinkedHashSet` |
| Key-value lookup | `HashMap` |
| Key-value + sorted keys | `TreeMap` |
| Key-value + insertion order | `LinkedHashMap` |
| Thread-safe map | `ConcurrentHashMap` |
| Thread-safe list | `CopyOnWriteArrayList` |

## Complexity cheat-sheet
| Operation | ArrayList | LinkedList | HashSet | TreeSet | HashMap | TreeMap |
|-----------|-----------|------------|---------|---------|---------|---------|
| add | O(1)* | O(1) | O(1) | O(log n) | O(1) | O(log n) |
| get by index | O(1) | O(n) | – | – | – | – |
| contains | O(n) | O(n) | O(1) | O(log n) | O(1) | O(log n) |
| remove | O(n) | O(1)** | O(1) | O(log n) | O(1) | O(log n) |

\* amortized, \*\* if node reference known.

## Iteration
```java
List<String> names = List.of("A", "B", "C");

for (String n : names) System.out.println(n);

Iterator<String> it = new ArrayList<>(names).iterator();
while (it.hasNext()) {
    if (it.next().equals("B")) it.remove();
}
```

## Utility class `Collections`
```java
Collections.sort(list);
Collections.reverse(list);
Collections.shuffle(list);
Collections.max(list);
Collections.unmodifiableList(list);
```

## Common Pitfalls
- `ConcurrentModificationException` when modifying a collection while iterating.
- Using `ArrayList` for frequent mid-list insertions.
- `Arrays.asList` returns a fixed-size list (no add/remove) backed by the array.
- Mutable objects as map keys (hash changes after insertion).
- Assuming `HashMap` iteration order.

## Revision Points
1. Know the four core interfaces: List, Set, Queue, Map.
2. Match the data structure to the access pattern.
3. Iterators are fail-fast (most non-concurrent implementations).
4. Use `Collections` and `List.of`/`Map.of` for utilities and immutability.

## Practice Exercises

1. **Basic — Pick the right collection.** Given names `["Asha","Ravi","Asha","Meera"]`, store them in a `List` and also in a `HashSet`. Print both sizes and contents. Expected: list size `4` with duplicate, set size `3` with duplicates removed.
2. **Intermediate — Sort and search with Collections.** Create an `ArrayList<Integer>` with `[42, 7, 19, 7, 3]`, sort it with `Collections.sort`, reverse it, and print `Collections.max` and `Collections.frequency(list, 7)`. Expected: sorted `[3,7,7,19,42]`, reversed `[42,19,7,7,3]`, max `42`, frequency of 7 is `2`.
3. **Challenge — Safe removal with Iterator.** Build a `List<String>` of `["java","", "spring","", "sql"]` and remove all empty strings using an `Iterator` (not a for-each remove). Then make it unmodifiable with `Collections.unmodifiableList` and show that `add` throws `UnsupportedOperationException`. Expected: final list `[java, spring, sql]`, add throws `UnsupportedOperationException`.
