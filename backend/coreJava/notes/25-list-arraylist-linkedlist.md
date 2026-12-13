# 25 - List, ArrayList and LinkedList

## Overview
`List` is an ordered collection that allows duplicates and positional access.
`ArrayList` is a resizable array; `LinkedList` is a doubly-linked list. Knowing
their internal representation explains their performance characteristics.

## Why it matters
- `ArrayList` is the default list in almost every application.
- `LinkedList` shines for queue-like operations but is surprisingly poor at
  indexed access.
- Interviews frequently ask the ArrayList vs LinkedList trade-off.

## Diagram — Internal structure
```mermaid
flowchart LR
    subgraph AL[ArrayList]
        direction LR
        a0[0] --- a1[1] --- a2[2] --- a3[3] --- a4[4] --- free[null...]
    end
    subgraph LL[LinkedList]
        direction LR
        h[head] --> n1["Node 10"] --> n2["Node 20"] --> n3["Node 30"] --> t[tail]
        n3 --> n2
        n2 --> n1
        n1 --> h
    end
```

## ArrayList internals
- Backed by an `Object[] elementData`.
- Default capacity is 10 (lazily allocated on first add).
- Growth: `newCapacity = oldCapacity + (oldCapacity >> 1)` (≈1.5×).
- `get(i)` is O(1); insert/remove at an index shifts elements O(n).
- `trimToSize()` reduces capacity to the current size.

```java
List<String> list = new ArrayList<>();
list.add("Java");
list.add(0, "Core");        // shift right
list.set(1, "Spring");
list.remove("Core");
System.out.println(list);   // [Java, Spring]
```

## LinkedList internals
- Singly? No — `java.util.LinkedList` is a **doubly-linked** list.
- Each `Node<E>` holds `item`, `next`, `prev`.
- `get(i)` walks from the nearest end → O(n).
- `addFirst`, `addLast`, `removeFirst`, `removeLast` → O(1).
- Also implements `Deque`, so it can be used as a stack/queue.

```java
LinkedList<Integer> ll = new LinkedList<>();
ll.addFirst(1);
ll.addLast(3);
ll.add(1, 2);
System.out.println(ll.get(2)); // 3  (walks list)
ll.removeLast();
```

## When to use what
| Scenario | Choice |
|----------|--------|
| Random access, iteration | `ArrayList` |
| Frequent add/remove at head | `LinkedList`/`ArrayDeque` |
| Stack/Queue | `ArrayDeque` (preferred) |
| Thread-safe list | `CopyOnWriteArrayList` / `Collections.synchronizedList` |

## Array vs ArrayList
| Aspect | Array | ArrayList |
|--------|-------|-----------|
| Size | Fixed | Dynamic |
| Primitives | Yes | Only wrapper types (autoboxing) |
| Generics | No | Yes |
| Performance | Slightly faster | Slight overhead |

## Common Pitfalls
- Removing elements by value while iterating → `ConcurrentModificationException`.
- Using `LinkedList` for indexed access in a loop (O(n²)).
- Forgetting that `ArrayList` growth copies the backing array.
- `Arrays.asList(arr)` is fixed-size, not a normal `ArrayList`.

## Revision Points
1. `ArrayList` = dynamic array, O(1) random access.
2. `LinkedList` = doubly-linked list, O(1) end operations, O(n) access.
3. Default to `ArrayList`; use `ArrayDeque` for stacks/queues.
4. Pre-size `ArrayList` when the count is known.

## Practice Exercises

1. **Basic — ArrayList CRUD.** Create an `ArrayList<String>` of cities, add `"Delhi","Pune","Chennai"`, insert `"Mumbai"` at index 1, replace index 2 with `"Bengaluru"`, and remove `"Chennai"`. Print the final list and `size()`. Expected: `[Delhi, Mumbai, Bengaluru]`, size `3`.
2. **Intermediate — LinkedList as a queue.** Use a `LinkedList<Integer>` as a queue: `addLast` 10,20,30, then `peekFirst()`, then `removeFirst()` twice, then `addLast(40)`. Print the queue after each step. Expected final state: `[30, 40]`.
3. **Challenge — Remove negatives without ConcurrentModificationException.** Given `ArrayList<Integer> nums = new ArrayList<>(List.of(5, -1, 3, -7, 8, -2))`, remove all negative numbers using `Iterator.remove()` (not for-each). Then show the wrong way in a comment. Expected final list: `[5, 3, 8]`.
