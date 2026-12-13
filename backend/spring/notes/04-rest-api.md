# 04 - Building REST APIs with Spring Boot

## Overview
Spring MVC's `@RestController` builds RESTful HTTP APIs. Controllers map
requests to methods, bind parameters, and serialize responses (usually JSON via
Jackson). REST uses HTTP verbs and status codes to model resources.

## Why it matters
- REST APIs power web/mobile frontends and microservices.
- Correct status codes, validation, and error handling are expected in
  production.
- Spring Boot makes REST endpoints concise.

## Diagram — REST architecture
```mermaid
flowchart LR
    Client["Client (React/mobile)"] -->|HTTP JSON| Controller
    Controller --> Service --> Repository --> DB[(DB)]
    Repository --> Service --> Controller -->|JSON + status| Client
```

## First controller
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;
    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<Product> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Product one(@PathVariable Long id) {
        return service.findById(id);
    }
}
```

## Key annotations
| Annotation | Purpose |
|------------|---------|
| `@RestController` | Controller + `@ResponseBody` |
| `@RequestMapping` | Base path/method |
| `@GetMapping`/`@PostMapping`/`@PutMapping`/`@DeleteMapping`/`@PatchMapping` | Verb shortcuts |
| `@PathVariable` | URL template variable |
| `@RequestParam` | Query/form parameter |
| `@RequestBody` | JSON → object |
| `@ResponseStatus` | Set status code |
| `@CrossOrigin` | CORS |

## CRUD example
```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public Product create(@RequestBody @Valid ProductRequest req) {
    return service.create(req);
}

@PutMapping("/{id}")
public Product update(@PathVariable Long id,
                      @RequestBody @Valid ProductRequest req) {
    return service.update(id, req);
}

@DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void delete(@PathVariable Long id) {
    service.delete(id);
}
```

## HTTP status codes
| Code | Meaning | Use |
|------|---------|-----|
| 200 OK | Success | GET/PUT |
| 201 Created | Resource created | POST |
| 204 No Content | Success, no body | DELETE |
| 400 Bad Request | Invalid input | Validation |
| 401 Unauthorized | Not authenticated | Missing/invalid token |
| 403 Forbidden | Authenticated but not allowed | Role check |
| 404 Not Found | Missing resource | GET/PUT/DELETE |
| 409 Conflict | State conflict | Duplicate |
| 500 Internal Server Error | Unexpected | Bug |

## `ResponseEntity`
```java
@GetMapping("/{id}")
public ResponseEntity<Product> one(@PathVariable Long id) {
    return service.findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
}
```

## DTOs (never expose entities)
```java
public record ProductRequest(
    @NotBlank String name,
    @Positive BigDecimal price) {}

public record ProductResponse(Long id, String name, BigDecimal price) {}
```
- Decouple API contract from persistence.
- Prevent mass-assignment and leaking internal fields.

## Pagination & sorting
```java
@GetMapping
public Page<Product> page(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "id") String sort) {
    return service.findAll(PageRequest.of(page, size, Sort.by(sort)));
}
```

## Content negotiation & JSON
- Jackson serializes objects to JSON by default.
- Customize with `@JsonProperty`, `@JsonIgnore`, `@JsonInclude`.
```java
public record UserDto(
    @JsonProperty("user_name") String name,
    @JsonIgnore String password) {}
```

## CORS
```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:3000")
            .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}
```

## REST design guidelines
- Use nouns, not verbs: `/products`, not `/getProducts`.
- Use plural resources and hierarchy: `/customers/1/orders`.
- Use HTTP verbs semantically (GET safe, PUT/PATCH idempotent).
- Version APIs: `/api/v1/...`.
- Return proper status codes and consistent error bodies.
- Stateless requests (auth via tokens).

## Common Pitfalls
- Returning entities directly (leaks + lazy-loading errors).
- Using GET for state-changing operations.
- Inconsistent error responses.
- Ignoring idempotency of PUT/DELETE.
- Missing pagination on large lists.

## Revision Points
1. `@RestController` + `@*Mapping` build endpoints.
2. Bind with `@PathVariable`, `@RequestParam`, `@RequestBody`.
3. Return proper status codes via `ResponseEntity`.
4. Use DTOs and validation.
5. Design resources as nouns with clear hierarchy.

## Practice Exercises

1. **Basic — Create a GET endpoint.** Build `GET /api/books/{id}` that returns a `BookResponse(id, title)` for an in-memory book (`id=1`, title `"Dune"`).
   ```http
   GET /api/books/1
   ```
   Expected output: `200 OK` with `{"id":1,"title":"Dune"}`.

2. **Intermediate — POST with validation and 201.** Add `POST /api/books` accepting `BookRequest(@NotBlank String title, @Positive BigDecimal price)`. Return `201 Created` with the saved DTO.
   ```bash
   curl -X POST localhost:8080/api/books -H 'Content-Type: application/json' \
     -d '{"title":"Dune","price":499.0}'
   ```
   Expected: `201` with the created book; a blank title returns `400 Bad Request`.

3. **Challenge — Paginated resource API.** Implement `GET /api/books?page=0&size=2&sort=title` returning a `Page<BookResponse>` from a service. Also support `DELETE /api/books/{id}` returning `204 No Content`. Expected: page metadata (`totalElements`, `content` size 2) and `204` on delete.
