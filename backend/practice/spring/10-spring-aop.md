# 10 - Spring AOP (Aspect-Oriented Programming) — Practice

Source: [10 - Spring AOP (Aspect-Oriented Programming)](../../spring/notes/10-spring-aop.md)

## Practice Exercises

1. **Basic — Before-logging aspect.** Add an `@Aspect` that logs `"entering <method>"` with `@Before("execution(* com.shop.service..*(..))")`. Call `orderService.place()`.
Expected output: `entering place`.

2. **Intermediate — Measure and preserve.** Write an `@Around` advice on `@Timed` methods that logs elapsed milliseconds and rethrows exceptions unchanged. Annotate a method that sleeps 50 ms.
Expected: log `place took ~50 ms` while the original return value is preserved.

3. **Challenge — Fix self-invocation.** In `UserService.a()` calling `this.b()` bypasses the proxy, so `@Transactional(REQUIRES_NEW)` on `b()` is ignored. Refactor so `b` runs in a new transaction, and order a security aspect (`@Order(1)`) before the logging aspect.
Expected: `b` commits independently and security advice wraps logging.
