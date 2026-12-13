# 48 - Reflection & Annotations

## Overview
**Reflection** lets a program inspect and manipulate classes, methods, fields,
and constructors at **runtime** — including private members — without knowing
them at compile time. **Annotations** attach metadata to code that tools,
frameworks, and reflection can read. Together they power frameworks like Spring,
Hibernate, and JUnit, which "magically" wire objects based on annotations.

## Why it matters
- Frameworks (Spring, JPA, Jackson, JUnit) rely on reflection + annotations.
- Reflection enables dynamic behavior, plugins, and serialization.
- Custom annotations express intent and drive compile-time/runtime processing.

---

## The `Class` object
Every type has a `Class<T>` instance — the entry point to reflection.
```java
Class<?> c1 = String.class;
Class<?> c2 = "hi".getClass();
Class<?> c3 = Class.forName("java.lang.String");  // by name (throws)
```
```mermaid
flowchart LR
    Source["String.class / obj.getClass() / Class.forName"] --> Class["Class<?> meta-object"]
    Class --> Fields["getDeclaredFields()"]
    Class --> Methods["getDeclaredMethods()"]
    Class --> Ctors["getDeclaredConstructors()"]
    Class --> Anno["getAnnotations()"]
    Class --> New["newInstance()"]
```

---

## Inspecting members
```java
Class<?> c = Class.forName("com.example.User");

for (var f : c.getDeclaredFields()) {
    System.out.println(f.getName() + " : " + f.getType());
}
for (var m : c.getDeclaredMethods()) {
    System.out.println(m.getName() + m.getParameterCount());
}
for (var k : c.getDeclaredConstructors()) {
    System.out.println(k.getParameterCount());
}
```
| Method | Returns |
|--------|---------|
| `getFields()` | public fields (incl. inherited) |
| `getDeclaredFields()` | all fields declared here (any access) |
| `getMethods()` | public methods (incl. inherited) |
| `getDeclaredMethods()` | all methods declared here |
| `getSuperclass()` | parent class |
| `getInterfaces()` | implemented interfaces |
| `isAnnotationPresent(X.class)` | annotation check |

---

## Creating instances & invoking
```java
// Requires a public no-arg constructor
Object obj = c.getDeclaredConstructor().newInstance();

Method m = c.getMethod("greet", String.class);
Object result = m.invoke(obj, "Alice");

// Access private members (use sparingly)
Field secret = c.getDeclaredField("secret");
secret.setAccessible(true);
secret.set(obj, "value");
```

### Constructors with args
```java
Constructor<?> ctor = c.getConstructor(String.class, int.class);
Object user = ctor.newInstance("Alice", 30);
```

---

## Annotations
Annotations are typed metadata:
```java
@Override
@Deprecated(since = "17")
@SuppressWarnings("unchecked")
@FunctionalInterface
```
### Meta-annotations
| Meta-annotation | Meaning |
|-----------------|---------|
| `@Retention` | when it's kept: `SOURCE`, `CLASS`, `RUNTIME` |
| `@Target` | where it applies: `TYPE`, `METHOD`, `FIELD`, ... |
| `@Documented` | include in Javadoc |
| `@Inherited` | subclasses inherit it |
| `@Repeatable` | can be applied multiple times |

```mermaid
flowchart LR
    Source["SOURCE<br/>compile only"] --> Class["CLASS<br/>in .class, not runtime"]
    Class --> Runtime["RUNTIME<br/>readable via reflection"]
```

Only `RUNTIME`-retained annotations are visible to reflection.

---

## Defining a custom annotation
```java
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Audited {
    String value() default "";
    int priority() default 0;
}
```
Usage:
```java
@Audited(value = "payments", priority = 1)
public class PaymentService {}
```

### Reading annotations via reflection
```java
Class<?> c = PaymentService.class;
if (c.isAnnotationPresent(Audited.class)) {
    Audited a = c.getAnnotation(Audited.class);
    System.out.println(a.value() + " " + a.priority());
}

for (Method m : c.getDeclaredMethods()) {
    Audited ma = m.getAnnotation(Audited.class);
    if (ma != null) { /* wrap or intercept m */ }
}
```

---

## How frameworks use this
```mermaid
sequenceDiagram
    participant App as Application start
    participant Fw as Framework (Spring/JUnit)
    participant R as Reflection
    App->>Fw: scan packages
    Fw->>R: find classes with @Component/@Test
    R-->>Fw: Class + annotations + members
    Fw->>R: construct & inject dependencies
    Fw->>R: invoke @PostConstruct / @Test methods
```

Concrete examples:
- **Spring**: scans `@Component`, injects into `@Autowired` fields via reflection.
- **JPA/Hibernate**: maps `@Entity` fields to columns; uses proxies.
- **JUnit**: finds `@Test` methods and invokes them.
- **Jackson**: serializes based on fields/getters, `@JsonProperty`.
- **Bean Validation**: reads `@NotNull`, `@Size` and validates.

---

## Dynamic proxies (advanced)
```java
interface Greeter { String greet(String name); }

Greeter proxy = (Greeter) Proxy.newProxyInstance(
    Greeter.class.getClassLoader(),
    new Class<?>[]{ Greeter.class },
    (p, method, args) -> "Hello " + args[0]
);
proxy.greet("World"); // "Hello World"
```
Proxies intercept calls — the basis of AOP, Spring `@Transactional`, and mocks.

---

## Performance & safety
- Reflection is **slower** than direct calls (no JIT inlining, boxing, lookups).
- Cache `Method`/`Field` objects; avoid reflection in hot loops.
- `setAccessible(true)` may be blocked by the module system (JPMS) or security
  manager. Prefer public APIs.
- Reflection bypasses compile-time checks → runtime `NoSuchMethodException`,
  `IllegalAccessException`, `InvocationTargetException`.

### Exception checklist
| Exception | Cause |
|-----------|-------|
| `ClassNotFoundException` | `Class.forName` name wrong |
| `NoSuchMethodException` | signature mismatch |
| `NoSuchFieldException` | field missing |
| `IllegalAccessException` | access denied (needs `setAccessible`) |
| `InvocationTargetException` | invoked method threw |

---

## Common Pitfalls
- Forgetting `@Retention(RUNTIME)` so annotations disappear at runtime.
- Using reflection where a normal API call is clearer and faster.
- Not handling checked reflection exceptions.
- Relying on `setAccessible` across modules (JPMS blocks it).
- Assuming annotation order or presence is guaranteed without checking.
- Overusing annotations for logic that belongs in code.

## Revision Points
1. `Class<T>` is the reflection entry point; get it 3 ways.
2. `getDeclared*` sees private members; `get*` sees public/inherited.
3. Only `@Retention(RUNTIME)` annotations are readable via reflection.
4. `@Target` restricts where an annotation may be placed.
5. Frameworks use reflection + annotations for DI, ORM, testing, serialization.
6. Reflection is powerful but slower and bypasses compile-time safety.

## Practice Exercises

1. **Basic — Inspect a class.** Use `Class.forName("java.lang.String")` and `getDeclaredMethods()` to count methods whose name starts with `"is"`. Expected output: a positive count, e.g. `String 'is' methods: 6`.
2. **Intermediate — Runtime annotation.** Define `@Retention(RUNTIME) @Target(TYPE) @interface Audited { String value(); }`, annotate a class, then read it via `isAnnotationPresent`/`getAnnotation`. Expected: prints the annotation's `value()`.
3. **Challenge — Invoke reflectively.** Fetch a public method with `getMethod` and call `invoke` on an instance, surfacing `InvocationTargetException` causes. Expected: correct result for a valid call; wrapped cause when the method throws.
