# 27 - Map, HashMap and TreeMap

## Overview
A `Map` stores **key → value** pairs with unique keys. `HashMap` is the
workhorse implementation; `TreeMap` is a sorted map; `LinkedHashMap` preserves
insertion/access order.

## Why it matters
- Maps model dictionaries, caches, counters, indexes, configuration.
- `HashMap` underpins `HashSet` and many framework internals.
- Understanding hashing and resizing explains real-world performance.

## Diagram — HashMap internal structure (Java 8+)
```mermaid
flowchart TD
    subgraph Map["HashMap (table: Node[])"]
        b0["bucket 0"]
        b1["bucket 1"]
        b2["bucket 2"]
        b3["bucket 3"]
    end
    b1 --> n1["Node(k1,v1)"]
    n1 --> n2["Node(k2,v2)"] --> n3["Node(k3,v3)"]
    n3 -.->|"chain > 8 & capacity >= 64"| tree["Red-Black Tree"]
```

## HashMap mechanics
1. `hash(key)` = spread of `key.hashCode()`:
   `(h = key.hashCode()) ^ (h >>> 16)`.
2. Bucket index = `hash & (capacity - 1)` (capacity is a power of two).
3. Default capacity 16, load factor 0.75.
4. When `size > capacity * loadFactor`, the table **resizes** (doubles) and
   rehashes entries.
5. Java 8+ treeifies a bucket when it exceeds 8 nodes and capacity ≥ 64.

```java
Map<String, Integer> ages = new HashMap<>();
ages.put("Arjun", 25);
ages.put("Mia", 30);
ages.put("Arjun", 26);             // overwrites
System.out.println(ages.get("Arjun")); // 26
System.out.println(ages.getOrDefault("Bob", 0)); // 0

for (Map.Entry<String, Integer> e : ages.entrySet()) {
    System.out.println(e.getKey() + " = " + e.getValue());
}
```

## Common Map methods
```java
map.putIfAbsent(key, val);
map.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
map.merge(key, 1, Integer::sum);
map.remove(key, value);            // remove only if value matches
map.getOrDefault(key, fallback);
map.keySet(); map.values(); map.entrySet();
```

### Counting words — idiomatic
```java
Map<String, Integer> counts = new HashMap<>();
for (String w : words) {
    counts.merge(w, 1, Integer::sum);
}
```

## LinkedHashMap
- Extends `HashMap`, keeps a linked list of entries → **insertion order**.
- `new LinkedHashMap<>(16, 0.75f, true)` → **access order** (useful for LRU).

```java
LinkedHashMap<Integer, String> lru =
        new LinkedHashMap<>(16, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<Integer, String> e) {
                return size() > 3;
            }
        };
```

## TreeMap
- Backed by a red-black tree; keys sorted.
- O(log n) for `put`/`get`/`remove`.
- `firstKey`, `lastKey`, `headMap`, `tailMap`, `subMap`, `ceilingKey`, `floorKey`.

```java
TreeMap<String, Integer> tm = new TreeMap<>();
tm.put("banana", 2); tm.put("apple", 5); tm.put("cherry", 1);
System.out.println(tm);            // {apple=5, banana=2, cherry=1}
System.out.println(tm.firstKey()); // apple
```

## Comparison
| Map | Order | get/put | Null keys | Thread-safe |
|-----|-------|---------|-----------|-------------|
| `HashMap` | none | O(1) avg | 1 null key | no |
| `LinkedHashMap` | insertion/access | O(1) avg | yes | no |
| `TreeMap` | sorted | O(log n) | no | no |
| `Hashtable` | none | O(1) | no | yes (legacy) |
| `ConcurrentHashMap` | none | O(1) | no | yes |

## Common Pitfalls
- Using mutable keys (mutating key after insert corrupts lookups).
- Relying on iteration order of `HashMap`.
- Calling `get` and assuming non-null; use `getOrDefault`/`containsKey`.
- Multi-threaded `HashMap` mutation → use `ConcurrentHashMap`.
- Overriding `equals` without `hashCode`.

## Revision Points
1. Map keys are unique; values may repeat.
2. HashMap = array of buckets + hashing, resizes at load factor.
3. TreeMap = O(log n), sorted, `NavigableMap`.
4. LinkedHashMap = predictable order / LRU.
5. `computeIfAbsent` and `merge` are the idiomatic modern APIs.

## Practice Exercises

1. **Basic — Word frequency with HashMap.** Given the words `["java","spring","java","sql","spring","java"]`, build a `Map<String,Integer>` of counts using `getOrDefault` or `merge`. Expected output: `{java=3, spring=2, sql=1}` (order may vary).
2. **Intermediate — Sorted leaderboard with TreeMap.** Store scores in a `TreeMap<Integer,String>` (score -> name) for `(85,"Ravi"), (92,"Asha"), (78,"Meera")`. Print the natural-sorted map, `lastEntry()` (top score), and `descendingMap()`. Expected: top score `92=Asha`.
3. **Challenge — LRU cache with LinkedHashMap.** Create an access-order `LinkedHashMap<Integer,String>` that evicts the eldest entry when `size() > 3` (override `removeEldestEntry`). Insert keys 1,2,3, access key 1, then insert key 4. Print the keys in order. Expected: `[2, 3, 1, 4]` then after eviction `[3, 1, 4]`.
