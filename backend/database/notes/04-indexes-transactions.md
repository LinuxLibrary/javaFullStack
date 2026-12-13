# 04 - Indexes, Transactions and Concurrency

## Overview
**Indexes** speed up lookups at the cost of write overhead and storage.
**Transactions** group operations into atomic units with ACID guarantees.
**Isolation levels** trade consistency for concurrency.

## Why it matters
- Missing indexes cause slow queries; too many slow down writes.
- Transactions prevent partial updates and lost data.
- Isolation-level bugs (dirty/non-repeatable reads, phantoms) appear in
  production.

## Diagram — B-tree index lookup
```mermaid
flowchart TD
    Root["Root node"] --> N1["Internal node"]
    Root --> N2["Internal node"]
    N1 --> L1["Leaf: 10, 20"]
    N1 --> L2["Leaf: 30, 40"]
    N2 --> L3["Leaf: 50, 60"]
    N2 --> L4["Leaf: 70, 80"]
    L1 -.->|"pointer"| Row1["Row data"]
```
An index is a sorted data structure (usually a B-tree) mapping keys to rows,
turning O(n) scans into O(log n) lookups.

## Index types
| Type | Purpose |
|------|---------|
| Primary key | Unique, clustered in many engines |
| Unique | Enforces uniqueness |
| Composite | Multiple columns (order matters) |
| Full-text | Text search |
| Partial/filtered | Index a subset of rows |
| Hash | Equality lookups |

## Creating indexes
```sql
CREATE INDEX idx_customer_email ON customer(email);
CREATE UNIQUE INDEX ux_username ON app_user(username);
CREATE INDEX idx_orders_customer_created
    ON orders(customer_id, created_at);

DROP INDEX idx_customer_email ON customer;
```

## When indexes help
- Columns in `WHERE`, `JOIN`, `ORDER BY`, `GROUP BY`.
- High-selectivity columns.
- Foreign keys.

## When indexes hurt
- Tables with heavy writes (each write updates indexes).
- Low-selectivity columns (e.g., `gender`).
- Very small tables.

## Composite index rule
The **leftmost prefix** matters:
```sql
CREATE INDEX idx_a_b_c ON t(a, b, c);
-- uses index: (a), (a,b), (a,b,c)
-- does NOT use index efficiently: (b), (c), (b,c)
```

## Query plan
```sql
EXPLAIN SELECT * FROM customer WHERE email = 'a@b.com';
```
Look for `type`, `key`, `rows`, and `Extra` (e.g., `Using index`,
`Using filesort`).

## Transactions & ACID
```mermaid
flowchart TD
    A[Atomicity - all or nothing] --> ACID
    C[Consistency - valid state] --> ACID
    I[Isolation - concurrent safety] --> ACID
    D[Durability - survives crash] --> ACID
```

```sql
BEGIN;
UPDATE account SET balance = balance - 100 WHERE id = 1;
UPDATE account SET balance = balance + 100 WHERE id = 2;
COMMIT;
```

## Isolation levels
| Level | Dirty read | Non-repeatable read | Phantom read |
|-------|-----------|---------------------|--------------|
| READ UNCOMMITTED | Yes | Yes | Yes |
| READ COMMITTED | No | Yes | Yes |
| REPEATABLE READ | No | No | Yes* |
| SERIALIZABLE | No | No | No |

\*Some engines (InnoDB) prevent phantoms via gap locks at REPEATABLE READ.

## Read phenomena
- **Dirty read** — reading uncommitted data.
- **Non-repeatable read** — same row changes between reads.
- **Phantom read** — new rows appear for a repeated range query.

## Locking
```sql
SELECT * FROM account WHERE id = 1 FOR UPDATE;  -- row lock
```
- **Optimistic locking** — version column, check on update.
- **Pessimistic locking** — lock rows up front.
- Deadlocks occur when transactions acquire locks in different orders → keep
  lock order consistent and keep transactions short.

## Common Pitfalls
- Wrapping functions around indexed columns (`WHERE YEAR(d) = 2026`).
- Implicit type conversions disabling indexes.
- Long-running transactions holding locks.
- Assuming READ COMMITTED prevents phantoms.
- `SELECT FOR UPDATE` on large ranges → contention.

## Revision Points
1. Indexes = faster reads, slower writes.
2. Composite index uses leftmost-prefix matching.
3. `EXPLAIN` reveals index usage.
4. ACID = Atomicity, Consistency, Isolation, Durability.
5. Isolation levels trade consistency for concurrency.

## Practice Exercises

1. **Basic — Add an index.** Run `CREATE INDEX idx_email ON customer(email);` then `EXPLAIN SELECT * FROM customer WHERE email='a@b.com';`. Expected: `type: ref`, `key: idx_email` (not `ALL`).
2. **Intermediate — Leftmost prefix.** With `INDEX idx_a_b_c ON t(a,b,c)`, `WHERE a=? AND b=?` uses it; `WHERE b=?` does not. Expected: first plan shows the index, second shows `key: NULL`/`ALL`.
3. **Challenge — Safe transfer.** `BEGIN; SELECT * FROM account WHERE id=1 FOR UPDATE;` debit, credit, `COMMIT`; on failure `ROLLBACK`. Expected: a failed step leaves both balances unchanged.
