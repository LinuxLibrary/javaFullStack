# 18 - Spring Batch & Application Events

## Overview
Beyond request/response web handling, Spring provides infrastructure for
**background processing**: **Spring Batch** for large, chunked data jobs
(ETL, imports, reports) and the **application event** mechanism for decoupled,
in-process communication. This note covers batch job structure, readers/
processors/writers, scheduling, error handling, and event-driven patterns.

## Why it matters
- Bulk data jobs (CSV import, nightly reports, sync) need restartability and
  error handling that simple loops can't provide.
- Events decouple modules without tight coupling or polling.
- Both are common in real production systems and interviews.

---

## Spring Batch concepts
```mermaid
flowchart LR
    Job["Job"] --> Step1["Step 1"]
    Job --> Step2["Step 2"]
    Step1 --> Reader["ItemReader"]
    Reader --> Processor["ItemProcessor"]
    Processor --> Writer["ItemWriter"]
    Writer --> DB[("Database / File")]
```

| Concept | Meaning |
|---------|---------|
| **Job** | overall batch process (one or more steps) |
| **Step** | a phase (chunk or tasklet) |
| **ItemReader** | reads items (rows, lines) |
| **ItemProcessor** | transforms/validates each item |
| **ItemWriter** | writes a chunk |
| **JobRepository** | stores execution metadata (restart/status) |
| **JobLauncher** | starts a job |

### Chunk-oriented processing
Items are read/processed one at a time, then written in **chunks** within a
transaction — enabling restart from the last committed chunk.
```mermaid
sequenceDiagram
    participant R as Reader
    participant P as Processor
    participant W as Writer
    participant Tx as Transaction
    R->>P: item
    P-->>P: transform
    Note over R,W: repeat until chunk size (e.g. 100)
    R->>W: list of 100 items
    W->>Tx: write + commit
```

---

## A batch job (Java config)
```java
@Configuration
@EnableBatchProcessing
public class UserImportJob {

    @Bean
    public Job importUsers(JobRepository repo, Step importStep) {
        return new JobBuilder("importUsers", repo)
            .start(importStep)
            .build();
    }

    @Bean
    public Step importStep(JobRepository repo,
                           PlatformTransactionManager tx,
                           ItemReader<User> reader,
                           ItemProcessor<User, User> processor,
                           ItemWriter<User> writer) {
        return new StepBuilder("importStep", repo)
            .<User, User>chunk(100, tx)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .faultTolerant()
            .skip(Exception.class).skipLimit(10)
            .build();
    }
}
```

### Readers / writers
```java
@Bean
public FlatFileItemReader<User> reader() {
    return new FlatFileItemReaderBuilder<User>()
        .name("userReader")
        .resource(new ClassPathResource("users.csv"))
        .delimited().delimiter(",")
        .names("name", "email")
        .targetType(User.class)
        .build();
}

@Bean
public JpaItemWriter<User> writer(EntityManagerFactory emf) {
    return new JpaItemWriterBuilder<User>().entityManagerFactory(emf).build();
}
```
- Readers: flat file, JDBC, JPA, Mongo, XML, JSON.
- Writers: JDBC, JPA, flat file, Kafka, etc.

### Processor (filter by returning null)
```java
@Bean
public ItemProcessor<User, User> processor() {
    return user -> {
        if (user.email() == null) return null; // skip this item
        return user.normalized();
    };
}
```

---

## Scheduling batch jobs
Reuse `@Scheduled` (see note 12) to launch, or trigger via `JobLauncher`:
```java
@Component
@RequiredArgsConstructor
public class JobScheduler {
    private final JobLauncher launcher;
    private final Job importUsers;

    @Scheduled(cron = "0 0 2 * * *")   // 2 AM daily
    public void run() throws Exception {
        launcher.run(importUsers,
            new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .toJobParameters());
    }
}
```
The unique `time` parameter ensures a fresh job instance each run.

---

## Restartability & error handling
- Batch persists execution state in `JobRepository` (typically the same DB).
- On failure, a job can **restart** from the last committed chunk.
- `faultTolerant().skip(...)`, `.retry(...)`, `.retryLimit(...)` handle bad
  records without failing the whole job.
- Listeners hook `beforeStep`, `afterChunk`, `onWriteError`, etc.

```mermaid
stateDiagram-v2
    [*] --> Started
    Started --> Completed: all chunks committed
    Started --> Failed: unhandled error
    Failed --> Restarted: rerun with same job params
    Restarted --> Completed
```

---

## Application events
Decouple producers from consumers within the same JVM.

### Define & publish
```java
public record OrderPlacedEvent(long orderId, String email) {}

@Component
@RequiredArgsConstructor
public class OrderService {
    private final ApplicationEventPublisher publisher;

    public void place(Order o) {
        // ... persist order
        publisher.publishEvent(new OrderPlacedEvent(o.id(), o.email()));
    }
}
```

### Listen
```java
@Component
public class OrderListeners {
    @EventListener
    public void sendConfirmation(OrderPlacedEvent e) {
        // send email, update analytics, etc.
    }

    @EventListener
    @Async
    public void updateAnalytics(OrderPlacedEvent e) {
        // runs on a separate thread
    }
}
```
- `@EventListener` methods are **synchronous by default** (run in the
  publisher's thread and transaction).
- `@Async` offloads to a thread pool (needs `@EnableAsync`).
- `@TransactionalEventListener` runs **after commit** — ideal for side effects
  that must not fire on rollback.

```mermaid
sequenceDiagram
    participant Svc as OrderService
    participant Bus as ApplicationEventPublisher
    participant L1 as EmailListener
    participant L2 as AsyncAnalytics
    Svc->>Bus: publishEvent(OrderPlaced)
    Bus->>L1: synchronous
    Bus-->>L2: @Async (separate thread)
```

### `@TransactionalEventListener`
```java
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void onCommitted(OrderPlacedEvent e) { /* safe side effects */ }
```
This prevents sending emails/events for transactions that eventually roll back.

### Ordering
```java
@EventListener
@Order(1)
public void first(...) {}

@EventListener
@Order(2)
public void second(...) {}
```

---

## Batch vs events vs scheduling
| Need | Tool |
|------|------|
| Periodic trigger | `@Scheduled` (note 12) |
| Large chunked data job with restart | **Spring Batch** |
| Decoupled in-process reaction | **Application events** |
| Cross-service messaging | Kafka/RabbitMQ (outbox pattern) |

---

## Common Pitfalls
- Running huge jobs without chunking/transactions → memory/time issues.
- Not making jobs **idempotent** or restartable (duplicate processing).
- Using synchronous listeners for slow work (blocks the publisher).
- Side effects before commit (fire on rollback) — use
  `@TransactionalEventListener`.
- Forgetting `@EnableAsync`/`@EnableBatchProcessing`.
- Non-unique job parameters → `JobInstanceAlreadyCompleteException`.
- Using in-process events as a substitute for durable cross-service messaging.

## Revision Points
1. Batch = Job → Steps → Reader/Processor/Writer, chunk-oriented.
2. Chunk processing gives transactional restartability.
3. `faultTolerant().skip/retry` handles bad records.
4. Events decouple modules; `@EventListener` is synchronous by default.
5. `@TransactionalEventListener` runs after commit for safe side effects.
6. `@Async` requires `@EnableAsync` and a configured executor.

## Practice Exercises

1. **Basic — Chunk import job.** Define a `Job` with one `Step` `chunk(100)` reading `users.csv`, processing rows (return `null` to skip missing emails), and writing via `JpaItemWriter`.
Expected output: valid rows persisted, skipped rows ignored, job status `COMPLETED`.

2. **Intermediate — Decoupled listener.** Publish `OrderPlacedEvent` from `OrderService` and add an `@Async @EventListener` email handler with `@EnableAsync`.
Expected: `place()` returns without waiting while the email handler runs on a separate thread.

3. **Challenge — After-commit side effect + restart.** Use `@TransactionalEventListener(AFTER_COMMIT)` for confirmation emails, add `faultTolerant().skip(Exception.class).skipLimit(10)`, and rerun a failed job with a unique `time` parameter.
Expected: no email on rollback, and the failed job restarts from the last committed chunk.
