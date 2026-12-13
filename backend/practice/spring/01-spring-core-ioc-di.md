# 01 - Spring Core: IoC Container & Dependency Injection — Practice

Source: [01 - Spring Core: IoC Container & Dependency Injection](../../spring/notes/01-spring-core-ioc-di.md)

## Practice Exercises

1. **Basic — Wire a greeting service.** Create `GreetingRepository` (`@Repository`) returning `"Hello"` and inject it into `GreetingService` (`@Service`) via constructor. Expose `String greet(String name)` that returns `repo.message() + ", " + name`.
   ```java
   // new GreetingService(new GreetingRepository()).greet("Arjun")
   ```
   Expected output: `Hello, Arjun`.

2. **Intermediate — Qualify a payment gateway.** Define a `PaymentGateway` interface with two `@Component` beans (`stripeGateway`, `paypalGateway`). Inject `paypalGateway` into `CheckoutService` using `@Qualifier` and call `charge(500)`. Expected: the PayPal implementation runs (e.g., `PayPal charged: 500`), not Stripe.

3. **Challenge — Lifecycle-managed cache.** Build a `@Component ProductCache` that loads `Map.of("p1","Book")` in `@PostConstruct`, serves `get("p1")` via an injected `ProductService`, and clears the map in `@PreDestroy`. Verify `get("p1")` before shutdown. Expected: `Book`, then cache empty after destroy.
