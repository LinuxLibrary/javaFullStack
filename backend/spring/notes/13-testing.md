# 13 - Testing Spring Boot Applications

## Overview
Spring Boot testing ranges from fast **unit tests** (JUnit + Mockito) to
**slice tests** (`@WebMvcTest`, `@DataJpaTest`) and full **integration tests**
(`@SpringBootTest`). Choose the smallest context that verifies behavior.

## Diagram — Test strategy (pyramid)
```mermaid
flowchart TB
    E2E["@SpringBootTest + Testcontainers (few)"] --> Slice["@WebMvcTest / @DataJpaTest (some)"]
    Slice --> Unit["Plain JUnit + Mockito (many)"]
```

## Test slices
| Annotation | Loads | Use |
|------------|-------|-----|
| `@SpringBootTest` | Full context | Integration |
| `@WebMvcTest` | MVC layer only | Controllers |
| `@DataJpaTest` | JPA + embedded DB | Repositories |
| `@JsonTest` | JSON serialization | DTOs |
| `@RestClientTest` | REST client | External calls |
| (none) | Nothing | Pure unit |

## Unit test with Mockito
```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository repo;
    @Mock PaymentGateway gateway;
    @InjectMocks OrderService service;

    @Test
    void placesOrder() {
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order o = service.place(new OrderRequest(1L, 2));

        assertNotNull(o);
        verify(gateway).charge(o.getTotal());
    }
}
```

## Controller test with `@WebMvcTest`
```java
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired MockMvc mvc;
    @MockBean ProductService service;

    @Test
    void returnsProduct() throws Exception {
        when(service.findById(1L)).thenReturn(new Product(1L, "Pen", 10));

        mvc.perform(get("/api/products/1"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.name").value("Pen"));
    }
}
```

## Repository test with `@DataJpaTest`
```java
@DataJpaTest
class ProductRepositoryTest {

    @Autowired ProductRepository repo;
    @Autowired TestEntityManager em;

    @Test
    void findsByName() {
        em.persist(new Product("Pen", BigDecimal.TEN));
        Optional<Product> found = repo.findByName("Pen");
        assertTrue(found.isPresent());
    }
}
```
- Uses an embedded DB (H2) by default.
- `@AutoConfigureTestDatabase(replace = NONE)` to use a real DB.

## Integration test with `@SpringBootTest`
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderApiIT {

    @Autowired TestRestTemplate rest;

    @Test
    void createsOrder() {
        var res = rest.postForEntity("/api/orders",
            new OrderRequest(1L, 1), Order.class);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
    }
}
```

## Testcontainers (real DB/queue)
```java
@Testcontainers
@SpringBootTest
class DatabaseIT {

    @Container
    static PostgreSQLContainer<?> pg =
        new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", pg::getJdbcUrl);
        r.add("spring.datasource.username", pg::getUsername);
        r.add("spring.datasource.password", pg::getPassword);
    }
}
```

## Security tests
```java
@Test
@WithMockUser(roles = "ADMIN")
void adminCanDelete() throws Exception {
    mvc.perform(delete("/api/users/1")).andExpect(status().isNoContent());
}

@Test
@WithMockUser(roles = "USER")
void userCannotDelete() throws Exception {
    mvc.perform(delete("/api/users/1")).andExpect(status().isForbidden());
}
```

## MockMvc key methods
```java
mvc.perform(get("/api/products")
        .param("page", "0")
        .accept(MediaType.APPLICATION_JSON))
   .andExpect(status().isOk())
   .andExpect(content().contentType(MediaType.APPLICATION_JSON))
   .andExpect(jsonPath("$[0].name").exists())
   .andDo(print());
```

## Common Pitfalls
- Using `@SpringBootTest` for everything (slow).
- Mocking the class under test.
- Testing implementation details rather than behavior.
- Shared mutable test state across tests.
- Not cleaning the DB between integration tests.
- Hardcoded ports/time → flaky tests (use random ports, Awaitility).

## Revision Points
1. Test pyramid: many unit, some slice, few integration.
2. `@WebMvcTest` for controllers, `@DataJpaTest` for repositories.
3. `MockMvc` verifies HTTP behavior.
4. Testcontainers for realistic DB tests.
5. `@WithMockUser` for security tests.

## Practice Exercises

1. **Basic — WebMvcTest controller.** Write `@WebMvcTest(ProductController.class)` mocking `ProductService.findById(1L)` to return `new Product(1L,"Pen",10)`. Perform `GET /api/products/1`.
Expected output: `200 OK` and `jsonPath("$.name").value("Pen")`.

2. **Intermediate — DataJpaTest repository.** Under `@DataJpaTest`, persist two products via `TestEntityManager`, then call `repo.findByName("Pen")`.
Expected: exactly one match is returned with the persisted price; the test rolls back.

3. **Challenge — Testcontainers integration.** Boot `@SpringBootTest` against a `PostgreSQLContainer` wired through `@DynamicPropertySource`; POST an order, then GET it back.
Expected: `201 CREATED`, then a GET returns the same order from real Postgres.
