# 01 - SQL Foundations (DDL, DML, DQL, DCL)

## Overview
SQL (Structured Query Language) is used to define, manipulate, and query
relational databases. It is grouped into sublanguages: **DDL** (structure),
**DML** (data), **DQL** (queries), **DCL** (permissions), and **TCL**
(transactions).

## Why it matters
- Every backend persists data in a relational database.
- SQL is the lingua franca of data — ORMs still generate SQL.
- Interviewers test joins, aggregation, and indexing heavily.

## Diagram — SQL sublanguages
```mermaid
flowchart TD
    SQL[SQL] --> DDL["DDL<br/>CREATE, ALTER, DROP, TRUNCATE"]
    SQL --> DML["DML<br/>INSERT, UPDATE, DELETE"]
    SQL --> DQL["DQL<br/>SELECT"]
    SQL --> DCL["DCL<br/>GRANT, REVOKE"]
    SQL --> TCL["TCL<br/>COMMIT, ROLLBACK, SAVEPOINT"]
```

## DDL — define structure
```sql
CREATE TABLE customer (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) UNIQUE NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE customer ADD COLUMN phone VARCHAR(20);

DROP TABLE customer;
TRUNCATE TABLE customer;   -- removes all rows, keeps structure
```

## DML — change data
```sql
INSERT INTO customer (name, email)
VALUES ('Arjun', 'arjun@example.com');

UPDATE customer
   SET name = 'Arjun S'
 WHERE id = 1;

DELETE FROM customer WHERE id = 1;
```

## DQL — query data
```sql
SELECT id, name, email
  FROM customer
 WHERE name LIKE 'A%'
 ORDER BY created_at DESC
 LIMIT 10 OFFSET 0;
```

### SELECT clause order (logical)
```mermaid
flowchart LR
    FROM --> WHERE --> GROUPBY["GROUP BY"] --> HAVING --> SELECT --> ORDERBY["ORDER BY"] --> LIMIT
```

## Filtering
```sql
WHERE age > 18 AND city = 'Hyderabad'
WHERE age BETWEEN 18 AND 30
WHERE name IN ('Arjun', 'Mia')
WHERE email IS NULL
WHERE name LIKE 'A%'          -- starts with A
WHERE name LIKE '%son%'       -- contains
WHERE name LIKE '_rjun'       -- one char then rjun
```

## Aggregation
```sql
SELECT city, COUNT(*) AS customers, AVG(age) AS avg_age
  FROM customer
 GROUP BY city
HAVING COUNT(*) > 10
 ORDER BY customers DESC;
```

| Function | Purpose |
|----------|---------|
| `COUNT`, `SUM`, `AVG`, `MIN`, `MAX` | Aggregate |
| `GROUP BY` | Group rows |
| `HAVING` | Filter groups (after aggregation) |
| `DISTINCT` | Unique rows |

**`WHERE` filters rows before grouping; `HAVING` filters groups after.**

## NULL semantics
- `NULL` means unknown, not empty.
- Comparisons with `NULL` yield `UNKNOWN` — use `IS NULL` / `IS NOT NULL`.
- `COALESCE(a, b)` returns the first non-null.
```sql
SELECT COALESCE(phone, 'N/A') AS phone FROM customer;
```

## Constraints
| Constraint | Meaning |
|------------|---------|
| `PRIMARY KEY` | Unique + not null |
| `FOREIGN KEY` | Referential integrity |
| `UNIQUE` | No duplicates |
| `NOT NULL` | Must have value |
| `CHECK` | Domain validation |
| `DEFAULT` | Default value |

## DCL & TCL
```sql
GRANT SELECT ON customer TO analyst;
REVOKE SELECT ON customer FROM analyst;

BEGIN;
UPDATE account SET balance = balance - 100 WHERE id = 1;
UPDATE account SET balance = balance + 100 WHERE id = 2;
COMMIT;      -- or ROLLBACK;
```

## Common Pitfalls
- Using `SELECT *` in production (fragile, extra I/O).
- `NULL` comparisons with `=` instead of `IS NULL`.
- Filtering aggregates in `WHERE` instead of `HAVING`.
- Forgetting `WHERE` in `UPDATE`/`DELETE` → mass changes.
- Assuming `TRUNCATE` can be rolled back (it is DDL in many engines).

## Revision Points
1. DDL defines, DML changes, DQL reads, DCL grants, TCL commits.
2. Logical clause order: FROM → WHERE → GROUP BY → HAVING → SELECT →
   ORDER BY → LIMIT.
3. `WHERE` filters rows; `HAVING` filters groups.
4. `NULL` is unknown; use `IS NULL` and `COALESCE`.
5. Constraints enforce integrity.

## Practice Exercises

```sql
-- customer(name, city, phone)
-- ('Arjun','Hyderabad','111'), ('Mia','Pune',NULL),
-- ('Asha','Hyderabad','222'), ('Ravi','Pune','333')
```
1. **Basic — Prefix filter.** `SELECT name FROM customer WHERE name LIKE 'A%';` Expected: `Arjun`, `Asha`.
2. **Intermediate — Filtered groups.** `SELECT city, COUNT(*) c FROM customer GROUP BY city HAVING COUNT(*) > 1;` Expected: `Hyderabad | 2`, `Pune | 2`.
3. **Challenge — Missing values.** `SELECT name, COALESCE(phone,'N/A') FROM customer WHERE phone IS NULL;` Expected: `Mia | N/A`.
