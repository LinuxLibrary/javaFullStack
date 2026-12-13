# 17 - Reducing Boilerplate: Lombok & MapStruct

## Overview
Two libraries eliminate most repetitive Java code in Spring projects:
**Lombok** generates getters/setters/constructors/builders via annotations and
**MapStruct** generates type-safe bean mappers at compile time. Both use
annotation processors, so their output exists only in the compiled `.class`
files — zero runtime reflection cost.

## Why it matters
- Lombok removes hundreds of lines of accessors and constructors.
- MapStruct replaces error-prone manual mapping and reflection-based mappers.
- Compile-time generation is faster and safer than runtime reflection.

---

## Lombok

### Setup
Maven:
```xml
<dependency>
  <groupId>org.projectlombok</groupId>
  <artifactId>lombok</artifactId>
  <optional>true</optional>
</dependency>
```
Gradle:
```kotlin
compileOnly("org.projectlombok:lombok")
annotationProcessor("org.projectlombok:lombok")
```
Most IDEs need the Lombok plugin for editor support.

### Common annotations
| Annotation | Generates |
|-----------|-----------|
| `@Getter` / `@Setter` | accessors |
| `@ToString` | `toString()` |
| `@EqualsAndHashCode` | `equals`/`hashCode` |
| `@NoArgsConstructor` | no-arg ctor |
| `@AllArgsConstructor` | all-args ctor |
| `@RequiredArgsConstructor` | ctor for `final`/`@NonNull` fields |
| `@Data` | getters+setters+toString+equals+hashCode+required ctor |
| `@Value` | immutable (`@Data` for immutable) |
| `@Builder` | builder pattern |
| `@Slf4j` | `log` field (`Logger`) |
| `@NonNull` | null check on params |

```java
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private Long id;
    private String name;
}

User u = User.builder().name("Alice").build();
```

### Constructor injection (the Spring idiom)
```java
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repo;   // injected via generated ctor
    private final EmailService email;
}
```
Lombok generates the constructor, so you skip `@Autowired`.

```mermaid
flowchart LR
    Anno["@RequiredArgsConstructor"] --> Ctor["Generated ctor with final fields"]
    Ctor --> Spring["Spring injects dependencies"]
```

### `@Slf4j`
```java
@Slf4j
@Service
public class PaymentService {
    public void pay() {
        log.info("Paying…");
        log.debug("details {}", detail);
    }
}
```

---

## MapStruct

### The problem
Mapping between layers (entity ↔ DTO) by hand is verbose and bug-prone:
```java
UserDto dto = new UserDto();
dto.setId(entity.getId());
dto.setFullName(entity.getFirstName() + " " + entity.getLastName());
// ... dozens of fields
```

### Setup
```xml
<dependency>
  <groupId>org.mapstruct</groupId>
  <artifactId>mapstruct</artifactId>
  <version>1.5.5.Final</version>
</dependency>
<!-- annotation processor -->
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-compiler-plugin</artifactId>
  <configuration>
    <annotationProcessorPaths>
      <path><groupId>org.mapstruct</groupId>
        <artifactId>mapstruct-processor</artifactId>
        <version>1.5.5.Final</version></path>
      <path><groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId><version>1.18.30</version></path>
    </annotationProcessorPaths>
  </configuration>
</plugin>
```
> When using both, list Lombok **and** MapStruct processors; order matters for
> binding.

### A mapper
```java
@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User entity);
    User toEntity(UserDto dto);

    List<UserDto> toDtoList(List<User> users);

    @Mapping(source = "firstName", target = "givenName")
    @Mapping(target = "fullName", expression = "java(e.getFirst() + ' ' + e.getLast())")
    @Mapping(target = "id", ignore = true)
    UserDto toDtoCustom(User e);
}
```
`componentModel = "spring"` makes the generated mapper a Spring bean you can
inject:
```java
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper mapper;
    public UserDto get(long id) {
        return mapper.toDto(repo.findById(id).orElseThrow());
    }
}
```

```mermaid
flowchart LR
    Entity["User entity"] -->|toDto| DTO["UserDto"]
    DTO -->|toEntity| Entity
    Mapper["MapStruct (generated impl)"] -.implements.- This["UserMapper"]
```

### Nested & collection mapping
```java
@Mapping(source = "address.city", target = "city")
@Mapping(source = "orders", target = "orderDtos")
UserDto toDto(User user);
```
MapStruct auto-maps same-named fields, nested paths, and collections; unmatched
targets are flagged at **compile time** (unlike reflection mappers).

### Custom converters
```java
@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(source = "role", target = "role", qualifiedByName = "roleToString")
    UserDto toDto(User u);

    @Named("roleToString")
    default String roleToString(Role r) { return r.name().toLowerCase(); }
}
```

---

## Lombok vs MapStruct
| Aspect | Lombok | MapStruct |
|--------|--------|-----------|
| Generates | accessors, ctors, builders, loggers | object mappers |
| Solves | class boilerplate | layer-to-layer mapping |
| Runtime cost | none (compile-time) | none (compile-time) |
| Typical use | entities/DTOs | DTO ↔ entity conversions |

---

## Important caveats
```mermaid
flowchart TD
    Lombok["Lombok @Data"] --> Eq["equals/hashCode on all fields"]
    Eq --> JPA{"JPA entity?"}
    JPA -->|yes| Danger["Lazy-loading + identity bugs ⚠️"]
```

- **JPA entities**: avoid `@Data`/`@EqualsAndHashCode` on entities — generated
  `equals` touching lazy associations can trigger loads or `StackOverflow`
  with bidirectional relations. Use `@Getter/@Setter` and override equals by id.
- **`@Builder` + JPA**: add `@NoArgsConstructor @AllArgsConstructor` for
  Hibernate.
- **Lombok in tests/annotation processors**: ensure IDE annotation processing is
  enabled; otherwise code "doesn't compile."
- **MapStruct + Lombok**: processors must be configured together (Lombok runs
  first so MapStruct sees generated getters/setters).
- **`@Value`** makes fields final — incompatible with JPA entities.

## Common Pitfalls
- `@Data` on JPA entities (equals/hashCode/toString on lazy fields).
- Forgetting the annotation processor (compile errors / no generated code).
- MapStruct `componentModel` not set → mapper not a Spring bean.
- Unmatched target properties silently null (enable
  `unmappedTargetPolicy = ReportingPolicy.ERROR` to catch).
- Bidirectional entity mapping causing recursion in MapStruct (use `@Mapping`
  ignore or `@Context` cycle detection).
- Overusing Lombok hides important logic; keep behavior explicit where it
  matters.

## Revision Points
1. Lombok generates boilerplate at compile time (no runtime cost).
2. `@RequiredArgsConstructor` is the clean way to do constructor injection.
3. `@Data`/`@EqualsAndHashCode` are risky on JPA entities.
4. MapStruct generates type-safe mappers; mismatches fail at compile time.
5. `componentModel = "spring"` makes mappers injectable beans.
6. Configure Lombok + MapStruct processors together and check unmapped targets.

## Practice Exercises

1. **Basic — Lombok builder.** Annotate `User` with `@Builder`, `@Getter`, `@AllArgsConstructor`, `@NoArgsConstructor` and create `User.builder().name("Alice").build()`.
Expected output: `user.getName()` returns `"Alice"`.

2. **Intermediate — MapStruct mapper.** Create `@Mapper(componentModel="spring") interface UserMapper` mapping `User`↔`UserDto`, and inject it via `@RequiredArgsConstructor`.
Expected: `mapper.toDto(entity)` produces the DTO and the mapper is an injectable Spring bean.

3. **Challenge — JPA-safe mapping.** Convert an entity that used `@Data` (lazy-load `equals` bugs) to `@Getter/@Setter`, then add `@Mapping(source="address.city", target="city")`.
Expected: no `LazyInitializationException` and `dto.getCity()` is populated.
