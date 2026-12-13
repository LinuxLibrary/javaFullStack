# 01 - Spring Core: IoC Container & Dependency Injection

## Overview
Spring's core is an **Inversion of Control (IoC)** container that creates
objects (**beans**) and wires their dependencies. **Dependency Injection (DI)**
means objects receive their collaborators instead of constructing them. This
decouples components and makes testing easy.

## Why it matters
- Spring is the dominant Java enterprise framework.
- DI underpins testability, configuration, and modular design.
- Every Spring Boot feature (web, data, security) uses the IoC container.

## Diagram — IoC container
```mermaid
flowchart LR
    Config["Configuration<br/>(annotations / XML / Java)"] --> Container["ApplicationContext<br/>(IoC container)"]
    Container -->|creates| B1[UserService bean]
    Container -->|creates| B2[UserRepository bean]
    Container -->|injects| B1 -->|depends on| B2
```

## Traditional vs IoC
```mermaid
flowchart TB
    subgraph Without["Without IoC"]
        A[UserService] -->|new| R1[UserRepository]
    end
    subgraph With["With IoC"]
        B[UserService] -.->|injected by container| R2[UserRepository]
    end
```

## Ways to define beans
### Component scanning (most common)
```java
@Service
public class UserService {
    private final UserRepository repo;
    public UserService(UserRepository repo) { this.repo = repo; }
}

@Repository
public class UserRepository { /* ... */ }
```

### `@Configuration` + `@Bean`
```java
@Configuration
public class AppConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### XML (legacy)
```xml
<bean id="userService" class="com.shop.UserService">
    <constructor-arg ref="userRepository"/>
</bean>
```

## Injection types
```java
// 1. Constructor injection (recommended)
@Service
public class OrderService {
    private final OrderRepository repo;
    public OrderService(OrderRepository repo) { this.repo = repo; }
}

// 2. Setter injection
@Autowired
public void setRepo(OrderRepository repo) { this.repo = repo; }

// 3. Field injection (discouraged)
@Autowired
private OrderRepository repo;
```

| Type | Pros | Cons |
|------|------|------|
| Constructor | Immutable, testable, fails fast | Verbose |
| Setter | Optional deps | Mutable |
| Field | Concise | Hidden deps, hard to test |

## `@Autowired`
- Resolves a dependency by type (and optional qualifier).
- With a single constructor, `@Autowired` is optional.
- Use `@Qualifier` when multiple beans of the same type exist.

```java
@Autowired
@Qualifier("stripePayment")
private PaymentGateway gateway;
```

## ApplicationContext vs BeanFactory
| Aspect | BeanFactory | ApplicationContext |
|--------|-------------|-------------------|
| Bean creation | Lazy | Eager (singletons) |
| AOP/events/i18n | No | Yes |
| Use | Rare | Default |

## Bean lifecycle
```mermaid
flowchart LR
    Instantiate --> Populate["Populate properties (DI)"]
    Populate --> Aware["Aware callbacks"]
    Aware --> BeforeInit["@PostConstruct"]
    BeforeInit --> Init["afterPropertiesSet / init-method"]
    Init --> Ready[Ready]
    Ready --> BeforeDestroy["@PreDestroy"]
    BeforeDestroy --> Destroy["destroy-method"]
```

```java
@Component
public class Cache {
    @PostConstruct void init() { /* load */ }
    @PreDestroy void clear() { /* cleanup */ }
}
```

## Common Pitfalls
- Circular dependencies (A → B → A) — refactor or use `@Lazy`.
- Field injection hiding dependencies.
- Multiple candidate beans without `@Qualifier`/`@Primary`.
- Creating beans with `new` instead of letting the container manage them.
- Doing heavy work in constructors.

## Revision Points
1. IoC = container controls object creation and wiring.
2. DI = dependencies provided from outside.
3. Prefer constructor injection.
4. `@Component`/`@Service`/`@Repository`/`@Controller` are stereotypes.
5. Bean lifecycle: init → ready → destroy.

## Practice Exercises

1. **Basic — Wire a greeting service.** Create `GreetingRepository` (`@Repository`) returning `"Hello"` and inject it into `GreetingService` (`@Service`) via constructor. Expose `String greet(String name)` that returns `repo.message() + ", " + name`.
   ```java
   // new GreetingService(new GreetingRepository()).greet("Arjun")
   ```
   Expected output: `Hello, Arjun`.

2. **Intermediate — Qualify a payment gateway.** Define a `PaymentGateway` interface with two `@Component` beans (`stripeGateway`, `paypalGateway`). Inject `paypalGateway` into `CheckoutService` using `@Qualifier` and call `charge(500)`. Expected: the PayPal implementation runs (e.g., `PayPal charged: 500`), not Stripe.

3. **Challenge — Lifecycle-managed cache.** Build a `@Component ProductCache` that loads `Map.of("p1","Book")` in `@PostConstruct`, serves `get("p1")` via an injected `ProductService`, and clears the map in `@PreDestroy`. Verify `get("p1")` before shutdown. Expected: `Book`, then cache empty after destroy.
