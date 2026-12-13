# 02 - Joins and Relationships

## Overview
Relational databases split data across tables and recombine it with **joins**.
Understanding inner/outer/cross joins and relationship cardinality is essential
for correct queries and schema design.

## Why it matters
- Normalized schemas require joins to reconstruct objects.
- Wrong join type silently drops or duplicates rows.
- ORMs generate joins from entity relationships.

## Diagram — Join types
```mermaid
flowchart TB
    subgraph Inner["INNER JOIN"]
        I["only matching rows"]
    end
    subgraph Left["LEFT JOIN"]
        L["all left + matching right"]
    end
    subgraph Right["RIGHT JOIN"]
        R["all right + matching left"]
    end
    subgraph Full["FULL OUTER JOIN"]
        F["all rows from both"]
    end
```

## Sample schema
```sql
CREATE TABLE customer (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100)
);

CREATE TABLE orders (
    id BIGINT PRIMARY KEY,
    customer_id BIGINT,
    total DECIMAL(10,2),
    FOREIGN KEY (customer_id) REFERENCES customer(id)
);
```

## INNER JOIN
Returns only rows with matches in **both** tables.
```sql
SELECT c.name, o.total
  FROM customer c
  INNER JOIN orders o ON o.customer_id = c.id;
```

## LEFT JOIN
All customers, plus orders where they exist (NULL otherwise). Great for "who has
not ordered".
```sql
SELECT c.name, o.total
  FROM customer c
  LEFT JOIN orders o ON o.customer_id = c.id;

SELECT c.name
  FROM customer c
  LEFT JOIN orders o ON o.customer_id = c.id
 WHERE o.id IS NULL;        -- customers with no orders
```

## RIGHT JOIN & FULL OUTER JOIN
```sql
-- all orders even without a customer
SELECT c.name, o.total
  FROM customer c
 RIGHT JOIN orders o ON o.customer_id = c.id;

-- everything from both sides
SELECT c.name, o.total
  FROM customer c
  FULL OUTER JOIN orders o ON o.customer_id = c.id;
```
Note: MySQL lacks `FULL OUTER JOIN` — emulate with `UNION` of left + right.

## CROSS JOIN
Cartesian product (every row × every row).
```sql
SELECT c.name, p.name
  FROM customer c
 CROSS JOIN product p;
```

## SELF JOIN
Join a table to itself (hierarchies, comparisons).
```sql
SELECT e.name AS employee, m.name AS manager
  FROM employee e
  LEFT JOIN employee m ON e.manager_id = m.id;
```

## Cardinality & relationship tables
```mermaid
erDiagram
    CUSTOMER ||--o{ ORDERS : places
    ORDERS ||--|{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : "appears in"
    CUSTOMER {
        bigint id PK
        string name
    }
    ORDERS {
        bigint id PK
        bigint customer_id FK
    }
    ORDER_ITEM {
        bigint order_id FK
        bigint product_id FK
        int qty
    }
    PRODUCT {
        bigint id PK
        string name
    }
```

- One-to-many: `orders.customer_id` → `customer.id`.
- Many-to-many: join table (`order_item`) with two FKs.

## Joins + aggregation
```sql
SELECT c.name, COUNT(o.id) AS order_count, SUM(o.total) AS spent
  FROM customer c
  LEFT JOIN orders o ON o.customer_id = c.id
 GROUP BY c.id, c.name
 ORDER BY spent DESC;
```

## Join performance tips
- Index foreign-key columns.
- Join on indexed, selective columns.
- Filter early (`WHERE`) to reduce rows.
- Avoid functions on indexed columns (`WHERE YEAR(created_at) = 2026` disables
  the index — use a range).

## Common Pitfalls
- Using `INNER JOIN` when you need `LEFT JOIN` (drops unmatched rows).
- Duplicate rows from one-to-many joins before aggregating.
- Missing join condition → accidental cross join.
- Aggregating after join without `DISTINCT`/proper grouping.
- Assuming join order is fixed (the optimizer decides).

## Revision Points
1. INNER = matches only; LEFT/RIGHT = preserve one side; FULL = both.
2. `LEFT JOIN ... WHERE right IS NULL` finds missing relationships.
3. Many-to-many uses a junction table.
4. Index foreign keys used in joins.
5. Aggregations after joins need careful grouping.

## Practice Exercises

```sql
-- customer(id,name): (1,'Arjun'),(2,'Mia'),(3,'Zara')
-- orders(id,customer_id,total): (10,1,99.5),(11,1,20.0),(12,2,15.0)
```
1. **Basic — Inner join.** `SELECT c.name, o.total FROM customer c JOIN orders o ON o.customer_id=c.id;` Expected: `Arjun|99.5`, `Arjun|20.0`, `Mia|15.0` (3 rows).
2. **Intermediate — Customers without orders.** `SELECT c.name FROM customer c LEFT JOIN orders o ON o.customer_id=c.id WHERE o.id IS NULL;` Expected: `Zara`.
3. **Challenge — Spend per customer.** `SELECT c.name, COUNT(o.id) n, COALESCE(SUM(o.total),0) spent FROM customer c LEFT JOIN orders o ON o.customer_id=c.id GROUP BY c.id,c.name;` Expected: `Arjun|2|119.5`, `Mia|1|15.0`, `Zara|0|0`.
