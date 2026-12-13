# 12 - Configuration, Profiles, Caching & Scheduling

## Overview
Production apps need environment-specific configuration, caching for
performance, and scheduled background jobs. Spring Boot provides profiles,
`@ConfigurationProperties`, caching abstractions, and `@Scheduled`.

## Profiles
Profiles activate different bean sets and property files per environment.

```yaml
# application.yml (common)
spring:
  application:
    name: shop
---
# application-dev.yml
spring:
  datasource:
    url: jdbc:h2:mem:dev
  jpa:
    show-sql: true
---
# application-prod.yml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
```

```bash
java -jar app.jar --spring.profiles.active=prod
# or
SPRING_PROFILES_ACTIVE=prod java -jar app.jar
```

```java
@Profile("dev")
@Configuration
public class DevDataSeeder { /* seed data */ }
```

## `@ConfigurationProperties`
```java
@ConfigurationProperties(prefix = "app.payment")
public record PaymentProperties(
    String provider,
    String apiKey,
    int timeoutSeconds) {}
```
```yaml
app:
  payment:
    provider: stripe
    api-key: ${STRIPE_KEY}
    timeout-seconds: 30
```
- Type-safe, validated with `@Validated` + JSR-303.
- Prefer over scattered `@Value`.

## Secrets management
- Never commit secrets.
- Use env vars, Vault, AWS Secrets Manager, Kubernetes Secrets.
- Reference via `${SECRET_NAME}` placeholders.

## Caching
```java
@EnableCaching
@Configuration
public class CacheConfig {
    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("products");
    }
}
```

```java
@Service
public class ProductService {

    @Cacheable(value = "products", key = "#id")
    public Product findById(Long id) { return repo.findById(id).orElseThrow(); }

    @CachePut(value = "products", key = "#result.id")
    public Product update(Product p) { return repo.save(p); }

    @CacheEvict(value = "products", key = "#id")
    public void delete(Long id) { repo.deleteById(id); }
}
```

### Cache abstraction flow
```mermaid
flowchart LR
    Call["findById(1)"] --> Check{"key in cache?"}
    Check -->|yes| Return["return cached"]
    Check -->|no| DB["query DB"] --> Store["put in cache"] --> Return
```

### Caching backends
| Backend | Use |
|---------|-----|
| `ConcurrentMapCacheManager` | Simple/local |
| Caffeine | High-performance local |
| Redis | Distributed/shared |
| Hazelcast | Distributed in-memory |

## Scheduling
```java
@EnableScheduling
@Configuration
public class SchedulingConfig {}
```

```java
@Component
public class ReportJob {

    @Scheduled(fixedDelay = 60_000)          // 60s after completion
    public void generate() { }

    @Scheduled(cron = "0 0 2 * * *")         // daily at 02:00
    public void nightly() { }

    @Scheduled(fixedRate = 30_000)           // every 30s
    public void heartbeat() { }
}
```

### Cron format
```
 ┌ minute (0-59)
 │ ┌ hour (0-23)
 │ │ ┌ day of month (1-31)
 │ │ │ ┌ month (1-12)
 │ │ │ │ ┌ day of week (0-6, SUN-SAT)
 * * * * *
```

## `@Async`
```java
@EnableAsync
@Configuration
public class AsyncConfig {
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor e = new ThreadPoolTaskExecutor();
        e.setCorePoolSize(4);
        e.setMaxPoolSize(8);
        e.setQueueCapacity(100);
        return e;
    }
}

@Async
public CompletableFuture<String> sendEmail(String to) { /* ... */ }
```

## Common Pitfalls
- Putting secrets in `application.yml`.
- `@Cacheable` self-invocation (proxy bypass).
- Unbounded caches → memory leaks (configure TTL/size).
- `@Scheduled` running in a single thread (long jobs block others).
- Assuming `@Async` works without `@EnableAsync`.

## Revision Points
1. Profiles separate environment config.
2. `@ConfigurationProperties` = type-safe config.
3. `@Cacheable`/`@CachePut`/`@CacheEvict` manage caches.
4. `@Scheduled` + cron for jobs.
5. Never commit secrets.

## Practice Exercises

1. **Basic — Cache a lookup.** Add `@Cacheable(value="products", key="#id")` to `ProductService.findById` and enable SQL logging. Call `findById(1L)` twice.
Expected output: the `SELECT` runs only once; the second call is served from cache.

2. **Intermediate — Invalidate on writes.** Add `@CachePut(key="#result.id")` to `update` and `@CacheEvict(key="#id")` to `delete`. Update product 1, then look it up.
Expected: the cache reflects the new name, and the entry is removed on delete.

3. **Challenge — Profile-specific nightly job.** Bind `app.report.cron` via `@ConfigurationProperties`, schedule `@Scheduled(cron="${app.report.cron}")`, and guard a bean with `@Profile("prod")`. Run with `--spring.profiles.active=prod`.
Expected: the job runs only in prod and honors the configured cron.
