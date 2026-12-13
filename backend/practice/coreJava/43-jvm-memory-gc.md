# 43 - JVM Architecture, Memory Model & Garbage Collection — Practice

Source: [43 - JVM Architecture, Memory Model & Garbage Collection](../../coreJava/notes/43-jvm-memory-gc.md)

## Practice Exercises

1. **Basic — Which area holds what?** For `new int[1000]` created inside a method call, state where the array and the local reference live. Expected: `array → heap (shared)`, `local frame → JVM stack (per thread)`.
2. **Intermediate — Name the flags.** Give the flag that dumps the heap on failure and the one that sets the maximum heap. Expected: `-XX:+HeapDumpOnOutOfMemoryError` and `-Xmx`.
3. **Challenge — Pick a collector.** Choose a collector for a 32 GB heap needing sub-10 ms pauses, and one for a small single-core CLI tool. Expected: `ZGC` (large heap, low pause) and `Serial` (small/single-core).
