# 16 - WebClient & Reactive Programming (WebFlux) — Practice

Source: [16 - WebClient & Reactive Programming (WebFlux)](../../spring/notes/16-webclient-webflux.md)

## Practice Exercises

1. **Basic — WebClient GET.** Build one reusable `WebClient` with `baseUrl` and fetch `GET /users/42` into a `Mono<User>`.
Expected output: subscribing (or `.block()` in MVC) yields the `User` with id 42.

2. **Intermediate — Resilient Flux fetch.** Fetch `GET /users` as `Flux<User>`, add `.timeout(Duration.ofSeconds(3))`, `retryWhen(Retry.backoff(3, ...))`, and `onErrorResume` returning a fallback list.
Expected: transient errors are retried, then a fallback list is emitted.

3. **Challenge — SSE streaming controller.** Create a WebFlux `@GetMapping(produces = TEXT_EVENT_STREAM_VALUE)` returning `Flux<User>`, and offload a blocking JDBC call via `Schedulers.boundedElastic()`.
Expected: `curl` receives events incrementally without blocking the Netty event loop.
