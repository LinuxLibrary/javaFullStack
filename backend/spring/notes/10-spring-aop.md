# 10 - Spring AOP (Aspect-Oriented Programming)

## Overview
AOP modularizes **cross-cutting concerns** (logging, security, transactions,
caching) that would otherwise be scattered across many classes. Spring AOP uses
**proxies** to apply advice around method calls.

## Why it matters
- `@Transactional`, `@Cacheable`, and security checks are AOP.
- Keeps business logic clean.
- Explains why self-invocation bypasses proxies.

## Diagram — AOP proxy
```mermaid
flowchart LR
    Caller --> Proxy["Proxy (generated)"]
    Proxy -->|before advice| Aspect
    Proxy --> Target["Target bean method"]
    Target -->|after/around| Aspect
    Proxy --> Caller
```

## Core terminology
| Term | Meaning |
|------|---------|
| Aspect | A modularized cross-cutting concern |
| Join point | A point during execution (method call) |
| Advice | Action taken at a join point |
| Pointcut | Expression selecting join points |
| Weaving | Linking aspects to target code |
| Target | The object being advised |
| Proxy | Wrapper applying advice |

## Advice types
| Advice | When |
|--------|------|
| `@Before` | Before the method |
| `@After` | After (finally) |
| `@AfterReturning` | After successful return |
| `@AfterThrowing` | After an exception |
| `@Around` | Wraps the method (most powerful) |

## Example aspect
```java
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log =
        LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.shop.service..*(..))")
    public Object logExecution(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            long ms = System.currentTimeMillis() - start;
            log.info("{} took {} ms",
                pjp.getSignature().toShortString(), ms);
        }
    }
}
```

## Pointcut expressions
```java
// any method in service package
execution(* com.shop.service..*.*(..))

// any public method
execution(public * *(..))

// methods annotated with @Transactional
@annotation(org.springframework.transaction.annotation.Transactional)

// within a type
within(com.shop.service.*)

// bean name
bean(*Service)
```

## `@Around` order
```mermaid
sequenceDiagram
    participant P as Proxy
    participant A as Advice
    participant T as Target
    P->>A: enter around
    A->>T: proceed()
    T-->>A: result
    A-->>P: return (or modify)
```

## Ordering aspects
```java
@Aspect
@Order(1)
@Component
public class SecurityAspect { }
```

## Real-world aspect: timing
```java
@Retention(RUNTIME)
@Target(METHOD)
public @interface Timed {}

@Around("@annotation(Timed)")
public Object time(ProceedingJoinPoint pjp) throws Throwable {
    long s = System.nanoTime();
    try { return pjp.proceed(); }
    finally { System.out.println((System.nanoTime()-s)/1_000_000 + "ms"); }
}
```

## Proxy mechanics
- Spring AOP uses **JDK dynamic proxies** (interface-based) or **CGLIB**
  (subclass-based) when no interface exists.
- Only **public** method calls through the proxy are intercepted.
- **Self-invocation** (`this.method()`) bypasses the proxy → advice does not run.

```java
@Service
public class UserService {
    @Transactional
    public void a() { b(); }      // b() runs in the same transaction

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void b() { }           // REQUIRES_NEW is IGNORED here!
}
```
Fix: inject the proxy or move `b` to another bean.

## Common Pitfalls
- Expecting advice on self-invoked methods.
- Advising `private`/`final` methods (not proxied).
- Confusing pointcut syntax.
- Heavy logic in aspects (magic behavior).
- Aspect ordering surprises.

## Revision Points
1. AOP = cross-cutting concerns via proxies.
2. Advice: before, after, afterReturning, afterThrowing, around.
3. Pointcuts select methods.
4. Only external public calls are intercepted.
5. `@Transactional`, `@Cacheable`, security use AOP.

## Practice Exercises

1. **Basic — Before-logging aspect.** Add an `@Aspect` that logs `"entering <method>"` with `@Before("execution(* com.shop.service..*(..))")`. Call `orderService.place()`.
Expected output: `entering place`.

2. **Intermediate — Measure and preserve.** Write an `@Around` advice on `@Timed` methods that logs elapsed milliseconds and rethrows exceptions unchanged. Annotate a method that sleeps 50 ms.
Expected: log `place took ~50 ms` while the original return value is preserved.

3. **Challenge — Fix self-invocation.** In `UserService.a()` calling `this.b()` bypasses the proxy, so `@Transactional(REQUIRES_NEW)` on `b()` is ignored. Refactor so `b` runs in a new transaction, and order a security aspect (`@Order(1)`) before the logging aspect.
Expected: `b` commits independently and security advice wraps logging.
