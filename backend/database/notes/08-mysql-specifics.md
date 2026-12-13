# 08 - MySQL Specifics

## Overview
MySQL (and its fork MariaDB) is the most common relational database in Java full
stack projects. While it follows SQL standards, it has important
**MySQL-specific** behaviors: storage engines (InnoDB vs MyISAM), data types,
`AUTO_INCREMENT`, `ON DUPLICATE KEY UPDATE`, JSON columns, `EXPLAIN`, and
dialect quirks. This note covers what you need to use MySQL effectively and
avoid surprises.

## Why it matters
- Spring Boot + MySQL is the default teaching/production stack.
- Engine choice affects transactions, foreign keys, and performance.
- MySQL's permissive defaults can hide bugs (silent truncation, zero dates).

---

## Storage engines
| Engine | Transactions | Foreign keys | Use |
|--------|--------------|--------------|-----|
| **InnoDB** | yes (ACID) | yes | **default; use this** |
| MyISAM | no | no | legacy, read-only |
| MEMORY | no | no | temp fast data |

```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```
```mermaid
flowchart TD
    Engine{"Storage engine?"} -->|InnoDB| Full["ACID + FK + row-level locks ✅"]
    Engine -->|MyISAM| Legacy["No transactions/FK ❌"]
```

> Always use **InnoDB** unless you have a specific reason. MyISAM cannot roll
> back and ignores foreign keys.

---

## Data types (best choices)
| Purpose | Type | Notes |
|---------|------|-------|
| Integer id | `BIGINT UNSIGNED` / `INT` | `AUTO_INCREMENT` |
| Money | `DECIMAL(19,4)` | never use `FLOAT`/`DOUBLE` for money |
| Short text | `VARCHAR(n)` | length in chars |
| Long text | `TEXT` / `LONGTEXT` | stored off-row |
| Boolean | `TINYINT(1)` | MySQL has no real `BOOLEAN` |
| Date | `DATE` | no time |
| Timestamp | `DATETIME` / `TIMESTAMP` | `TIMESTAMP` is UTC-converted, range-limited |
| JSON | `JSON` | native binary JSON |
| UUID | `CHAR(36)` / `BINARY(16)` | binary saves space |

> `utf8mb4` (not `utf8`) — full Unicode including emoji. Set it on the
> database/table/connection.

---

## `AUTO_INCREMENT`
```sql
CREATE TABLE orders (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  ...
);
INSERT INTO orders (...) VALUES (...);
SELECT LAST_INSERT_ID();          -- id of the row just inserted (per connection)
```
- IDs are unique but **not gap-free** (rollbacks/failed inserts leave gaps).
- `LAST_INSERT_ID()` is per-connection — safe in connection pools.
- JDBC: use `RETURN_GENERATED_KEYS` instead.

---

## Upsert — `INSERT ... ON DUPLICATE KEY UPDATE`
```sql
INSERT INTO counters (name, count) VALUES ('visits', 1)
ON DUPLICATE KEY UPDATE count = count + 1;
```
- Requires a `UNIQUE`/`PRIMARY KEY` to conflict on.
- Portable alternatives: `MERGE` (SQL standard), `INSERT ... ON CONFLICT`
  (PostgreSQL).

---

## JSON columns
```sql
CREATE TABLE events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  payload JSON
);

INSERT INTO events (payload) VALUES ('{"type":"click","x":10}');

SELECT payload->>'$.type' AS type
FROM events
WHERE JSON_EXTRACT(payload, '$.type') = 'click';
```
- `->` returns JSON; `->>` returns text.
- Can index generated columns derived from JSON for performance.
- Use JSON for flexible metadata, **not** as a replacement for proper schema.

---

## `EXPLAIN` — read query plans
```sql
EXPLAIN SELECT * FROM orders WHERE customer_id = 42;
```
| Column | Meaning |
|--------|---------|
| `type` | access method (`const` > `ref` > `range` > `ALL` worst) |
| `key` | index used |
| `rows` | estimated rows examined |
| `Extra` | `Using index`, `Using filesort`, `Using temporary` |

```mermaid
flowchart LR
    Q["Query"] --> EX["EXPLAIN"]
    EX --> T{"type = ALL?"}
    T -->|yes| Bad["Full table scan → add index"]
    T -->|no| Good["Index used ✅"]
```
- `type: ALL` = full scan (bad for large tables).
- `Using filesort`/`Using temporary` on big results → tune indexes/query.

---

## Indexes in MySQL
```sql
CREATE INDEX idx_email ON users(email);
CREATE UNIQUE INDEX ux_username ON users(username);
CREATE INDEX idx_name_created ON users(last_name, created_at);  -- composite
CREATE FULLTEXT INDEX ft_bio ON users(bio);                     -- text search
```
- Prefix indexes for long strings: `INDEX(url(191))`.
- Composite indexes follow the **leftmost prefix** rule.
- InnoDB primary key is **clustered** — rows stored by PK order (use a
  narrow, monotonic PK like `AUTO_INCREMENT BIGINT`).

---

## Transactions
```sql
START TRANSACTION;
UPDATE accounts SET balance = balance - 100 WHERE id = 1;
UPDATE accounts SET balance = balance + 100 WHERE id = 2;
COMMIT;
-- or ROLLBACK;
```
```sql
SELECT @@transaction_isolation;         -- default REPEATABLE READ
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
```
- MySQL's default isolation is **REPEATABLE READ** (differs from many DBs).
- InnoDB uses MVCC for reads + row-level locks for writes.

---

## Dialect quirks to know
| Topic | MySQL behavior |
|-------|----------------|
| String quotes | `'single'` for strings, `` `backticks` `` for identifiers |
| `LIMIT` | `LIMIT offset, count` |
| `IFNULL` | 2-arg, not `COALESCE`-standard |
| `CONCAT` | returns NULL if any arg NULL |
| `GROUP_CONCAT` | group string aggregation |
| Silent truncation | strict mode off truncates data (⚠️ enable strict) |
| Zero dates | `'0000-00-00'` legacy (avoid) |
| `LIKE` case | case-insensitive by default (collation) |
| Boolean | `TINYINT(1)` |
| `REPLACE` | also an `INSERT` variant (upsert) |

### Enable strict mode
```sql
SET sql_mode = 'STRICT_TRANS_TABLES,NO_ZERO_DATE,ONLY_FULL_GROUP_BY';
```
`ONLY_FULL_GROUP_BY` forces correct `GROUP BY` (non-aggregated columns must be
grouped) — a common source of errors when migrating from lenient setups.

---

## Connecting from Java
```java
String url = "jdbc:mysql://localhost:3306/shop"
    + "?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
Connection c = DriverManager.getConnection(url, "app", password);
```
- Use the `com.mysql:mysql-connector-j` driver (Connector/J 8+).
- `serverTimezone=UTC` avoids timestamp skew.
- Always use a connection pool (HikariCP) in apps.

---

## Backup & maintenance (basics)
```bash
mysqldump -u root -p shop > shop.sql      # logical backup
mysql -u root -p shop < shop.sql          # restore
```
```sql
ANALYZE TABLE users;   -- refresh optimizer statistics
OPTIMIZE TABLE users;  -- defragment (use sparingly)
```

## Common Pitfalls
- Using MyISAM and expecting transactions/foreign keys.
- `FLOAT`/`DOUBLE` for money (rounding errors) — use `DECIMAL`.
- `utf8` instead of `utf8mb4` (breaks emoji/4-byte chars).
- Disabling strict mode → silent data truncation.
- Missing index on foreign keys (slow joins, lock contention).
- `ONLY_FULL_GROUP_BY` errors when selecting non-aggregated columns.
- Applying functions to indexed columns in `WHERE`.
- Forgetting `serverTimezone`/UTC → timestamp bugs in Java.

## Revision Points
1. InnoDB is the default and the only sane choice (ACID + FK).
2. Use `utf8mb4`, `DECIMAL` for money, `BIGINT` auto-increment PKs.
3. `ON DUPLICATE KEY UPDATE` = upsert; `LAST_INSERT_ID()` = last id.
4. `EXPLAIN` reveals scans vs index use; avoid `type: ALL`.
5. Default isolation is REPEATABLE READ; InnoDB uses MVCC + row locks.
6. Enable strict mode + `ONLY_FULL_GROUP_BY` for correctness.
7. Composite indexes follow leftmost-prefix; PK is clustered in InnoDB.

## Practice Exercises

1. **Basic — Upsert a counter.** Run `INSERT INTO counters(name,count) VALUES('visits',1) ON DUPLICATE KEY UPDATE count=count+1;` twice. Expected: `counters` has one row `visits | 2`.
2. **Intermediate — Filter JSON.** With `events(payload JSON)` holding `{"type":"click"}`, run `SELECT payload->>'$.type' FROM events WHERE payload->>'$.type'='click';`. Expected: only `click` rows, returned as text.
3. **Challenge — Engine + index check.** Create `users` with `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4`, add `INDEX idx_email(email)`, then `EXPLAIN SELECT * FROM users WHERE email='a@b.com';`. Expected: `type: ref`, `key: idx_email`, and no `ALL`.
