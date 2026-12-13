# 02 - Spring Bean Scopes & Configuration

## Overview
Spring beans have **scopes** that determine how many instances exist and how
long they live. Configuration controls how beans are discovered, overridden,
and conditioned on the environment.

## Diagram — Bean scopes
```mermaid
flowchart TD
    Scope[Bean Scopes] --> Singleton["singleton (default)<br/>one per container"]
    Scope --> Prototype["prototype<br/>new per request"]
    Scope --> Web[Web-aware]
    Web --> Request["request<br/>one per HTTP request"]
    Web --> Session["session<br/>one per HTTP session"]
    Web --> App["application<br/>one per ServletContext"]
    Web --> WS["websocket<br/>one per WebSocket"]
```

## Scopes
| Scope | Instances | Lifetime | Use |
|-------|-----------|----------|-----|
| `singleton` | 1 per container | Container | Stateless services |
| `prototype` | New each request | As long as held | Stateful helpers |
| `request` | 1 per HTTP request | Request | Per-request data |
| `session` | 1 per session | Session | User session state |
| `application` | 1 per context | App | Shared app state |
| `websocket` | 1 per WS session | WS session | WS state |

```java
@Component
@Scope("prototype")
public class ReportBuilder { /* stateful */ }

@Service
@Scope(value = WebApplicationContext.SCOPE_REQUEST,
       proxyMode = ScopedProxyMode.TARGET_CLASS)
public class RequestContextHolder2 { /* ... */ }
```

## Injecting a shorter-lived bean into a singleton
Problem: a `singleton` holding a `prototype`/`request` bean captures one
instance.
Solutions:
1. `ScopedProxyMode` / `@RequestScope` with proxy.
2. `ObjectProvider<T>` (look up on demand).
3. `@Lookup` method injection.

```java
@Service
public class Handler {
    private final ObjectProvider<ReportBuilder> provider;
    public Handler(ObjectProvider<ReportBuilder> provider) {
        this.provider = provider;
    }
    public void handle() {
        ReportBuilder builder = provider.getObject(); // fresh each time
    }
}
```

## Stereotype annotations
| Annotation | Layer |
|------------|-------|
| `@Component` | Generic bean |
| `@Service` | Business logic |
| `@Repository` | Data access (adds exception translation) |
| `@Controller` | Web MVC controller |
| `@RestController` | REST controller (controller + response body) |
| `@Configuration` | Bean definitions |

## Component scanning
```java
@SpringBootApplication // includes @ComponentScan on the package
public class App { public static void main(String[] a) { SpringApplication.run(App.class, a); } }
```
- Scanning starts at the package of the main class.
- Move the main class up if you need broader scanning.

## `@Primary` and `@Qualifier`
```java
@Bean @Primary
public PaymentGateway stripe() { return new StripeGateway(); }

@Bean
public PaymentGateway paypal() { return new PaypalGateway(); }

@Autowired @Qualifier("paypal")
PaymentGateway gateway;
```

## Conditional beans
```java
@Bean
@ConditionalOnProperty(name = "feature.email", havingValue = "true")
public EmailSender emailSender() { return new EmailSender(); }

@Bean
@ConditionalOnMissingBean
public CacheManager cacheManager() { return new ConcurrentMapCacheManager(); }
```

## Profiles
```java
@Configuration
@Profile("prod")
public class ProdConfig { /* ... */ }
```
```properties
spring.profiles.active=dev
```

## `@Configuration` vs `@Component`
- `@Configuration` uses CGLIB to ensure `@Bean` methods are singletons
  (inter-bean references are proxied).
- `@Component` does not; calling a `@Bean` method returns a new instance.

## Common Pitfalls
- Keeping mutable state in singleton beans (thread-safety issue).
- Request/session beans used outside a web request context.
- Forgetting `proxyMode` when injecting scoped beans.
- Duplicate beans without `@Primary`/`@Qualifier`.
- Overusing prototype beans (object churn).

## Revision Points
1. Default scope is `singleton`.
2. Web scopes: request, session, application, websocket.
3. Use `ObjectProvider`/proxies for scoped injection.
4. `@Primary` vs `@Qualifier` resolves ambiguity.
5. Keep singletons stateless.

## Practice Exercises

1. **Basic — Observe prototype scope.** Create a `@Component @Scope("prototype")` bean `IdGenerator` that stores `id = UUID.randomUUID()`. Inject an `ObjectProvider<IdGenerator>` into a singleton `OrderService` and call `provider.getObject().getId()` twice.
   ```java
   // orderService.newId(); orderService.newId();
   ```
   Expected output: two different UUID values (a new instance per request).

2. **Intermediate — Resolve ambiguity with `@Primary`.** Define two `NotificationSender` beans (`EmailSender`, `SmsSender`) and mark `EmailSender` as `@Primary`. Inject `NotificationSender` into `AlertService` with no qualifier and send `"Server down"`. Expected: `Email sent: Server down` (primary bean chosen).

3. **Challenge — Profile-based config.** Create a `PaymentGateway` bean active only under `@Profile("prod")` and another under `@Profile("dev")`. Run with `spring.profiles.active=dev` and call `gateway.pay(100)`. Expected: dev gateway executes (`Dev payment: 100`); prod bean is not created.
