# 27 - Map, HashMap and TreeMap — Practice

Source: [27 - Map, HashMap and TreeMap](../../coreJava/notes/27-map-hashmap-treemap.md)

## Practice Exercises

1. **Basic — Word frequency with HashMap.** Given the words `["java","spring","java","sql","spring","java"]`, build a `Map<String,Integer>` of counts using `getOrDefault` or `merge`. Expected output: `{java=3, spring=2, sql=1}` (order may vary).
2. **Intermediate — Sorted leaderboard with TreeMap.** Store scores in a `TreeMap<Integer,String>` (score -> name) for `(85,"Ravi"), (92,"Asha"), (78,"Meera")`. Print the natural-sorted map, `lastEntry()` (top score), and `descendingMap()`. Expected: top score `92=Asha`.
3. **Challenge — LRU cache with LinkedHashMap.** Create an access-order `LinkedHashMap<Integer,String>` that evicts the eldest entry when `size() > 3` (override `removeEldestEntry`). Insert keys 1,2,3, access key 1, then insert key 4. Print the keys in order. Expected: `[2, 3, 1, 4]` then after eviction `[3, 1, 4]`.
