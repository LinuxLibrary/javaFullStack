# 09 - Query Performance, Schema Migrations & Data Modeling

## Overview
Correct SQL is table stakes; **fast, evolvable, well-modeled** SQL is what
matters at scale. This note covers query tuning (indexes, `EXPLAIN`, N+1),
pagination, schema evolution with **migrations** (Flyway/Liquibase), and
practical data-modeling decisions (keys, constraints, soft deletes, auditing).

## Why it matters
- A missing index turns a 10ms query into a 10s full scan.
- Untracked schema changes cause "works on my machine" failures in production.
- Poor modeling creates data anomalies and painful migrations later.

---

## The performance mental model
```mermaid
flowchart TD
    Slow["Slow query?"] --> Explain["Run EXPLAIN"]
    Explain --> Scan{"Full scan?"}
    Scan -->|yes| Index["Add/repair index"]
    Scan -->|no| Rows{"Examining too many rows?"}
    Rows -->|yes| Rewrite["Rewrite query / composite index"]
    Rows -->|no| N1{"Many repeated queries? (N+1)"}
    N1 -->|yes| Batch["Batch / join / eager fetch"]
    N1 -->|no| Cache["Cache / denormalize / paginate"]
```

---

## Indexing rules of thumb
- Index columns used in `WHERE`, `JOIN`, `ORDER BY`, `GROUP BY`.
- **Composite** indexes serve the **leftmost prefix**: `(a, b, c)` helps
  `a`, `a+b`, `a+b+c` — not `b` alone.
- Put the most selective / equality columns first; range column last.
- Avoid functions on indexed columns: `WHERE YEAR(d)=2024` defeats the index →
  use `WHERE d >= '2024-01-01' AND d < '2025-01-01'`.
- Too many indexes slow writes (each insert/update maintains them).
- Covering index: include all selected columns so the query reads only the
  index (`Using index` in `EXPLAIN`).

```sql
-- Composite index
CREATE INDEX idx_customer_date ON orders(customer_id, created_at);

-- Benefits: WHERE customer_id = ?  AND  ORDER BY created_at
SELECT * FROM orders
WHERE customer_id = 42
ORDER BY created_at DESC
LIMIT 20;   -- index-only for the filter+sort
```

```mermaid
flowchart LR
    Idx["INDEX (customer_id, created_at)"] --> Q1["WHERE customer_id = ? ✅"]
    Idx --> Q2["WHERE customer_id=? ORDER BY created_at ✅"]
    Idx --> Q3["WHERE created_at = ? ❌ (not leftmost)"]
```

---

## Reading `EXPLAIN`
| Signal | Meaning | Action |
|--------|---------|--------|
| `type: ALL` | full table scan | add/adjust index |
| `key: NULL` | no index used | check predicates |
| `rows` high | examines many rows | more selective index |
| `Using filesort` | external sort | index the `ORDER BY` |
| `Using temporary` | temp table (grouping) | tune `GROUP BY`/index |
| `Using index` | covering index | good |

`EXPLAIN ANALYZE` (MySQL 8) runs the query and shows real timings.

---

## N+1 query problem
Fetching a list, then querying per item:
```java
List<Order> orders = orderRepo.findAll();          // 1 query
for (Order o : orders) {
    o.getCustomer().getName();                     // +1 query each → N+1
}
```
Fixes:
- **JOIN FETCH / eager load** the relation in one query.
- Batch loading (`WHERE id IN (...)`), or ORM `@BatchSize`.
- JPA: `@EntityGraph`, `JOIN FETCH`, or a projection/DTO query.
- Let SQL do set-based work instead of loops.

```mermaid
flowchart LR
    Bad["1 + N queries"] --> Fix["1 query with JOIN FETCH"]
    Fix --> Fast["Constant query count"]
```

---

## Pagination
```sql
-- Offset pagination (simple, gets slow at deep pages)
SELECT * FROM products ORDER BY id LIMIT 20 OFFSET 4000;

-- Keyset / cursor pagination (fast, stable)
SELECT * FROM products
WHERE id > :lastSeenId
ORDER BY id
LIMIT 20;
```
- Deep `OFFSET` scans and discards rows → slow.
- Keyset pagination uses the index and scales; needs a stable, unique sort key.

---

## Schema migrations
Never hand-edit production schemas. Use **versioned migrations** checked into
source control.

### Flyway
```text
src/main/resources/db/migration/
  V1__create_users.sql
  V2__add_email_index.sql
  V3__add_orders_table.sql
```
```sql
-- V2__add_email_index.sql
CREATE INDEX idx_users_email ON users(email);
```
Applied automatically on startup (Spring Boot); Flyway records applied versions
in a `flyway_schema_history` table.

### Liquibase
Uses XML/YAML/SQL changelogs with changesets; supports rollbacks:
```yaml
databaseChangeLog:
  - changeSet:
      id: 1
      author: arjun
      changes:
        - createTable:
            tableName: users
            columns:
              - column: { name: id, type: bigint, autoIncrement: true,
                          constraints: { primaryKey: true } }
```

```mermaid
flowchart LR
    Dev["Developer adds V3__*.sql"] --> CI["CI applies to staging"]
    CI --> Prod["Deploy applies to prod"]
    Prod --> History["Recorded in schema history"]
```
- Migrations are **forward-only** by convention; keep them small and
  idempotent where possible.
- Never edit an applied migration — add a new one.

---

## Data modeling decisions

### Keys
- Prefer a **surrogate key** (`BIGINT AUTO_INCREMENT`) as PK; keep natural keys
  as `UNIQUE`.
- Avoid exposing sequential PKs publicly (enumeration) — consider UUIDs for
  external IDs.
- Use `UUID` stored as `BINARY(16)` when space matters.

### Constraints enforce truth
```sql
ALTER TABLE orders
  ADD CONSTRAINT fk_orders_customer
  FOREIGN KEY (customer_id) REFERENCES customers(id),
  ADD CONSTRAINT chk_qty CHECK (quantity > 0);
```
Data integrity belongs in the DB, not only in app code.

### Soft deletes
Instead of `DELETE`, set `deleted_at`:
```sql
ALTER TABLE products ADD COLUMN deleted_at TIMESTAMP NULL;
UPDATE products SET deleted_at = NOW() WHERE id = 1;
SELECT * FROM products WHERE deleted_at IS NULL;
```
Trade-offs: preserves history/audit, but every query must filter; indexes should
include the flag. Use partial/functional indexes where supported.

### Audit columns
```sql
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
created_by BIGINT
```

### Normalize vs denormalize
```mermaid
flowchart TD
    Model{"Modeling choice"} --> Norm["Normalize (3NF)<br/>no duplication, write-friendly"]
    Model --> Denorm["Denormalize<br/>read-friendly, duplication"]
    Norm --> OLTP["OLTP transactions"]
    Denorm --> Analytics["Reporting / hot reads (measure first)"]
```
- Start normalized; denormalize **only** with measured read pressure.
- Prefer materialized views / caching over duplicating columns blindly.

---

## Connection & pool tuning
- Pool size relative to DB max connections and app concurrency (HikariCP
  defaults: 10).
- Set query/connection timeouts; fail fast.
- Monitor slow query log:
  ```sql
  SET GLOBAL slow_query_log = 'ON';
  SET GLOBAL long_query_time = 1;   -- seconds
  ```

---

## Common Pitfalls
- `SELECT *` pulling unneeded columns (breaks covering indexes).
- Functions on indexed columns in `WHERE`.
- Deep `OFFSET` pagination.
- Missing indexes on foreign keys / join columns.
- Editing already-applied migrations.
- Over-indexing (write latency, storage).
- Filtering soft-deleted rows inconsistently.
- Ignoring the N+1 problem in ORMs.
- Using `COUNT(*)` for "does any row exist" (use `EXISTS`).

## Revision Points
1. `EXPLAIN` first; eliminate full scans and filesorts.
2. Composite indexes follow leftmost-prefix; keep indexed columns bare in
   `WHERE`.
3. Fix N+1 with joins/batch/eager loading.
4. Prefer keyset pagination over deep offsets.
5. Version schemas with Flyway/Liquibase; never edit applied migrations.
6. Enforce integrity with constraints; model normalized first, denormalize with
   evidence.

## Practice Exercises

1. **Basic — Index the filter+sort.** Add `CREATE INDEX idx_customer_date ON orders(customer_id, created_at);` and `EXPLAIN` a `WHERE customer_id=? ORDER BY created_at DESC LIMIT 20`. Expected: `key: idx_customer_date` and no `Using filesort`.
2. **Intermediate — Keyset vs offset.** Page 21 of 20-row pages: compare `LIMIT 20 OFFSET 400` with `WHERE id > :lastSeenId ORDER BY id LIMIT 20`. Expected: both return rows 401–420, but keyset avoids scanning discarded rows.
3. **Challenge — Add a migration.** Create `V1__create_users.sql` then `V2__add_email_index.sql` (never edit `V1`); let Flyway apply them. Expected: `flyway_schema_history` lists versions `1` and `2`, and `users(email)` is indexed.
