# 25 - List, ArrayList and LinkedList — Practice

Source: [25 - List, ArrayList and LinkedList](../../coreJava/notes/25-list-arraylist-linkedlist.md)

## Practice Exercises

1. **Basic — ArrayList CRUD.** Create an `ArrayList<String>` of cities, add `"Delhi","Pune","Chennai"`, insert `"Mumbai"` at index 1, replace index 2 with `"Bengaluru"`, and remove `"Chennai"`. Print the final list and `size()`. Expected: `[Delhi, Mumbai, Bengaluru]`, size `3`.
2. **Intermediate — LinkedList as a queue.** Use a `LinkedList<Integer>` as a queue: `addLast` 10,20,30, then `peekFirst()`, then `removeFirst()` twice, then `addLast(40)`. Print the queue after each step. Expected final state: `[30, 40]`.
3. **Challenge — Remove negatives without ConcurrentModificationException.** Given `ArrayList<Integer> nums = new ArrayList<>(List.of(5, -1, 3, -7, 8, -2))`, remove all negative numbers using `Iterator.remove()` (not for-each). Then show the wrong way in a comment. Expected final list: `[5, 3, 8]`.
