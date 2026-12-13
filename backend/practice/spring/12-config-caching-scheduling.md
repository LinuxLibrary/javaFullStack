# 12 - Configuration, Profiles, Caching & Scheduling — Practice

Source: [12 - Configuration, Profiles, Caching & Scheduling](../../spring/notes/12-config-caching-scheduling.md)

## Practice Exercises

1. **Basic — Cache a lookup.** Add `@Cacheable(value="products", key="#id")` to `ProductService.findById` and enable SQL logging. Call `findById(1L)` twice.
Expected output: the `SELECT` runs only once; the second call is served from cache.

2. **Intermediate — Invalidate on writes.** Add `@CachePut(key="#result.id")` to `update` and `@CacheEvict(key="#id")` to `delete`. Update product 1, then look it up.
Expected: the cache reflects the new name, and the entry is removed on delete.

3. **Challenge — Profile-specific nightly job.** Bind `app.report.cron` via `@ConfigurationProperties`, schedule `@Scheduled(cron="${app.report.cron}")`, and guard a bean with `@Profile("prod")`. Run with `--spring.profiles.active=prod`.
Expected: the job runs only in prod and honors the configured cron.
