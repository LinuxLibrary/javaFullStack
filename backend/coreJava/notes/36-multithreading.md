# 36 - Multithreading

## Overview
A **thread** is the smallest unit of execution. Multithreading lets a program
perform multiple tasks concurrently, improving responsiveness and utilizing
multi-core CPUs. It introduces complexity: shared state, race conditions, and
visibility.

## Why it matters
- Servers handle many requests concurrently.
- Background work keeps UIs responsive.
- Java's memory model and concurrency utilities are interview staples.

## Diagram — Thread lifecycle
```mermaid
stateDiagram-v2
    [*] --> New: new Thread()
    New --> Runnable: start()
    Runnable --> Running: scheduler
    Running --> Blocked: wait for lock
    Running --> Waiting: wait()/join()
    Running --> TimedWaiting: sleep(t)
    Blocked --> Runnable
    Waiting --> Runnable: notify()
    TimedWaiting --> Runnable: timeout
    Running --> Terminated: run() ends
    Terminated --> [*]
```

## Creating threads
```java
// 1. Implement Runnable (preferred)
Thread t1 = new Thread(() -> System.out.println("Runnable"));
t1.start();

// 2. Extend Thread
class MyThread extends Thread {
    public void run() { System.out.println("Thread"); }
}
new MyThread().start();
```

## Core methods
| Method | Purpose |
|--------|---------|
| `start()` | Begins execution in a new thread |
| `run()` | The task (called by JVM) |
| `sleep(ms)` | Pause without releasing locks |
| `join()` | Wait for another thread to finish |
| `yield()` | Hint to the scheduler |
| `interrupt()` | Signal a thread to stop waiting |
| `isAlive()` | Whether the thread is still running |

## Race condition example
```java
class Counter {
    private int count = 0;
    public void increment() { count++; }   // not atomic!
    public int get() { return count; }
}
```
`count++` is read–modify–write; two threads can interleave and lose updates.

```mermaid
sequenceDiagram
    participant T1
    participant Mem as count=0
    participant T2
    T1->>Mem: read 0
    T2->>Mem: read 0
    T1->>Mem: write 1
    T2->>Mem: write 1
    Note over Mem: Two increments → count=1 (lost update)
```

## `synchronized`
```java
class Counter {
    private int count = 0;
    public synchronized void increment() { count++; }  // monitor lock
    public synchronized int get() { return count; }
}
```
- **Intrinsic lock (monitor)** per object.
- Ensures mutual exclusion and memory visibility.
- Static synchronized locks the `Class` object.

## `volatile`
- Guarantees **visibility** of writes to other threads.
- Does **not** guarantee atomicity → not enough for `count++`.

```java
private volatile boolean running = true;
```

## `wait` / `notify`
```java
synchronized (lock) {
    while (!condition) lock.wait();   // release lock and wait
    // do work
}
// elsewhere, while holding the same lock:
lock.notifyAll();
```
- Always call inside `synchronized`.
- Use `while` (not `if`) to guard against spurious wakeups.

## Thread safety of `i++`
```java
AtomicInteger counter = new AtomicInteger();
counter.incrementAndGet();   // atomic
```

## Common Pitfalls
- Calling `run()` instead of `start()` (runs on the current thread).
- Assuming `volatile` makes compound operations atomic.
- Deadlock: two threads each hold a lock the other needs.
- `Thread.stop()`, `suspend()` are deprecated/dangerous.
- Forgetting to restore the interrupt flag.

## Revision Points
1. Create threads via `Runnable` (preferred) or `Thread`.
2. `synchronized` provides mutual exclusion + visibility.
3. `volatile` = visibility only.
4. Use `Atomic*` classes for atomic counters.
5. Guard `wait` with a `while` loop.

## Practice Exercises

1. **Basic — Runnable thread.** Create a `Thread` from a lambda printing `"worker"`, call `start()` then `join()`. Expected output: `worker` printed once before the main thread continues.
2. **Intermediate — Fix the lost update.** Make `Counter.increment()` `synchronized`, run 2 threads × 1000 increments, print the total. Expected: `count=2000`.
3. **Challenge — Producer/consumer.** Share a buffer guarded by a lock: producer adds `0..3`, consumer `wait()`s until non-empty and `notifyAll()`s after taking. Expected: consumer prints `got 0`, `got 1`, `got 2`, `got 3` then exits.
