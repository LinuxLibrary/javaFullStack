# 13 - Testing Spring Boot Applications — Practice

Source: [13 - Testing Spring Boot Applications](../../spring/notes/13-testing.md)

## Practice Exercises

1. **Basic — WebMvcTest controller.** Write `@WebMvcTest(ProductController.class)` mocking `ProductService.findById(1L)` to return `new Product(1L,"Pen",10)`. Perform `GET /api/products/1`.
Expected output: `200 OK` and `jsonPath("$.name").value("Pen")`.

2. **Intermediate — DataJpaTest repository.** Under `@DataJpaTest`, persist two products via `TestEntityManager`, then call `repo.findByName("Pen")`.
Expected: exactly one match is returned with the persisted price; the test rolls back.

3. **Challenge — Testcontainers integration.** Boot `@SpringBootTest` against a `PostgreSQLContainer` wired through `@DynamicPropertySource`; POST an order, then GET it back.
Expected: `201 CREATED`, then a GET returns the same order from real Postgres.
