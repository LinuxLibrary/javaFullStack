# 08 - JWT Authentication (Stateless API Security)

## Overview
JSON Web Tokens (JWT) are self-contained, signed tokens carrying claims. They
enable **stateless** authentication: the server validates a token instead of
storing a session. Common in SPAs, mobile apps, and microservices.

## Why it matters
- Scales horizontally (no shared session store).
- Works across services (microservices).
- Decouples auth from a single server.

## Diagram — JWT auth flow
```mermaid
sequenceDiagram
    participant U as User
    participant API as Auth API
    participant Resource as Resource API
    U->>API: POST /login (email, password)
    API->>API: verify credentials
    API-->>U: JWT (signed)
    U->>Resource: GET /api/orders (Authorization: Bearer <jwt>)
    Resource->>Resource: verify signature + expiry
    Resource-->>U: protected data
```

## JWT structure
```mermaid
flowchart LR
    Header["Header<br/>{alg, typ}"] --> Dot1["."]
    Dot1 --> Payload["Payload<br/>{sub, roles, exp}"]
    Payload --> Dot2["."]
    Dot2 --> Signature["Signature<br/>HMAC/RSA over header+payload"]
```
- Three Base64URL parts separated by dots.
- **Signed**, not encrypted — do not put secrets in the payload.

```json
{
  "sub": "arjun@example.com",
  "roles": ["ROLE_USER"],
  "iat": 1765500000,
  "exp": 1765503600,
  "iss": "shop-auth"
}
```

## Dependencies
```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
```

## Token service
```java
@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    public String generate(UserDetails user) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(user.getUsername())
            .claim("roles", user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority).toList())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(expirationMs)))
            .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
            .compact();
    }

    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    public boolean isValid(String token, UserDetails user) {
        Claims c = parse(token);
        return c.getSubject().equals(user.getUsername())
            && c.getExpiration().after(new Date());
    }

    private Claims parse(String token) {
        return Jwts.parser()
            .verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
```

## Authentication filter
```java
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final UserDetailsService users;

    public JwtAuthFilter(JwtService jwt, UserDetailsService users) {
        this.jwt = jwt;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
            HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }
        String token = header.substring(7);
        String username = jwt.extractUsername(token);

        if (username != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails user = users.loadUserByUsername(username);
            if (jwt.isValid(token, user)) {
                var auth = new UsernamePasswordAuthenticationToken(
                        user, null, user.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource()
                        .buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        chain.doFilter(req, res);
    }
}
```

## Security config for JWT
```java
http
    .csrf(csrf -> csrf.disable())
    .sessionManagement(s -> s.sessionCreationPolicy(
            SessionCreationPolicy.STATELESS))
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/auth/**").permitAll()
        .anyRequest().authenticated())
    .addFilterBefore(jwtAuthFilter,
            UsernamePasswordAuthenticationFilter.class);
```

## Login endpoint
```java
@PostMapping("/api/auth/login")
public AuthResponse login(@RequestBody @Valid LoginRequest req) {
    Authentication auth = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            req.email(), req.password()));
    String token = jwt.generate((UserDetails) auth.getPrincipal());
    return new AuthResponse(token, "Bearer");
}
```

## Refresh tokens
```mermaid
flowchart LR
    Access["Access token (short, ~15 min)"] --> API
    Refresh["Refresh token (long, ~7 days)"] -->|POST /refresh| New["New access token"]
```
- Store refresh tokens securely (HttpOnly cookie or secure storage).
- Rotate/revoke refresh tokens.

## Best practices
- Short access-token lifetimes.
- Strong HMAC secret or RSA key pair (asymmetric for microservices).
- Always HTTPS.
- Validate `exp`, `iss`, `aud`, `nbf`.
- Never store JWT in `localStorage` for high-security apps (XSS) — prefer
  HttpOnly cookies with CSRF protection.
- Support revocation for logout (denylist / short expiry).

## Common Pitfalls
- Committing the secret key.
- Putting sensitive data in the payload (it is readable).
- No expiry → tokens valid forever.
- Not validating signature (accepting `alg: none`).
- Confusing authentication (401) with authorization (403).

## Revision Points
1. JWT = header.payload.signature, signed not encrypted.
2. Stateless auth: server validates token per request.
3. `OncePerRequestFilter` extracts and validates the bearer token.
4. Set `SessionCreationPolicy.STATELESS`.
5. Keep tokens short-lived; protect secrets.

## Practice Exercises

1. **Basic — Generate and parse.** Use `JwtService.generate(user)` then `extractUsername(token)`. Expected output: `arjun@example.com`.
2. **Intermediate — Expiry rejection.** Generate a token with `expiration-ms = 1`, sleep briefly, and assert `isValid(token, user)` is `false` (or that `ExpiredJwtException` is thrown). Expected: the expired token is rejected.
3. **Challenge — Stateless security.** Configure `/api/auth/**` as `permitAll()` and everything else authenticated, register `JwtAuthFilter`, then call a protected endpoint without and with `Authorization: Bearer <token>`. Expected: `401` then `200`.
