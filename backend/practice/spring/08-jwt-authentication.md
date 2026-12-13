# 08 - JWT Authentication (Stateless API Security) — Practice

Source: [08 - JWT Authentication (Stateless API Security)](../../spring/notes/08-jwt-authentication.md)

## Practice Exercises

1. **Basic — Generate and parse.** Use `JwtService.generate(user)` then `extractUsername(token)`. Expected output: `arjun@example.com`.
2. **Intermediate — Expiry rejection.** Generate a token with `expiration-ms = 1`, sleep briefly, and assert `isValid(token, user)` is `false` (or that `ExpiredJwtException` is thrown). Expected: the expired token is rejected.
3. **Challenge — Stateless security.** Configure `/api/auth/**` as `permitAll()` and everything else authenticated, register `JwtAuthFilter`, then call a protected endpoint without and with `Authorization: Bearer <token>`. Expected: `401` then `200`.
