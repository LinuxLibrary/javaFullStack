# 39 - Streams API

## Overview
The Streams API (Java 8+) processes collections declaratively: you describe
**what** you want (`filter`, `map`, `reduce`) rather than **how** to loop. A
stream is a pipeline of operations over a data source and does not store data.

## Why it matters
- Concise, readable data transformations.
- Easy parallelization with `parallelStream()`.
- Lazy evaluation avoids unnecessary work.
- Functional style reduces off-by-one and mutation bugs.

## Diagram — Stream pipeline
```mermaid
flowchart LR
    S["Source<br/>collection / array / file"] --> I["Intermediate ops (lazy)<br/>filter → map → sorted"]
    I --> T["Terminal op (eager)<br/>collect / forEach / reduce / count"]
```

## Creating streams
```java
Stream<String> fromList = list.stream();
Stream<Integer> fromValues = Stream.of(1, 2, 3);
Stream<String> fromArray = Arrays.stream(array);
Stream<Integer> infinite = Stream.iterate(1, n -> n + 1);
Stream<Double> random = Stream.generate(Math::random).limit(5);
try (Stream<String> lines = Files.lines(Path.of("f.txt"))) { /* ... */ }
```

## Intermediate operations (lazy)
| Operation | Purpose |
|-----------|---------|
| `filter(pred)` | Keep matching elements |
| `map(fn)` | Transform each element |
| `flatMap(fn)` | Transform + flatten nested streams |
| `distinct()` | Remove duplicates |
| `sorted()` / `sorted(cmp)` | Sort |
| `limit(n)` / `skip(n)` | Truncate / skip |
| `peek(consumer)` | Debug side-effect |
| `takeWhile` / `dropWhile` (Java 9) | Conditional truncation |

## Terminal operations (eager)
| Operation | Returns |
|-----------|---------|
| `collect(Collectors.toList())` | List |
| `toList()` (Java 16) | Immutable list |
| `forEach(consumer)` | void |
| `reduce(identity, op)` | single value |
| `count()` | long |
| `anyMatch` / `allMatch` / `noneMatch` | boolean |
| `findFirst` / `findAny` | Optional |
| `min` / `max` | Optional |
| `sum` / `average` (primitive streams) | number |

## Examples
```java
List<String> names = List.of("Arjun", "Mia", "Bob", "Alice");

List<String> result = names.stream()
    .filter(n -> n.length() > 3)
    .map(String::toUpperCase)
    .sorted()
    .collect(Collectors.toList());
// [ALICE, ARJUN]
```

### flatMap — flattening
```java
List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3, 4));
List<Integer> flat = nested.stream()
    .flatMap(List::stream)
    .collect(Collectors.toList());   // [1, 2, 3, 4]
```

### reduce
```java
int sum = Stream.of(1, 2, 3, 4)
    .reduce(0, Integer::sum);        // 10
Optional<Integer> max = Stream.of(1, 9, 3).max(Integer::compare);
```

### Collectors
```java
Map<Integer, List<String>> byLength = names.stream()
    .collect(Collectors.groupingBy(String::length));

String joined = names.stream().collect(Collectors.joining(", "));

Map<Boolean, List<String>> partition = names.stream()
    .collect(Collectors.partitioningBy(n -> n.length() > 3));

IntSummaryStatistics stats = names.stream()
    .collect(Collectors.summarizingInt(String::length));
```

## Primitive streams
```java
IntStream.rangeClosed(1, 5).sum();          // 15
IntStream.range(0, 3).boxed()...            // IntStream → Stream<Integer>
list.stream().mapToInt(String::length).average();
```
Avoids boxing overhead for numeric pipelines.

## Lazy vs eager
```java
Stream.of("a", "b", "c")
    .filter(s -> { System.out.println("filter " + s); return true; })
    .map(s -> { System.out.println("map " + s); return s; });
// prints nothing — no terminal operation!
```

## Stream rules
- A stream can be consumed **once**; reuse throws `IllegalStateException`.
- Streams do not modify the source.
- `parallelStream()` uses the common ForkJoinPool; measure before using.
- Side effects in `map`/`filter` are discouraged (use `peek` for debugging only).

## Common Pitfalls
- Forgetting a terminal operation (pipeline never runs).
- Reusing a consumed stream.
- Using `parallelStream` for I/O-bound or tiny datasets.
- `Collectors.toMap` with duplicate keys → `IllegalStateException` (use merge).
- Assuming `forEach` preserves order in parallel streams.

## Revision Points
1. Stream = lazy pipeline + terminal operation.
2. `map` transforms, `flatMap` flattens.
3. `collect`/`reduce` produce results.
4. Use primitive streams to avoid boxing.
5. Parallelism is not automatically faster.

## Practice Exercises

1. **Basic — Filter, map, sort.** From `List.of("Arjun", "Mia", "Bob", "Alice")` keep names longer than 3 chars, uppercase them, and sort with `collect`. Expected output: `[ALICE, ARJUN]`.
2. **Intermediate — Group by length.** Use `Collectors.groupingBy(String::length)` on the same list and print the resulting `Map`. Expected: `{3=[Mia, Bob], 5=[Arjun, Alice]}`.
3. **Challenge — Flat-map and sum.** Given `List<List<Integer>>` `[[1,2],[3,4]]`, `flatMap` to a stream, keep even numbers, and total with `mapToInt(...).sum()`. Expected: `6`.
