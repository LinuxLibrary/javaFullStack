# 07 - Spring Security (Authentication & Authorization)

## Overview
Spring Security provides authentication (who are you?) and authorization (what
can you do?). It is built as a chain of servlet **filters** and integrates with
Spring Boot through sensible defaults.

## Why it matters
- Security is non-negotiable in production APIs.
- Understanding the filter chain clarifies why endpoints are protected.
- JWT/stateless auth is standard for SPAs and mobile clients.

## Diagram — Security filter chain
```mermaid
flowchart LR
    Req[Request] --> F1[SecurityContextPersistenceFilter]
    F1 --> F2[UsernamePasswordAuthenticationFilter / JWT filter]
    F2 --> F3[AuthorizationFilter]
    F3 -->|authorized| C[Controller]
    F3 -->|denied| E[401 / 403]
```

## Core concepts
| Concept | Meaning |
|---------|---------|
| `Authentication` | Who the user is + authorities |
| `SecurityContext` | Holds the current authentication |
| `GrantedAuthority` | A permission/role (`ROLE_ADMIN`) |
| `UserDetails` | User info loaded by Spring Security |
| `UserDetailsService` | Loads users by username |
| `PasswordEncoder` | Hashes/verifies passwords |
| `SecurityFilterChain` | The filter pipeline |

## Diagram — Authentication flow
```mermaid
sequenceDiagram
    participant C as Client
    participant F as FilterChain
    participant U as UserDetailsService
    participant E as PasswordEncoder
    C->>F: credentials / token
    F->>U: loadUserByUsername
    U-->>F: UserDetails
    F->>E: matches(raw, encoded)
    E-->>F: true/false
    F-->>C: authenticated session/token
```

## Dependencies
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

## Defaults when added
- All endpoints require authentication.
- A generated user with a random password is printed at startup.
- Form login + basic auth enabled.

## Basic configuration
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

## UserDetailsService
```java
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository users;

    public AppUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        AppUser u = users.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException(email));
        return User.builder()
            .username(u.getEmail())
            .password(u.getPasswordHash())
            .roles(u.getRole().name())
            .build();
    }
}
```

## Password storage
```java
@Bean
public PasswordEncoder encoder() {
    return new BCryptPasswordEncoder();
}
```
- Never store plaintext.
- BCrypt/Argon2 are salted and slow by design.
- Verify with `encoder.matches(raw, encoded)`.

## Roles vs authorities
- Roles are authorities prefixed with `ROLE_`.
- `hasRole("ADMIN")` checks `ROLE_ADMIN`.
- `hasAuthority("READ_PRIVILEGE")` checks exact string.

```java
.requestMatchers("/admin/**").hasRole("ADMIN")
.requestMatchers(HttpMethod.DELETE, "/api/**").hasAuthority("DELETE")
```

## Method-level security
```java
@EnableMethodSecurity
@Configuration
public class MethodSecurityConfig {}

@PreAuthorize("hasRole('ADMIN')")
public void deleteUser(Long id) {}

@PreAuthorize("#userId == authentication.name or hasRole('ADMIN')")
public User get(String userId) {}

@PostAuthorize("returnObject.owner == authentication.name")
public Document load(Long id) {}
```

## CSRF
- Enabled by default for session-based apps.
- Disable for stateless JWT APIs (no session cookie).
- For browser apps, include the CSRF token in forms/headers.

## CORS + Security
```java
http.cors(Customizer.withDefaults());
```
With a `CorsConfigurationSource` bean; CORS must be handled before security
authorization.

## Common Pitfalls
- Disabling CSRF on cookie-based apps → CSRF vulnerability.
- Storing passwords in plaintext.
- Using `permitAll()` on admin paths by mistake.
- Not matching the order of authorization rules (first match wins).
- Returning 401 vs 403 incorrectly.

## Revision Points
1. Security = authentication + authorization via a filter chain.
2. Configure with `SecurityFilterChain`.
3. `UserDetailsService` loads users; `PasswordEncoder` hashes passwords.
4. Use `hasRole`/`hasAuthority` and method security.
5. Roles are `ROLE_`-prefixed authorities.

## Practice Exercises

1. **Basic — Secure an endpoint.** Add `spring-boot-starter-security` and configure a `SecurityFilterChain` where `GET /public/hello` is `permitAll()` and `GET /api/hello` requires authentication.
   ```bash
   curl -i http://localhost:8080/api/hello
   ```
   Expected output: `401 Unauthorized` without credentials; `200` after basic auth login.

2. **Intermediate — Role-based access.** Configure `/api/admin/**` to require `ROLE_ADMIN` and `/api/user/**` to require any authenticated user. Create an in-memory admin (`admin`/password, role ADMIN). Expected: admin can `GET /api/admin/stats` (`200`); a normal USER gets `403 Forbidden`.

3. **Challenge — DB-backed UserDetailsService.** Implement `UserDetailsService` loading users from JPA by email, store BCrypt-hashed passwords, and protect `DELETE /api/users/{id}` with `@PreAuthorize("hasRole('ADMIN')")`. Expected: correct credentials authenticate; only ADMIN can delete, others receive `403`.
