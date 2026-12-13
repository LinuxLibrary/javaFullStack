# 24 - Java Collections Framework (Overview) — Practice

Source: [24 - Java Collections Framework (Overview)](../../coreJava/notes/24-collections-framework.md)

## Practice Exercises

1. **Basic — Pick the right collection.** Given names `["Asha","Ravi","Asha","Meera"]`, store them in a `List` and also in a `HashSet`. Print both sizes and contents. Expected: list size `4` with duplicate, set size `3` with duplicates removed.
2. **Intermediate — Sort and search with Collections.** Create an `ArrayList<Integer>` with `[42, 7, 19, 7, 3]`, sort it with `Collections.sort`, reverse it, and print `Collections.max` and `Collections.frequency(list, 7)`. Expected: sorted `[3,7,7,19,42]`, reversed `[42,19,7,7,3]`, max `42`, frequency of 7 is `2`.
3. **Challenge — Safe removal with Iterator.** Build a `List<String>` of `["java","", "spring","", "sql"]` and remove all empty strings using an `Iterator` (not a for-each remove). Then make it unmodifiable with `Collections.unmodifiableList` and show that `add` throws `UnsupportedOperationException`. Expected: final list `[java, spring, sql]`, add throws `UnsupportedOperationException`.
