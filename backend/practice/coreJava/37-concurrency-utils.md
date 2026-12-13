# 37 - Concurrency Utilities (java.util.concurrent) — Practice

Source: [37 - Concurrency Utilities (java.util.concurrent)](../../coreJava/notes/37-concurrency-utils.md)

## Practice Exercises

1. **Basic — Submit a `Callable`.** Use `Executors.newFixedThreadPool(2)` to submit `() -> 6 * 7`, print `future.get()`, then `shutdown()`. Expected output: `42`.
2. **Intermediate — Compose a pipeline.** Chain `CompletableFuture.supplyAsync(() -> "arjun")` → `thenApply(String::toUpperCase)` → `thenApply(s -> s + "!")` and `join()`. Expected: `ARJUN!`.
3. **Challenge — Coordinate workers.** Start 3 pooled tasks that each `countDown()` a `CountDownLatch(3)` and write to a `ConcurrentHashMap`; after `await()` print size. Expected: `all done, map size=3`.
