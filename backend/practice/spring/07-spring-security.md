# 07 - Spring Security (Authentication & Authorization) — Practice

Source: [07 - Spring Security (Authentication & Authorization)](../../spring/notes/07-spring-security.md)

## Practice Exercises

1. **Basic — Secure an endpoint.** Add `spring-boot-starter-security` and configure a `SecurityFilterChain` where `GET /public/hello` is `permitAll()` and `GET /api/hello` requires authentication.
   ```bash
   curl -i http://localhost:8080/api/hello
   ```
   Expected output: `401 Unauthorized` without credentials; `200` after basic auth login.

2. **Intermediate — Role-based access.** Configure `/api/admin/**` to require `ROLE_ADMIN` and `/api/user/**` to require any authenticated user. Create an in-memory admin (`admin`/password, role ADMIN). Expected: admin can `GET /api/admin/stats` (`200`); a normal USER gets `403 Forbidden`.

3. **Challenge — DB-backed UserDetailsService.** Implement `UserDetailsService` loading users from JPA by email, store BCrypt-hashed passwords, and protect `DELETE /api/users/{id}` with `@PreAuthorize("hasRole('ADMIN')")`. Expected: correct credentials authenticate; only ADMIN can delete, others receive `403`.
