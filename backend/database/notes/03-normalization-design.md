# 03 - Normalization & Database Design

## Overview
Normalization organizes tables to reduce redundancy and prevent update
anomalies. The normal forms (1NF, 2NF, 3NF, BCNF) are progressive rules.
Denormalization intentionally reverses some of this for read performance.

## Why it matters
- Bad schema design causes data inconsistency and expensive migrations.
- Normalization is a standard interview topic.
- Real systems balance normalization with performance.

## Diagram — Normal forms progression
```mermaid
flowchart LR
    UNF["Unnormalized"] --> NF1["1NF<br/>atomic values"]
    NF1 --> NF2["2NF<br/>no partial dependency"]
    NF2 --> NF3["3NF<br/>no transitive dependency"]
    NF3 --> BCNF["BCNF<br/>every determinant is a candidate key"]
```

## 1NF — Atomic values
- Each column holds a single, indivisible value.
- No repeating groups or arrays.

Bad:
| id | name | phones |
|----|------|--------|
| 1 | Arjun | 111, 222 |

Good:
| id | name | phone |
|----|------|-------|
| 1 | Arjun | 111 |
| 1 | Arjun | 222 |

Better: separate `customer_phone` table.

## 2NF — No partial dependency
- Must be in 1NF.
- Every non-key attribute depends on the **whole** composite primary key.

Bad (composite key `order_id, product_id`): `product_name` depends only on
`product_id`.
Fix: move `product_name` to a `product` table.

## 3NF — No transitive dependency
- Must be in 2NF.
- Non-key attributes must not depend on other non-key attributes.

Bad: `employee(id, name, dept_id, dept_name)` — `dept_name` depends on
`dept_id`, not directly on `id`.
Fix: `department(dept_id, dept_name)`.

## BCNF
- Stronger than 3NF: every determinant is a candidate key.
- Handles certain anomalies 3NF misses (rare overlapping candidate keys).

## Example — normalized schema
```mermaid
erDiagram
    CUSTOMER ||--o{ ORDERS : places
    ORDERS ||--|{ ORDER_LINE : has
    PRODUCT ||--o{ ORDER_LINE : included
    CUSTOMER {
        bigint id PK
        string name
        string email
    }
    ORDERS {
        bigint id PK
        bigint customer_id FK
        date ordered_at
    }
    ORDER_LINE {
        bigint order_id FK
        bigint product_id FK
        int qty
    }
    PRODUCT {
        bigint id PK
        string name
        decimal price
    }
```

## Anomalies normalization prevents
| Anomaly | Example |
|---------|---------|
| Insert | Cannot add a product without an order |
| Update | Changing a product name in many rows |
| Delete | Deleting the last order deletes product info |

## Denormalization
Intentionally duplicating data for performance:
- Caching derived totals (`order.total`).
- Storing `customer_name` on `orders` for fast reports.
- Read models / materialized views.
Trade-off: faster reads, but must keep copies consistent.

## Practical design guidelines
- Choose a stable primary key (surrogate `BIGINT` or `UUID`).
- Enforce integrity with FK constraints.
- Add indexes on foreign keys and frequent filters.
- Use appropriate data types (avoid over-wide `VARCHAR`).
- Name consistently (`snake_case`), use singular table names or a consistent
  convention.
- Add `created_at` / `updated_at` timestamps.

## Data types (common)
| Category | Types |
|----------|-------|
| Integer | `TINYINT`, `INT`, `BIGINT` |
| Decimal | `DECIMAL(p,s)` (money), `FLOAT`/`DOUBLE` (approx) |
| Text | `VARCHAR(n)`, `TEXT` |
| Date/Time | `DATE`, `TIME`, `TIMESTAMP` |
| Binary | `BLOB` |
| JSON | `JSON` (MySQL/Postgres) |

## Common Pitfalls
- Storing multiple values in one column (violates 1NF).
- Using `FLOAT` for money (rounding errors) — use `DECIMAL`.
- No foreign keys "for flexibility" → orphaned rows.
- Over-normalizing into too many tiny tables.
- Denormalizing without a sync strategy.

## Revision Points
1. 1NF = atomic, 2NF = full dependency, 3NF = no transitive dependency.
2. Normalization reduces redundancy and anomalies.
3. Denormalize deliberately for read performance.
4. Surrogate keys + FK constraints are best practice.
5. Pick precise data types (especially for money).

## Practice Exercises

1. **Basic — Reach 1NF.** Given `customer(id, name, phones)` with `phones='111, 222'`, split it into two `(id, name, phone)` rows or a `customer_phone` table. Expected: no multi-valued cell; `(1,'Arjun','111')`, `(1,'Arjun','222')`.
2. **Intermediate — Remove partial dependency (2NF).** In `order_line(order_id, product_id, product_name)` where `product_name` depends only on `product_id`, move it to `product(id, name)`. Expected: `order_line(order_id, product_id, qty)` + `product`.
3. **Challenge — Remove transitive dependency (3NF).** Decompose `employee(id, name, dept_id, dept_name)` into `employee(id, name, dept_id)` and `department(dept_id, dept_name)`. Expected: no non-key attribute depends on another non-key attribute.
