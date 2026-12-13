# 05 - Spring Data JPA & Hibernate

## Overview
Spring Data JPA builds on JPA/Hibernate to reduce data-access boilerplate. You
define repository interfaces and Spring generates implementations. Entities map
Java objects to tables; JPQL/HQL and derived queries express operations.

## Why it matters
- Persistence is central to backend apps.
- Derived query methods eliminate hand-written DAO code.
- Understanding entities, relationships, and fetching prevents N+1 and
  lazy-loading bugs.

## Diagram — Layered data access
```mermaid
flowchart LR
    Controller --> Service --> Repo["Repository interface"]
    Repo -->|Spring Data proxy| Impl["Generated implementation"]
    Impl --> JPA["JPA / Hibernate"]
    JPA --> DB[(Database)]
```

## Entity
```java
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private Status status;

    @CreationTimestamp
    private Instant createdAt;

    // getters/setters or Lombok @Getter @Setter
}
```

## Repository
```java
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);

    Optional<Product> findByName(String name);

    @Query("SELECT p FROM Product p WHERE p.price > :min")
    List<Product> findExpensive(@Param("min") BigDecimal min);

    @Modifying
    @Query("UPDATE Product p SET p.price = p.price * 0.9 WHERE p.id = :id")
    int applyDiscount(@Param("id") Long id);

    boolean existsByName(String name);
    long countByStatus(Status status);
}
```

### Repository hierarchy
```mermaid
flowchart TD
    Repo["Repository<T,ID>"] --> Crud["CrudRepository"]
    Crud --> Paging["PagingAndSortingRepository"]
    Paging --> Jpa["JpaRepository"]
    Jpa --> Custom["Your repository interface"]
```

## Derived query keywords
| Keyword | Example |
|---------|---------|
| `findBy` | `findByEmail` |
| `And` / `Or` | `findByNameAndStatus` |
| `Containing` | `findByNameContaining` |
| `Between` | `findByPriceBetween` |
| `LessThan` / `GreaterThan` | `findByPriceGreaterThan` |
| `OrderBy` | `findByStatusOrderByPriceDesc` |
| `Top` / `First` | `findTop5ByOrderByPriceDesc` |
| `Exists` | `existsByEmail` |
| `Delete` | `deleteByStatus` |

## Relationships
```java
@Entity
public class Order {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
               orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
}

@Entity
public class OrderItem {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
```

### Relationship types
| Annotation | Example |
|------------|---------|
| `@OneToOne` | User ↔ Profile |
| `@OneToMany` | Customer → Orders |
| `@ManyToOne` | Order → Customer |
| `@ManyToMany` | Student ↔ Course (needs join table) |

### Owning side
- The side with the foreign key (`@JoinColumn`) owns the relationship.
- `mappedBy` marks the inverse side.

## Fetching strategies
| Strategy | Behavior |
|----------|----------|
| `EAGER` | Load immediately |
| `LAZY` | Load on access (default for collections) |

### The N+1 problem
```mermaid
sequenceDiagram
    participant S as Service
    participant DB
    S->>DB: SELECT orders (1 query)
    loop each order
        S->>DB: SELECT customer (N queries)
    end
```
Fix with `JOIN FETCH`:
```java
@Query("SELECT o FROM Order o JOIN FETCH o.customer")
List<Order> findAllWithCustomer();
```
Or `@EntityGraph(attributePaths = "customer")`.

## Transactions
```java
@Service
public class OrderService {
    @Transactional
    public Order placeOrder(OrderRequest req) {
        // all-or-nothing
    }

    @Transactional(readOnly = true)
    public Order get(Long id) { return repo.findById(id).orElseThrow(); }
}
```
- `@Transactional` on public service methods.
- `readOnly = true` hints the DB/ORM for optimization.
- Roll back on runtime exceptions by default.

## Auditing
```java
@EntityListeners(AuditingEntityListener.class)
public class BaseEntity {
    @CreatedDate private Instant createdAt;
    @LastModifiedDate private Instant updatedAt;
}
```

## Common Pitfalls
- N+1 queries from lazy relationships.
- `LazyInitializationException` after the session closes (serializing entities
  outside a transaction). Use DTOs.
- `@Transactional` on private methods (ignored by proxies).
- Calling repository methods from within the same bean bypassing the proxy.
- Using `ddl-auto=update` in production (use Flyway/Liquibase).
- Bidirectional `toString()` → infinite recursion (use `@ToString.Exclude`).

## Revision Points
1. `@Entity` maps to a table; `@Id` is the PK.
2. `JpaRepository` gives CRUD + pagination.
3. Derived queries + `@Query` cover most needs.
4. Prefer LAZY + JOIN FETCH to avoid N+1.
5. Use `@Transactional` on service methods.

## Practice Exercises

1. **Basic — Entity and repository CRUD.** Create a `Product` entity (`id`, `name`, `price`) and `ProductRepository extends JpaRepository<Product,Long>`. Save one product and fetch it by id.
   ```java
   repo.save(new Product(null, "Pen", new BigDecimal("10.00")));
   repo.findById(1L).map(Product::getName);
   ```
   Expected output: `Optional["Pen"]`.

2. **Intermediate — Derived query.** Add `List<Product> findByNameContainingIgnoreCase(String name)` and `List<Product> findByPriceGreaterThan(BigDecimal min)` to the repository. Query for `"pen"` and min price `5.00`. Expected: the saved "Pen" is returned by both queries.

3. **Challenge — Fix an N+1 fetch.** Model `Order` (`@ManyToOne(fetch=LAZY) Customer`). Write a JPQL query using `JOIN FETCH` to load orders with customers in one query, and expose `GET /api/orders` returning DTOs. Expected: one select (no per-order customer query) and a JSON list of orders with customer names.
