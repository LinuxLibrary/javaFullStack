# 45 - Design Patterns (Creational, Structural, Behavioral)

## Overview
Design patterns are reusable solutions to recurring design problems. They are
grouped into **creational** (object creation), **structural** (composition), and
**behavioral** (communication). Recognizing them helps you read frameworks and
write flexible code.

## Diagram — Pattern catalog
```mermaid
flowchart TD
    DP[Design Patterns] --> C[Creational]
    DP --> S[Structural]
    DP --> B[Behavioral]
    C --> Singleton
    C --> Factory
    C --> Builder
    C --> Prototype
    S --> Adapter
    S --> Decorator
    S --> Proxy
    S --> Facade
    B --> Observer
    B --> Strategy
    B --> Template
    B --> Command
```

## Creational

### Singleton
Exactly one instance.
```java
public enum Config {
    INSTANCE;
    public String get(String key) { return System.getProperty(key); }
}
```
Enum-based singletons are thread-safe and serialization-safe.

### Factory Method
Delegates object creation to subclasses.
```java
interface Notification { void send(String msg); }

class EmailNotification implements Notification {
    public void send(String msg) { /* ... */ }
}
class SmsNotification implements Notification {
    public void send(String msg) { /* ... */ }
}

class NotificationFactory {
    static Notification create(String type) {
        return switch (type) {
            case "email" -> new EmailNotification();
            case "sms" -> new SmsNotification();
            default -> throw new IllegalArgumentException(type);
        };
    }
}
```

### Builder
Constructs complex objects step by step.
```java
User user = User.builder()
    .name("Arjun")
    .age(25)
    .email("arjun@example.com")
    .build();
```

### Prototype
Clone existing instances instead of constructing from scratch.

## Structural

### Adapter
Bridges incompatible interfaces.
```java
interface ModernApi { void request(); }
class LegacyService { void oldRequest() {} }
class LegacyAdapter implements ModernApi {
    private final LegacyService legacy;
    LegacyAdapter(LegacyService legacy) { this.legacy = legacy; }
    public void request() { legacy.oldRequest(); }
}
```

### Decorator
Adds behavior by wrapping (Java I/O uses this heavily).
```java
InputStream in = new BufferedInputStream(
                    new FileInputStream("data.bin"));
```

### Proxy
Controls access (lazy loading, security, logging). Spring AOP uses dynamic
proxies.
```java
class SecuredServiceProxy implements Service {
    private final Service target;
    public void doWork() {
        if (authorized()) target.doWork();
    }
}
```

### Facade
Simplifies a complex subsystem with one interface.

## Behavioral

### Strategy
Swaps algorithms at runtime.
```java
interface PaymentStrategy { void pay(double amount); }

class Checkout {
    private final PaymentStrategy strategy;
    Checkout(PaymentStrategy s) { this.strategy = s; }
    void pay(double amount) { strategy.pay(amount); }
}
```

### Observer
Notifies dependents on state change (event listeners, pub/sub).
```java
interface Listener { void onEvent(Event e); }
class EventBus {
    private final List<Listener> listeners = new ArrayList<>();
    void subscribe(Listener l) { listeners.add(l); }
    void publish(Event e) { listeners.forEach(l -> l.onEvent(e)); }
}
```

### Template Method
Base class defines the algorithm skeleton; subclasses fill in steps.
```java
abstract class Report {
    final void generate() {   // template
        fetchData();
        format();
        export();
    }
    abstract void fetchData();
    abstract void format();
    abstract void export();
}
```

### Command
Encapsulates a request as an object (undo/redo, queuing).

## Patterns in the Java ecosystem
| Pattern | Where |
|---------|-------|
| Singleton | `Runtime.getRuntime()`, Spring beans (default) |
| Factory | `Calendar.getInstance()`, `Optional.of` |
| Builder | `StringBuilder`, `HttpRequest.newBuilder()` |
| Decorator | `java.io` streams |
| Proxy | Spring AOP, `java.lang.reflect.Proxy` |
| Observer | Swing listeners, Spring events |
| Strategy | `Comparator`, `PaymentStrategy` |
| Template | `AbstractList`, `HttpServlet.service` |

## Common Pitfalls
- Forcing patterns where no problem exists.
- Using Singleton as a global variable / hidden dependency.
- Overusing inheritance instead of composition.
- Ignoring thread-safety in Singleton (broken double-checked locking).

## Revision Points
1. Patterns solve recurring design problems, not abstract ideals.
2. Creational: Singleton, Factory, Builder, Prototype.
3. Structural: Adapter, Decorator, Proxy, Facade.
4. Behavioral: Strategy, Observer, Template, Command.
5. Prefer composition over inheritance.

## Practice Exercises

1. **Basic — Enum singleton.** Implement `Config.INSTANCE` as an `enum` Singleton exposing `get(String key)` backed by `System.getProperty`. Expected: two lookups return the same instance and value.
2. **Intermediate — Factory with switch.** Build `NotificationFactory.create(String type)` returning `EmailNotification`/`SmsNotification` via a switch expression, throwing `IllegalArgumentException` otherwise. Expected: `create("email")` → `EmailNotification`.
3. **Challenge — Pluggable strategy.** Define `PaymentStrategy` and inject it into `Checkout`; swap `CardPayment` for `UpiPayment` at runtime. Expected: `Checkout` prints `paid 100 via UPI`.
