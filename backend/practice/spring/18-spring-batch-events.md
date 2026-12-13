# 18 - Spring Batch & Application Events — Practice

Source: [18 - Spring Batch & Application Events](../../spring/notes/18-spring-batch-events.md)

## Practice Exercises

1. **Basic — Chunk import job.** Define a `Job` with one `Step` `chunk(100)` reading `users.csv`, processing rows (return `null` to skip missing emails), and writing via `JpaItemWriter`.
Expected output: valid rows persisted, skipped rows ignored, job status `COMPLETED`.

2. **Intermediate — Decoupled listener.** Publish `OrderPlacedEvent` from `OrderService` and add an `@Async @EventListener` email handler with `@EnableAsync`.
Expected: `place()` returns without waiting while the email handler runs on a separate thread.

3. **Challenge — After-commit side effect + restart.** Use `@TransactionalEventListener(AFTER_COMMIT)` for confirmation emails, add `faultTolerant().skip(Exception.class).skipLimit(10)`, and rerun a failed job with a unique `time` parameter.
Expected: no email on rollback, and the failed job restarts from the last committed chunk.
