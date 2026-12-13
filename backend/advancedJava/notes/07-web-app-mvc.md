# 07 - Web Application Architecture & MVC

## Overview
A Java web application is a request/response system built on servlets and deployed
to a container (Tomcat, Jetty). Understanding the **MVC pattern**, the **request
lifecycle**, **layered architecture**, **session/state management**, and **URL
routing** explains how frameworks like Spring MVC work under the hood — and how
to structure maintainable web apps.

## Why it matters
- MVC separates concerns: UI, logic, and data access evolve independently.
- Layered architecture prevents "everything in the servlet" spaghetti.
- Understanding the container lifecycle explains filters, sessions, and wiring.

---

## The request lifecycle
```mermaid
sequenceDiagram
    participant C as Client (browser)
    participant Cont as Servlet Container
    participant F as Filters
    participant S as Servlet/Controller
    participant Svc as Service
    participant R as Repository/DAO
    participant DB as Database
    C->>Cont: HTTP request
    Cont->>F: filter chain (auth, logging, encoding)
    F->>S: dispatch to mapped servlet
    S->>Svc: call business logic
    Svc->>R: data access
    R->>DB: SQL
    DB-->>R: rows
    R-->>Svc: domain objects
    Svc-->>S: results
    S-->>Cont: forward/JSP or JSON response
    Cont-->>C: HTTP response
```

---

## MVC pattern
**Model–View–Controller** splits responsibilities:

| Layer | Responsibility | Examples |
|-------|----------------|----------|
| **Model** | data + business rules | entities, services, DAOs |
| **View** | presentation | JSP/JSTL, Thymeleaf, JSON |
| **Controller** | request handling, routing | Servlets, Spring `@Controller` |

```mermaid
flowchart LR
    Client -->|request| Controller
    Controller -->|updates| Model
    Model -->|notifies| View
    View -->|response| Client
    Controller -->|selects| View
```

### Under the servlet API
- **Controller** = `HttpServlet` reading params, calling services.
- **Model** = request attributes holding domain objects.
- **View** = JSP rendering the model (forwarded via `RequestDispatcher`).

```java
@WebServlet("/users")
public class UserServlet extends HttpServlet {
    private final UserService service = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("users", service.findAll());
        req.getRequestDispatcher("/WEB-INF/views/users.jsp").forward(req, resp);
    }
}
```

---

## Layered architecture
```mermaid
flowchart TD
    Web["Web / Controller layer"] --> Service["Service layer (business rules, transactions)"]
    Service --> Repo["Repository / DAO layer (SQL)"]
    Repo --> DB[("Database")]
    Service --> Domain["Domain / model objects"]
```
- **Controller**: HTTP concerns only (parse, validate, respond).
- **Service**: business logic, transactions, orchestration.
- **Repository/DAO**: persistence, SQL, mapping.
- **Domain**: entities/value objects shared across layers.

Benefits: testable services, swappable persistence, clear boundaries. Avoid
leaking `HttpServletRequest` into services.

---

## Sessions & state
HTTP is stateless; state is carried by:

| Mechanism | Where stored | Notes |
|-----------|--------------|-------|
| Cookies | client | small; `JSESSIONID` |
| `HttpSession` | server | keyed by `JSESSIONID` cookie |
| URL rewriting | URL | fallback when cookies disabled |
| Hidden fields | form | per-form state |

```java
HttpSession session = req.getSession(true);
session.setAttribute("userId", user.id());
session.setMaxInactiveInterval(30 * 60); // seconds
session.invalidate();                     // logout
```
- Sessions consume server memory; use a distributed store (Redis) when scaling
  across nodes.
- Prefer **stateless** auth (JWT) for APIs; sessions for server-rendered apps.

### Forward vs redirect
```java
// Forward: server-side, same request, URL unchanged
req.getRequestDispatcher("/view.jsp").forward(req, resp);

// Redirect: client makes a new request, URL changes (PRG pattern)
resp.sendRedirect(req.getContextPath() + "/users");
```
Use **Post/Redirect/Get** to prevent duplicate submissions on refresh.

---

## URL routing & mappings
```java
@WebServlet(urlPatterns = {"/users", "/users/*"})
```
| Pattern | Matches |
|---------|---------|
| `/users` | exact path |
| `/users/*` | path prefix |
| `*.do` | extension |
| `/` | default servlet |
| `/*` | catch-all (careful) |

`web.xml` is the legacy alternative to annotations:
```xml
<servlet>
  <servlet-name>user</servlet-name>
  <servlet-class>com.example.UserServlet</servlet-class>
</servlet>
<servlet-mapping>
  <servlet-name>user</servlet-name>
  <url-pattern>/users</url-pattern>
</servlet-mapping>
```

---

## The cross-cutting chain: filters
Filters wrap every request, ideal for auth, logging, CORS, encoding:
```java
@WebFilter("/*")
public class AuthFilter implements Filter {
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        var request = (HttpServletRequest) req;
        if (request.getSession(false) == null) {
            ((HttpServletResponse) res).sendRedirect("/login");
            return;
        }
        chain.doFilter(req, res);   // continue the chain
    }
}
```
Order matters: filters run in declaration/web.xml order.

---

## Response types: server-rendered vs API
```mermaid
flowchart TD
    Req["Request"] --> Type{"Response type?"}
    Type -->|HTML page| SSR["JSP/Thymeleaf render"]
    Type -->|JSON data| API["Controller returns JSON (Jackson)"]
    SSR --> Browser["Browser renders HTML"]
    API --> SPA["SPA / mobile client"]
```

- **Server-side rendering** (JSP, Thymeleaf): HTML built on the server.
- **REST/JSON APIs**: controller serializes objects, clients render.
- Modern Spring apps often combine both (Thymeleaf + REST endpoints).

---

## Structuring the project
```text
src/main/
  java/
    com.example/
      web/          # controllers / servlets
      service/      # business logic
      repository/   # DAO / JPA repos
      domain/       # entities, value objects
      config/       # framework config
  webapp/
    WEB-INF/
      views/        # JSPs (not directly accessible)
      web.xml
    static/         # css, js, images
```

`WEB-INF` protects views from direct access — they're only reachable via
forwarding.

---

## Common Pitfalls
- Fat controllers with SQL/business logic mixed in.
- Storing per-request data in instance fields of a servlet (servlets are
  shared across threads → race conditions).
- Not using PRG → duplicate form submissions.
- Putting sensitive pages outside `WEB-INF` (directly accessible).
- Growing sessions unbounded; no expiry/distributed store.
- Leaking `HttpServletRequest` into the service layer.
- Ignoring filter ordering for auth/encoding.

## Revision Points
1. MVC separates model (data), view (presentation), controller (routing).
2. Layers: controller → service → repository → DB; keep boundaries clean.
3. Servlets are singletons shared across threads — don't store request state in
   fields.
4. HTTP is stateless; sessions/cookies/JWT carry state.
5. Forward = server-side; redirect = new client request (use PRG).
6. Filters handle cross-cutting concerns in a defined order.
7. Protect views under `WEB-INF`.

## Practice Exercises

1. **Basic — List controller.** In `UserServlet#doGet`, set `req.setAttribute("users", service.findAll())` and forward to `/WEB-INF/views/users.jsp`. Expected: `/users` renders the list; the JSP is not directly reachable.
2. **Intermediate — Post/Redirect/Get.** `POST /users` saves then `sendRedirect` to `GET /users`. Expected: refreshing the result page does not create a duplicate user.
3. **Challenge — Clean layering.** Move SQL out of the servlet into `UserService` + `UserRepository`; the service must not accept `HttpServletRequest`. Expected: a unit test calls `service.findAll()` with a fake repository and passes without a container.
