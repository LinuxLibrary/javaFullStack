# 17 - Reducing Boilerplate: Lombok & MapStruct — Practice

Source: [17 - Reducing Boilerplate: Lombok & MapStruct](../../spring/notes/17-lombok-mapstruct.md)

## Practice Exercises

1. **Basic — Lombok builder.** Annotate `User` with `@Builder`, `@Getter`, `@AllArgsConstructor`, `@NoArgsConstructor` and create `User.builder().name("Alice").build()`.
Expected output: `user.getName()` returns `"Alice"`.

2. **Intermediate — MapStruct mapper.** Create `@Mapper(componentModel="spring") interface UserMapper` mapping `User`↔`UserDto`, and inject it via `@RequiredArgsConstructor`.
Expected: `mapper.toDto(entity)` produces the DTO and the mapper is an injectable Spring bean.

3. **Challenge — JPA-safe mapping.** Convert an entity that used `@Data` (lazy-load `equals` bugs) to `@Getter/@Setter`, then add `@Mapping(source="address.city", target="city")`.
Expected: no `LazyInitializationException` and `dto.getCity()` is populated.
