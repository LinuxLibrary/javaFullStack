# 39 - Streams API — Practice

Source: [39 - Streams API](../../coreJava/notes/39-streams-api.md)

## Practice Exercises

1. **Basic — Filter, map, sort.** From `List.of("Arjun", "Mia", "Bob", "Alice")` keep names longer than 3 chars, uppercase them, and sort with `collect`. Expected output: `[ALICE, ARJUN]`.
2. **Intermediate — Group by length.** Use `Collectors.groupingBy(String::length)` on the same list and print the resulting `Map`. Expected: `{3=[Mia, Bob], 5=[Arjun, Alice]}`.
3. **Challenge — Flat-map and sum.** Given `List<List<Integer>>` `[[1,2],[3,4]]`, `flatMap` to a stream, keep even numbers, and total with `mapToInt(...).sum()`. Expected: `6`.
