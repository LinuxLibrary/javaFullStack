# 03 - Filters, Listeners & Web Security Basics

## Overview
**Filters** intercept requests/responses around servlets (logging, auth,
compression, CORS). **Listeners** react to application/session lifecycle
events. Together they implement cross-cutting concerns without touching
business code.

## Why it matters
- Authentication, authorization, logging, and encoding are cross-cutting.
- Filters keep controllers clean.
- Listeners initialize resources and clean up on shutdown.

## Diagram — Filter chain
```mermaid
flowchart LR
    Req[Request] --> F1[EncodingFilter] --> F2[AuthFilter] --> F3[LoggingFilter] --> S[Servlet]
    S --> F3 --> F2 --> F1 --> Res[Response]
```

## Filter example
```java
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if (request.getSession(false) == null
                || request.getSession().getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;                       // stop the chain
        }
        chain.doFilter(req, res);         // continue
    }
}
```

## Common filters
| Filter | Purpose |
|--------|---------|
| Encoding filter | Force UTF-8 request/response |
| Auth filter | Check login/session |
| Authorization filter | Role checks |
| Logging filter | Log method, URI, duration |
| CORS filter | Add `Access-Control-*` headers |
| Compression filter | GZIP response |

## CORS filter example
```java
response.setHeader("Access-Control-Allow-Origin", "https://app.example.com");
response.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE");
response.setHeader("Access-Control-Allow-Headers", "Content-Type,Authorization");
if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return;
```

## Listeners
```java
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // create connection pool, load config
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // close resources
    }
}
```

### Listener types
| Listener | Event |
|----------|-------|
| `ServletContextListener` | App start/stop |
| `HttpSessionListener` | Session create/destroy |
| `ServletRequestListener` | Request start/end |
| `HttpSessionAttributeListener` | Session attribute changes |

## Session timeout & concurrency
```xml
<session-config>
    <session-timeout>30</session-timeout>
</session-config>
```
```java
session.setMaxInactiveInterval(1800);  // seconds
```

## Security essentials
- Always validate/escape input → prevent **XSS**.
- Use **PreparedStatement** → prevent **SQL injection**.
- Store passwords with **BCrypt/Argon2**, never plaintext or MD5.
- Use **HTTPS**; set `Secure`, `HttpOnly`, `SameSite` cookies.
- Add **CSRF tokens** for state-changing forms.
- Apply the **principle of least privilege** to roles.

## Diagram — Defense in depth
```mermaid
flowchart TD
    Client -->|HTTPS| WAF
    WAF --> Filter[Auth/Validation filters]
    Filter --> Controller[Controller - authorization]
    Controller --> Service[Service - business rules]
    Service --> DAO[DAO - parameterized SQL]
    DAO --> DB[(Database - least privilege user)]
```

## Security headers
```java
response.setHeader("X-Content-Type-Options", "nosniff");
response.setHeader("X-Frame-Options", "DENY");
response.setHeader("Content-Security-Policy", "default-src 'self'");
response.setHeader("Strict-Transport-Security", "max-age=31536000");
```

## Common Pitfalls
- Forgetting to call `chain.doFilter()` → request swallowed.
- Redirecting after response committed.
- Storing sensitive data in URLs.
- Relying only on client-side validation.
- Putting authorization only in the UI.

## Revision Points
1. Filters wrap request/response; order matters.
2. Listeners handle lifecycle events.
3. Validate on the server, always.
4. PreparedStatement + encoding + escaping stop the big attacks.
5. Security headers are cheap wins.

## Practice Exercises

1. **Basic — UTF-8 encoding filter.** In `doFilter`, call `req.setCharacterEncoding("UTF-8")`, set the response charset, then `chain.doFilter`. Expected: `name=José` arrives intact.
2. **Intermediate — Auth filter.** Permit `/login` and `/static/*`; otherwise redirect to `/login` when the session has no `user`. Expected: `/orders` while logged out → `302 /login`.
3. **Challenge — Headers + lifecycle.** Add a filter setting `X-Frame-Options: DENY` and `X-Content-Type-Options: nosniff`, plus a `ServletContextListener` that opens a pool on start and closes it on stop. Expected: headers present; pool shut down on undeploy.
