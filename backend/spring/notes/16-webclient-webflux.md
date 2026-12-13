# 16 - WebClient & Reactive Programming (WebFlux)

## Overview
Spring offers two HTTP client styles: the classic blocking **`RestTemplate`**
(maintenance mode) and the modern **`WebClient`** (non-blocking, reactive). On
the server side, **Spring WebFlux** builds reactive web apps on
**Project Reactor** (`Mono`/`Flux`). This note covers when to use each, how
`WebClient` works, and the core reactive concepts.

## Why it matters
- `WebClient` is the recommended client for new code (sync or async).
- Reactive apps handle high concurrency with few threads.
- Understanding `Mono`/`Flux` is essential for reactive microservices and
  streaming.

---

## Blocking vs reactive
```mermaid
flowchart TD
    Req["Incoming requests"] --> Blocking["Servlet stack (MVC)<br/>thread per request"]
    Req --> Reactive["Reactive stack (WebFlux)<br/>event loop, few threads"]
    Blocking --> Pool["Thread pool bound concurrency"]
    Reactive --> Loop["Non-blocking I/O, scale on latency"]
```

| Aspect | Spring MVC | Spring WebFlux |
|--------|-----------|----------------|
| Model | blocking, thread-per-request | non-blocking, event loop |
| Types | `T` | `Mono<T>` / `Flux<T>` |
| Runtime | servlet (Tomcat) | Netty (default) |
| Best for | CRUD, CPU-bound, familiar code | high concurrency, streaming, IO-bound |
| Complexity | lower | higher (reactive discipline) |

> Don't adopt WebFlux just for "performance" — it shines for high-concurrency,
> IO-bound, streaming workloads. Blocking is fine for most CRUD apps.

---

## `Mono` and `Flux`
Project Reactor's two publishers:
- **`Mono<T>`** — 0 or 1 element.
- **`Flux<T>`** — 0..N elements (possibly infinite).

```java
Mono<String> one = Mono.just("hello");
Flux<Integer> many = Flux.range(1, 5);

many.filter(i -> i % 2 == 0)
    .map(i -> i * 10)
    .subscribe(System.out::println);   // 20, 40
```
Nothing happens until **subscribed** (lazy). Operators build a pipeline.

```mermaid
flowchart LR
    Source["Flux.range(1,5)"] --> Filter["filter(even)"] --> Map["map(x10)"] --> Subscribe["subscribe"]
```

### Common operators
| Operator | Purpose |
|----------|---------|
| `map` | transform each element |
| `flatMap` | async transform → flatten |
| `filter` | keep matching |
| `zip` | combine two sources |
| `merge`/`concat` | combine streams |
| `collectList` | Flux → Mono<List> |
| `onErrorResume` | fallback on error |
| `timeout` | fail if too slow |
| `retry` | resubscribe on error |
| `block` | (avoid in reactive code) |

---

## `WebClient` — setup
```java
@Bean
WebClient webClient(WebClient.Builder builder) {
    return builder
        .baseUrl("https://api.example.com")
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .build();
}
```
Reuse a single `WebClient` (it's thread-safe and reuses connections).

### GET (reactive)
```java
Mono<User> user = webClient.get()
    .uri("/users/{id}", 42)
    .retrieve()
    .onStatus(HttpStatusCode::is4xxClientError,
        res -> Mono.error(new NotFoundException("user")))
    .bodyToMono(User.class);
```

### GET (blocking, still using WebClient)
```java
User user = webClient.get()
    .uri("/users/{id}", 42)
    .retrieve()
    .bodyToMono(User.class)
    .block();   // OK in MVC apps, NOT in reactive event-loop code
```

### POST
```java
Mono<User> created = webClient.post()
    .uri("/users")
    .bodyValue(new CreateUser("Alice"))
    .retrieve()
    .bodyToMono(User.class);
```

### Flux (streaming lists / SSE)
```java
Flux<User> users = webClient.get()
    .uri("/users")
    .retrieve()
    .bodyToFlux(User.class);
```

```mermaid
sequenceDiagram
    participant Svc
    participant WC as WebClient
    participant API
    Svc->>WC: get().uri(...).retrieve()
    WC->>API: HTTP request (non-blocking)
    API-->>WC: response body
    WC-->>Svc: Mono<User> / Flux<User>
    Svc->>Svc: subscribe / block / return
```

---

## Error handling
```java
webClient.get().uri("/x")
    .retrieve()
    .onStatus(HttpStatusCode::is5xxServerError,
        res -> Mono.error(new UpstreamException(res.statusCode())))
    .bodyToMono(Data.class)
    .timeout(Duration.ofSeconds(3))
    .retryWhen(Retry.backoff(3, Duration.ofMillis(200)))
    .onErrorResume(e -> Mono.just(Data.fallback()));
```

---

## WebFlux controllers
```java
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    @GetMapping("/{id}")
    public Mono<User> get(@PathVariable long id) {
        return service.findById(id);
    }

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<User> stream() {
        return service.streamAll();
    }
}
```
- Controllers return `Mono`/`Flux`; the framework subscribes.
- `TEXT_EVENT_STREAM` streams via Server-Sent Events (SSE).
- Reactive repositories: Spring Data **R2DBC** (relational) or MongoDB reactive.

---

## The cardinal rule: never block the event loop
```java
// BAD in reactive code — blocks a Netty event-loop thread
Mono.fromCallable(() -> jdbcCall()).subscribeOn(Schedulers.boundedElastic());

// GOOD — offload blocking work to a bounded elastic scheduler
Mono.fromCallable(() -> jdbcCall())
    .subscribeOn(Schedulers.boundedElastic());
```
- Blocking calls (`JDBC`, `Thread.sleep`, `.block()`) on the event loop kill
  scalability.
- Use `subscribeOn(Schedulers.boundedElastic())` for unavoidable blocking.

---

## When to choose what
```mermaid
flowchart TD
    Start{"New service?"} --> Q1{"High concurrency /<br/>IO-bound / streaming?"}
    Q1 -->|yes| Flux["WebFlux + WebClient"]
    Q1 -->|no| Q2{"Team knows reactive?"}
    Q2 -->|yes| Flux
    Q2 -->|no| MVC["Spring MVC + WebClient (sync)"]
```
- **WebClient is safe to use in both** stacks — it's the recommended client,
  blocking or not.
- Keep blocking MVC if your workload is CRUD/CPU-bound and the team prefers
  simplicity.

---

## Common Pitfalls
- Calling `.block()` inside an event-loop thread (deadlock/throughput collapse).
- Using blocking JDBC in WebFlux without `boundedElastic`.
- Creating a new `WebClient` per request (loses pooling).
- Forgetting nothing runs without `subscribe` (or returning the publisher).
- Swallowing errors in reactive chains (`onErrorResume` returning empty).
- Adopting reactive everywhere without need (complexity cost).

## Revision Points
1. `WebClient` is the modern HTTP client; reuse one instance.
2. `Mono` = 0..1, `Flux` = 0..N; pipelines are lazy until subscribed.
3. WebFlux scales on latency via non-blocking I/O; MVC is thread-per-request.
4. Never block the event loop — offload to `boundedElastic`.
5. WebClient works in both MVC and WebFlux apps.
6. Choose reactive for high-concurrency/streaming, not by default.

## Practice Exercises

1. **Basic — WebClient GET.** Build one reusable `WebClient` with `baseUrl` and fetch `GET /users/42` into a `Mono<User>`.
Expected output: subscribing (or `.block()` in MVC) yields the `User` with id 42.

2. **Intermediate — Resilient Flux fetch.** Fetch `GET /users` as `Flux<User>`, add `.timeout(Duration.ofSeconds(3))`, `retryWhen(Retry.backoff(3, ...))`, and `onErrorResume` returning a fallback list.
Expected: transient errors are retried, then a fallback list is emitted.

3. **Challenge — SSE streaming controller.** Create a WebFlux `@GetMapping(produces = TEXT_EVENT_STREAM_VALUE)` returning `Flux<User>`, and offload a blocking JDBC call via `Schedulers.boundedElastic()`.
Expected: `curl` receives events incrementally without blocking the Netty event loop.
