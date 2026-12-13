# 05 - Spring Data JPA & Hibernate — Practice

Source: [05 - Spring Data JPA & Hibernate](../../spring/notes/05-spring-data-jpa.md)

## Practice Exercises

1. **Basic — Entity and repository CRUD.** Create a `Product` entity (`id`, `name`, `price`) and `ProductRepository extends JpaRepository<Product,Long>`. Save one product and fetch it by id.
   ```java
   repo.save(new Product(null, "Pen", new BigDecimal("10.00")));
   repo.findById(1L).map(Product::getName);
   ```
   Expected output: `Optional["Pen"]`.

2. **Intermediate — Derived query.** Add `List<Product> findByNameContainingIgnoreCase(String name)` and `List<Product> findByPriceGreaterThan(BigDecimal min)` to the repository. Query for `"pen"` and min price `5.00`. Expected: the saved "Pen" is returned by both queries.

3. **Challenge — Fix an N+1 fetch.** Model `Order` (`@ManyToOne(fetch=LAZY) Customer`). Write a JPQL query using `JOIN FETCH` to load orders with customers in one query, and expose `GET /api/orders` returning DTOs. Expected: one select (no per-order customer query) and a JSON list of orders with customer names.
