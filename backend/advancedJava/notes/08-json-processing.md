# 08 - JSON Processing (Jackson & friends)

## Overview
REST APIs exchange data as **JSON**. In Java, the dominant library is
**Jackson** (`ObjectMapper`), with **Gson** and **JSON-B/JSON-P** as
alternatives. This note covers serialization/deserialization, annotations,
customization, handling of dates and polymorphism, and best practices for
robust, secure JSON handling.

## Why it matters
- Every REST controller and HTTP client serializes/deserializes JSON.
- Correct annotation usage prevents leaking secrets and mapping bugs.
- Misconfigured deserialization is a real security risk (deserialization
  attacks, mass assignment).

---

## Jackson basics
```java
ObjectMapper mapper = new ObjectMapper();

// Object → JSON
String json = mapper.writeValueAsString(user);
mapper.writerWithDefaultPrettyPrinter().writeValue(System.out, user);

// JSON → Object
User user = mapper.readValue(json, User.class);
List<User> users = mapper.readValue(json,
    new TypeReference<List<User>>() {});
```
```mermaid
flowchart LR
    Java["Java object"] -->|writeValueAsString| JSON["{ \"id\":1, ... }"]
    JSON -->|readValue| Java2["Java object"]
```

---

## The Java class
```java
public class User {
    private long id;
    private String name;
    private String email;
    // getters & setters (or record)
}
```
- Jackson maps by **getters/setters** or **fields** (configurable).
- A **record** works out of the box (component names → properties):
  ```java
  public record User(long id, String name, String email) {}
  ```

---

## Core annotations
| Annotation | Purpose |
|-----------|---------|
| `@JsonProperty("key")` | rename a property |
| `@JsonProperty(access = WRITE_ONLY)` | deserialize only (e.g. passwords) |
| `@JsonIgnore` | skip property |
| `@JsonIgnoreProperties(ignoreUnknown = true)` | tolerate unknown fields |
| `@JsonFormat(pattern = "yyyy-MM-dd")` | date format |
| `@JsonInclude(NON_NULL)` | omit nulls |
| `@JsonAlias("old_name")` | accept alternate input names |
| `@JsonUnwrapped` | flatten nested object |
| `@JsonView` | serialize different views (public vs admin) |

```java
public class Account {
    @JsonProperty("account_id")
    private long id;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @JsonIgnore
    private String internalToken;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String nickname;
}
```

---

## Dates & times
```java
// Register Java Time module (automatic in Spring Boot)
ObjectMapper mapper = new ObjectMapper()
    .registerModule(new JavaTimeModule())
    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
```
- Use `java.time` (`LocalDate`, `Instant`, `OffsetDateTime`).
- Control format per field with `@JsonFormat`.
- Avoid `java.util.Date` in new code.

---

## Deserialization configuration
```java
ObjectMapper mapper = new ObjectMapper()
    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    .enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
```
- `FAIL_ON_UNKNOWN_PROPERTIES=false` tolerates extra fields from evolving APIs.
- Configure **once** and reuse the `ObjectMapper` (it's thread-safe).

---

## Polymorphism
Deserialize into a subtype based on a discriminator:
```java
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Card.class, name = "card"),
    @JsonSubTypes.Type(value = Upi.class, name = "upi"),
})
public sealed interface Payment permits Card, Upi {}
```
Input `{"type":"card", ...}` becomes a `Card`.
```mermaid
flowchart LR
    JSON["{type:'card', number:'...'}"] --> Pin["@JsonTypeInfo type"]
    Pin --> Card["Card instance"]
```

---

## Custom (de)serializers
For unusual formats, register a custom serializer/deserializer:
```java
public class MoneyDeserializer extends JsonDeserializer<Money> {
    @Override
    public Money deserialize(JsonParser p, DeserializationContext ctx)
            throws IOException {
        String[] parts = p.getText().split(" ");
        return new Money(new BigDecimal(parts[0]), parts[1]);
    }
}

@JsonDeserialize(using = MoneyDeserializer.class)
public record Money(BigDecimal amount, String currency) {}
```

---

## Jackson in a web app (Spring)
```java
@RestController
public class UserController {
    @GetMapping("/users/{id}")
    public User get(@PathVariable long id) { return service.find(id); }

    @PostMapping("/users")
    public User create(@RequestBody User user) { return service.save(user); }
}
```
Spring auto-configures `ObjectMapper`; customize via a `Jackson2ObjectMapperBuilder`
or `spring.jackson.*` properties:
```yaml
spring:
  jackson:
    default-property-inclusion: non_null
    serialization:
      write-dates-as-timestamps: false
```

---

## Other libraries
| Library | Notes |
|---------|-------|
| **Jackson** | de-facto standard, feature-rich, Spring default |
| **Gson** | simple, lightweight (Google) |
| **JSON-B / JSON-P** | Jakarta EE standard APIs |
| **Moshi** | Android-focused |

Tree APIs for dynamic JSON:
```java
JsonNode root = mapper.readTree(json);
String name = root.path("user").path("name").asText();
```
Use trees when the schema is unknown or dynamic; use POJOs otherwise.

---

## Security considerations
- **Mass assignment**: never bind request JSON directly to entities with
  privileged fields (`role`, `isAdmin`). Use DTOs + `@JsonProperty(access=READ_ONLY)`.
- **Deserialization attacks**: Jackson with default typing
  (`enableDefaultTyping`, `@JsonTypeInfo`) can be exploited on untrusted input —
  avoid polymorphic deserialization from untrusted sources.
- **Sensitive data**: use `@JsonIgnore` / `WRITE_ONLY` on secrets, and
  `@JsonView` to expose different shapes per audience.
- Limit request body size to prevent memory abuse.

```mermaid
flowchart TD
    Input["Untrusted JSON"] --> Risk{"Bound to entity<br/>with privileged fields?"}
    Risk -->|yes| Attack["Mass-assignment exploit"]
    Risk -->|no| Safe["DTO + explicit mapping"]
```

---

## Common Pitfalls
- Creating a new `ObjectMapper` per request (expensive; not thread-safe to
  reconfigure). Reuse a configured instance.
- Forgetting `JavaTimeModule` → date serialization errors.
- Exposing passwords/internal fields in responses.
- Failing on unknown properties when consuming evolving APIs.
- Deep-binding request JSON onto JPA entities (mass assignment).
- Using default typing on untrusted input (deserialization exploit).
- Ignoring null handling (`@JsonInclude`) bloat.

## Revision Points
1. `ObjectMapper` converts between Java objects and JSON; reuse one instance.
2. Records and getters/setters map automatically.
3. Annotations control naming, inclusion, access, and formats.
4. Register `JavaTimeModule` for `java.time`; disable timestamp output.
5. Use `@JsonTypeInfo` for polymorphism (careful with untrusted input).
6. Bind to DTOs, hide sensitive fields, and validate to prevent mass assignment.

## Practice Exercises

1. **Basic — Serialize a record.** With `record User(long id, String name, String email)`, call `mapper.writeValueAsString(new User(1,"Arjun","a@x.com"))`. Expected: `{"id":1,"name":"Arjun","email":"a@x.com"}`.
2. **Intermediate — Hide and tolerate.** Mark `password` `WRITE_ONLY` and set `FAIL_ON_UNKNOWN_PROPERTIES=false`; parse `{"id":2,"name":"Mia","password":"s3cret","extra":1}`. Expected: an object whose serialized form omits `password` and `extra`.
3. **Challenge — Polymorphic payment.** Using `@JsonTypeInfo(property="type")` with subtypes `card`/`upi`, parse `{"type":"upi","vpa":"x@y"}`. Expected: a `Upi` instance; an unknown `type` fails with a clear error.
