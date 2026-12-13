# 06 - Validation & Global Exception Handling — Practice

Source: [06 - Validation & Global Exception Handling](../../spring/notes/06-validation-exception-handling.md)

## Practice Exercises

1. **Basic — Validate a request DTO.** Create `POST /api/users` with `CreateUserRequest(@NotBlank String name, @Email String email, @Min(18) int age)` and `@Valid`.
   ```bash
   curl -X POST localhost:8080/api/users -H 'Content-Type: application/json' \
     -d '{"name":"","email":"bad","age":15}'
   ```
   Expected output: `400 Bad Request` with field errors for `name`, `email`, and `age`.

2. **Intermediate — Global 404 handler.** Throw a custom `ResourceNotFoundException` when a user id is missing and handle it in `@RestControllerAdvice` to return a structured body. Expected: `404` with `{"code":"NOT_FOUND","message":"User 99 not found","timestamp":"..."}`.

3. **Challenge — Validation groups for create vs update.** Use `OnCreate`/`OnUpdate` groups on `UserRequest` (`id` null on create, required on update). Expose `POST /api/users` and `PUT /api/users/{id}` with `@Validated`. Expected: POST with an `id` fails validation; PUT without `id` fails; valid calls return `201`/`200`.
