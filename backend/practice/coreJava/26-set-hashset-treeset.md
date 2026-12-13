# 26 - Set, HashSet, LinkedHashSet and TreeSet — Practice

Source: [26 - Set, HashSet, LinkedHashSet and TreeSet](../../coreJava/notes/26-set-hashset-treeset.md)

## Practice Exercises

1. **Basic — Deduplicate with HashSet.** Given `List<Integer> nums = List.of(5,1,3,5,2,1,3)`, add them to a `HashSet` and print the set and its size. Expected: size `4`, elements `{1,2,3,5}` (order not guaranteed).
2. **Intermediate — TreeSet navigation.** Insert `[50, 10, 30, 40, 20]` into a `TreeSet<Integer>`. Print the sorted set, `first()`, `last()`, `floor(35)`, and `ceiling(35)`. Expected: `[10,20,30,40,50]`, first `10`, last `50`, floor `30`, ceiling `40`.
3. **Challenge — Unique objects by equals/hashCode.** Create a `record Student(int id, String name)` (or a class with overridden `equals`/`hashCode` on `id`) and add `new Student(1,"A")`, `new Student(2,"B")`, `new Student(1,"A-dup")` to a `HashSet`. Print size and contents to confirm the duplicate id is rejected. Expected: size `2` containing ids 1 and 2.
