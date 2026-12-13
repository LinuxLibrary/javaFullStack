# 01 - Servlets (Web Fundamentals)

## Overview
A **Servlet** is a Java class that handles HTTP requests inside a servlet
container (e.g., Tomcat). Servlets form the foundation of Java web applications
and are wrapped by frameworks like Spring MVC.

## Why it matters
- Explains the request/response lifecycle behind every Java web framework.
- Understanding the container (session, filters, lifecycle) clarifies Spring.
- Interviewers ask servlet lifecycle and `doGet` vs `doPost`.

## Diagram — Request flow through a servlet container
```mermaid
sequenceDiagram
    participant C as Client (Browser)
    participant WS as Web Server / Container
    participant S as Servlet
    participant DB
    C->>WS: HTTP request GET /hello
    WS->>S: service(req, resp)
    S->>DB: query (optional)
    DB-->>S: data
    S-->>WS: write response
    WS-->>C: HTTP response
```

## Servlet lifecycle
```mermaid
stateDiagram-v2
    [*] --> Loaded: container loads class
    Loaded --> Initialized: init(ServletConfig)
    Initialized --> Service: service(req, resp)
    Service --> Service: each request
    Service --> Destroyed: destroy()
    Destroyed --> [*]
```
- `init()` — called **once** after instantiation.
- `service()` — called per request; dispatches to `doGet`/`doPost`/...
- `destroy()` — called once before removal.

## Minimal servlet
```java
@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws IOException {
        String name = req.getParameter("name");
        resp.setContentType("text/html; charset=UTF-8");
        resp.getWriter().println("<h1>Hello " + name + "</h1>");
    }
}
```

## GET vs POST
| Aspect | GET | POST |
|--------|-----|------|
| Data location | URL query string | Request body |
| Visibility | Visible | Hidden |
| Length limit | ~2KB (browser/server) | Large |
| Idempotent | Yes | No |
| Caching | Yes | No |
| Use for | Reads/search | Create/update |

## Request API
```java
req.getParameter("id");          // single value
req.getParameterValues("tags");  // multiple
req.getHeader("User-Agent");
req.getMethod();                 // GET/POST
req.getRequestURI();
req.getSession();                // HttpSession
req.getRequestDispatcher("/x").forward(req, resp);
resp.sendRedirect("home");
```

## Response API
```java
resp.setStatus(404);
resp.setContentType("application/json");
resp.setHeader("X-Trace-Id", id);
resp.getWriter().write("{\"ok\":true}");
resp.addCookie(new Cookie("theme", "dark"));
```

## Forward vs Redirect
```mermaid
flowchart LR
    subgraph Forward
        A1[Servlet] -->|server-side| B1[JSP]
        B1 --> C1[Same request, URL unchanged]
    end
    subgraph Redirect
        A2[Servlet] -->|302 + Location| B2[Browser new request]
        B2 --> C2[URL changes]
    end
```

## Session management
- Cookies (JSESSIONID), URL rewriting, hidden form fields, `HttpSession`.
```java
HttpSession session = req.getSession(true);
session.setAttribute("user", user);
session.setMaxInactiveInterval(30 * 60);   // 30 min
session.invalidate();                       // logout
```

### Session tracking options
| Method | Notes |
|--------|-------|
| Cookie | Default, `JSESSIONID` |
| URL rewriting | When cookies disabled |
| Hidden fields | Form-based |
| `HttpSession` | Server-side store |

## Servlet config & context
```java
String value = getServletConfig().getInitParameter("key");
ServletContext ctx = getServletContext();
ctx.setAttribute("appName", "Shop");
```

## Deployment descriptor (`web.xml`) vs annotations
```xml
<servlet>
    <servlet-name>hello</servlet-name>
    <servlet-class>com.shop.HelloServlet</servlet-class>
</servlet>
<servlet-mapping>
    <servlet-name>hello</servlet-name>
    <url-pattern>/hello</url-pattern>
</servlet-mapping>
```
Annotations (`@WebServlet`) are preferred in modern apps; `web.xml` is still
used for configuration.

## Common Pitfalls
- Storing per-request data in instance fields (servlets are shared and
  multi-threaded).
- Long-running blocking work in `service()` (exhausts the thread pool).
- Not setting content type/encoding → garbled text.
- Using `sendRedirect` after already committing the response.
- Forgetting to invalidate sessions on logout.

## Revision Points
1. Servlet lifecycle: init → service → destroy.
2. One instance serves many threads — avoid mutable instance state.
3. GET = read/idempotent; POST = create/update.
4. Forward is server-side; redirect is client-side.
5. `HttpSession` stores server-side state keyed by `JSESSIONID`.

## Practice Exercises

1. **Basic — Greeting servlet.** Add `@WebServlet("/greet")` that reads `name` and writes `Hello, <name>` as `text/plain`. Expected: `GET /greet?name=Arjun` → `Hello, Arjun`.
2. **Intermediate — Session login guard.** `POST /login` stores the user in `HttpSession`; `GET /profile` redirects to `/login` when `session.getAttribute("user")` is null. Expected: anonymous `/profile` → `302 /login`.
3. **Challenge — Thread-safe hit counter.** Expose `GET /count` that increments once per request with an `AtomicInteger` (never an instance `int`) and returns it. Expected: two calls → `1`, then `2`.
