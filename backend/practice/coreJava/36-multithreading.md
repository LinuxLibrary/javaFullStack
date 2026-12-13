# 36 - Multithreading — Practice

Source: [36 - Multithreading](../../coreJava/notes/36-multithreading.md)

## Practice Exercises

1. **Basic — Runnable thread.** Create a `Thread` from a lambda printing `"worker"`, call `start()` then `join()`. Expected output: `worker` printed once before the main thread continues.
2. **Intermediate — Fix the lost update.** Make `Counter.increment()` `synchronized`, run 2 threads × 1000 increments, print the total. Expected: `count=2000`.
3. **Challenge — Producer/consumer.** Share a buffer guarded by a lock: producer adds `0..3`, consumer `wait()`s until non-empty and `notifyAll()`s after taking. Expected: consumer prints `got 0`, `got 1`, `got 2`, `got 3` then exits.
