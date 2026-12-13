# 01 - Servlets (Web Fundamentals) — Practice

Source: [01 - Servlets (Web Fundamentals)](../../advancedJava/notes/01-servlets.md)

## Practice Exercises

1. **Basic — Greeting servlet.** Add `@WebServlet("/greet")` that reads `name` and writes `Hello, <name>` as `text/plain`. Expected: `GET /greet?name=Arjun` → `Hello, Arjun`.
2. **Intermediate — Session login guard.** `POST /login` stores the user in `HttpSession`; `GET /profile` redirects to `/login` when `session.getAttribute("user")` is null. Expected: anonymous `/profile` → `302 /login`.
3. **Challenge — Thread-safe hit counter.** Expose `GET /count` that increments once per request with an `AtomicInteger` (never an instance `int`) and returns it. Expected: two calls → `1`, then `2`.
