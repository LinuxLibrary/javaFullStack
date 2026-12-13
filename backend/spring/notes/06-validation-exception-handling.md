# 06 - Validation & Global Exception Handling

## Overview
Robust APIs validate input and return consistent error responses. Spring
supports **Bean Validation** (Jakarta Validation) with annotations and **global
exception handling** via `@RestControllerAdvice`.

## Why it matters
- Never trust client input.
- Consistent error bodies simplify client handling.
- Centralized handling avoids repetitive try/catch in controllers.

## Diagram — Request validation flow
```mermaid
flowchart LR
    Req["Request body"] --> VC["@Valid on controller param"]
    VC -->|valid| Svc[Service]
    VC -->|invalid| Ex["MethodArgumentNotValidException"]
    Ex --> Advice["@RestControllerAdvice"]
    Svc -->|business error| BizEx["Custom exception"]
    BizEx --> Advice
    Advice -->|ErrorResponse JSON| Client
```

## Bean Validation annotations
| Annotation | Applies to |
|------------|-----------|
| `@NotNull` | Any |
| `@NotBlank` / `@NotEmpty` | String / Collection |
| `@Size(min,max)` | String/Collection |
| `@Min` / `@Max` | Numbers |
| `@Positive` / `@PositiveOrZero` | Numbers |
| `@Email` | String |
| `@Pattern(regexp=...)` | String |
| `@Past` / `@Future` | Dates |

```java
public record CreateUserRequest(
    @NotBlank @Size(max = 100) String name,
    @Email @NotBlank String email,
    @Min(18) int age,
    @Positive BigDecimal salary) {}
```

```java
@PostMapping
public ResponseEntity<UserResponse> create(
        @RequestBody @Valid CreateUserRequest req) {
    return ResponseEntity.status(201).body(service.create(req));
}
```

Add dependency: `spring-boot-starter-validation`.

## Custom validators
```java
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StrongPasswordValidator.class)
public @interface StrongPassword {
    String message() default "Password too weak";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class StrongPasswordValidator
        implements ConstraintValidator<StrongPassword, String> {
    public boolean isValid(String value, ConstraintValidatorContext ctx) {
        return value != null && value.length() >= 8
            && value.matches(".*[A-Z].*")
            && value.matches(".*\\d.*");
    }
}
```

## Global exception handler
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e ->
            errors.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("VALIDATION_FAILED", errors));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex) {
        return ResponseEntity.status(404)
            .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(500)
            .body(new ErrorResponse("INTERNAL_ERROR", "Unexpected error"));
    }
}
```

## Standard error response
```java
public record ErrorResponse(
    String code,
    Object message,
    Instant timestamp) {
    public ErrorResponse(String code, Object message) {
        this(code, message, Instant.now());
    }
}
```

### RFC 7807 Problem Details (optional)
```java
@ExceptionHandler(ResourceNotFoundException.class)
public ProblemDetail handle(ResourceNotFoundException ex) {
    ProblemDetail pd = ProblemDetail.forStatus(404);
    pd.setTitle("Resource not found");
    pd.setDetail(ex.getMessage());
    return pd;
}
```
Requires `spring.mvc.problemdetails.enabled=true`.

## Validation groups (create vs update)
```java
public interface OnCreate {}
public interface OnUpdate {}

public record UserRequest(
    @Null(groups = OnCreate.class)
    @NotNull(groups = OnUpdate.class)
    Long id,
    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    String name) {}

// controller
public void update(@Validated(OnUpdate.class) @RequestBody UserRequest r) {}
```

## Common Pitfalls
- Forgetting `@Valid` → annotations ignored.
- Returning raw exception stack traces to clients (information leak).
- Validating only in the UI.
- Catching `Exception` in controllers and hiding root causes.
- Inconsistent error formats across endpoints.

## Revision Points
1. Bean Validation annotations + `@Valid`.
2. `@RestControllerAdvice` centralizes error handling.
3. Return structured, consistent error responses.
4. Never leak stack traces/secrets.
5. Map exceptions to correct HTTP status codes.

## Practice Exercises

1. **Basic — Validate a request DTO.** Create `POST /api/users` with `CreateUserRequest(@NotBlank String name, @Email String email, @Min(18) int age)` and `@Valid`.
   ```bash
   curl -X POST localhost:8080/api/users -H 'Content-Type: application/json' \
     -d '{"name":"","email":"bad","age":15}'
   ```
   Expected output: `400 Bad Request` with field errors for `name`, `email`, and `age`.

2. **Intermediate — Global 404 handler.** Throw a custom `ResourceNotFoundException` when a user id is missing and handle it in `@RestControllerAdvice` to return a structured body. Expected: `404` with `{"code":"NOT_FOUND","message":"User 99 not found","timestamp":"..."}`.

3. **Challenge — Validation groups for create vs update.** Use `OnCreate`/`OnUpdate` groups on `UserRequest` (`id` null on create, required on update). Expose `POST /api/users` and `PUT /api/users/{id}` with `@Validated`. Expected: POST with an `id` fails validation; PUT without `id` fails; valid calls return `201`/`200`.
