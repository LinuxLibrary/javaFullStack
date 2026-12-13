# 37 - Concurrency Utilities (java.util.concurrent)

## Overview
The `java.util.concurrent` package provides high-level concurrency building
blocks: executors, thread pools, concurrent collections, synchronizers, and
atomic variables. These replace raw `Thread`/`synchronized` for most use cases.

## Why it matters
- Thread pools avoid the cost of creating a thread per task.
- Concurrent collections give thread-safe data structures without manual locks.
- `CompletableFuture` enables asynchronous, non-blocking pipelines.
- Fewer bugs than hand-rolled synchronization.

## Diagram — Executor architecture
```mermaid
flowchart LR
    Tasks["Runnable/Callable tasks"] --> Q["BlockingQueue"]
    Q --> P["ThreadPool (core/max threads)"]
    P --> R["Worker threads"]
    R --> F["Future results"]
```

## Executors & thread pools
```java
ExecutorService pool = Executors.newFixedThreadPool(4);

Future<Integer> future = pool.submit(() -> {
    Thread.sleep(1000);
    return 42;
});

Integer result = future.get();   // blocks until done
pool.shutdown();
```

### Common factory methods
| Factory | Behavior |
|---------|----------|
| `newFixedThreadPool(n)` | Fixed n workers |
| `newCachedThreadPool()` | Grows as needed, reuses idle |
| `newSingleThreadExecutor()` | Serial execution |
| `newScheduledThreadPool(n)` | Delayed/periodic tasks |
| `newVirtualThreadPerTaskExecutor()` | Java 21 virtual threads |

### Custom pool (better for production)
```java
ThreadPoolExecutor pool = new ThreadPoolExecutor(
    4, 8, 60, TimeUnit.SECONDS,
    new ArrayBlockingQueue<>(100),
    new ThreadPoolExecutor.CallerRunsPolicy());
```

## Callable & Future
- `Callable<V>` returns a value and can throw checked exceptions.
- `Future<V>` represents a pending result: `get()`, `isDone()`, `cancel()`.

```java
Future<String> f = pool.submit(() -> "done");
while (!f.isDone()) { /* do other work */ }
System.out.println(f.get());
```

## CompletableFuture
```java
CompletableFuture.supplyAsync(() -> fetchUser(id))
    .thenApply(user -> enrich(user))
    .thenAccept(user -> System.out.println(user))
    .exceptionally(ex -> { ex.printStackTrace(); return null; });

// Combine two async results
CompletableFuture<String> combined =
    a.thenCombine(b, (x, y) -> x + y);

// Wait for all
CompletableFuture.allOf(f1, f2, f3).join();
```

### Pipeline
```mermaid
flowchart LR
    S[supplyAsync fetch] --> A[thenApply enrich] --> C[thenAccept print]
    S -.-> E[exceptionally]
    A -.-> E
```

## Concurrent collections
| Collection | Notes |
|------------|-------|
| `ConcurrentHashMap` | Lock-striped, no null keys/values |
| `CopyOnWriteArrayList` | Great for read-heavy lists |
| `ConcurrentLinkedQueue` | Lock-free FIFO |
| `BlockingQueue` | Producer/consumer (`ArrayBlockingQueue`, `LinkedBlockingQueue`) |
| `ConcurrentSkipListMap` | Sorted, concurrent |

```java
ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
map.merge("hits", 1, Integer::sum);
```

## Synchronizers
- `CountDownLatch` — wait for N events.
- `CyclicBarrier` — threads meet at a barrier.
- `Semaphore` — limit concurrent access to N.
- `Phaser` — advanced barrier.

```java
CountDownLatch latch = new CountDownLatch(3);
for (int i = 0; i < 3; i++) {
    pool.submit(() -> { task(); latch.countDown(); });
}
latch.await();   // wait until count reaches 0
```

## Atomic classes
```java
AtomicInteger count = new AtomicInteger();
count.incrementAndGet();
count.compareAndSet(expected, update);
```
- Lock-free via CAS (compare-and-swap).
- `AtomicLong`, `AtomicReference`, `LongAdder` (higher throughput under
  contention).

## Common Pitfalls
- Using unbounded queues → memory pressure.
- Forgetting `shutdown()` → JVM may not exit.
- Blocking `future.get()` without timeout.
- Mixing synchronized and concurrent structures incorrectly.
- Creating a new pool per request (use one shared pool).

## Revision Points
1. Prefer executors over raw threads.
2. `Callable`/`Future` = async with results.
3. `CompletableFuture` = composable async pipelines.
4. Concurrent collections avoid manual locking.
5. Increment via `Atomic*`, not `volatile`.

## Practice Exercises

1. **Basic — Submit a `Callable`.** Use `Executors.newFixedThreadPool(2)` to submit `() -> 6 * 7`, print `future.get()`, then `shutdown()`. Expected output: `42`.
2. **Intermediate — Compose a pipeline.** Chain `CompletableFuture.supplyAsync(() -> "arjun")` → `thenApply(String::toUpperCase)` → `thenApply(s -> s + "!")` and `join()`. Expected: `ARJUN!`.
3. **Challenge — Coordinate workers.** Start 3 pooled tasks that each `countDown()` a `CountDownLatch(3)` and write to a `ConcurrentHashMap`; after `await()` print size. Expected: `all done, map size=3`.
