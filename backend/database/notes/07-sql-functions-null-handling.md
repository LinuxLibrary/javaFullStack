# 07 - SQL Functions & NULL Handling

## Overview
Beyond basic `SELECT`, SQL provides **scalar functions** (string, numeric, date,
null-handling, conditional) and **aggregate functions** that transform and
summarize data. Mastering these — especially `NULL` semantics, which surprise
beginners — is essential for writing correct queries and portable SQL.

## Why it matters
- Real queries constantly reshape, format, and conditionally transform data.
- `NULL` propagation causes subtle wrong answers (not errors).
- Knowing dialect differences keeps queries portable across MySQL, Postgres,
  SQL Server, Oracle.

---

## Aggregate functions
| Function | Returns |
|----------|---------|
| `COUNT(*)` | rows (incl. NULLs) |
| `COUNT(col)` | non-NULL values |
| `COUNT(DISTINCT col)` | distinct non-NULL |
| `SUM`, `AVG`, `MIN`, `MAX` | numeric/date aggregates |
| `GROUP_CONCAT` (MySQL) / `STRING_AGG` (PG) | concatenate per group |

```sql
SELECT dept_id,
       COUNT(*)              AS headcount,
       COUNT(manager_id)     AS with_manager,
       ROUND(AVG(salary), 2) AS avg_salary
FROM employees
GROUP BY dept_id
HAVING COUNT(*) > 5;
```
> `WHERE` filters rows **before** grouping; `HAVING` filters **groups after**
> aggregation.

---

## NULL semantics (the big gotcha)
`NULL` means "unknown", not zero or empty string.
```sql
NULL = NULL        -- NULL (not true!)
NULL <> 5          -- NULL
NULL + 10          -- NULL
1 + NULL           -- NULL
```
Any comparison/arithmetic with `NULL` yields `NULL` (treated as false in
`WHERE`). Test with `IS NULL` / `IS NOT NULL`:
```sql
WHERE manager_id IS NULL          -- correct
WHERE manager_id = NULL           -- NEVER matches
```

### NULL functions
| Function | Behavior |
|----------|----------|
| `COALESCE(a, b, c)` | first non-NULL (standard) |
| `NULLIF(a, b)` | NULL if `a = b`, else `a` |
| `IFNULL(a, b)` | MySQL 2-arg coalesce |
| `ISNULL(a, b)` | SQL Server 2-arg |

```sql
SELECT COALESCE(nickname, first_name, 'anonymous') AS display_name
FROM users;

-- Avoid division by zero
SELECT total / NULLIF(count, 0) AS ratio FROM stats;
```

### 3-valued logic
```mermaid
flowchart TD
    A["Predicate"] --> T["TRUE"]
    A --> F["FALSE"]
    A --> U["UNKNOWN (NULL)"]
    U -->|WHERE keeps only TRUE| Skip["row excluded"]
```

`NOT (NULL)` is still `NULL`. Aggregates ignore NULLs (except `COUNT(*)`).

---

## Conditional expressions

### `CASE`
```sql
SELECT name,
       salary,
       CASE
           WHEN salary >= 100000 THEN 'senior'
           WHEN salary >= 60000  THEN 'mid'
           ELSE 'junior'
       END AS band
FROM employees;
```
Simple form:
```sql
CASE status WHEN 'A' THEN 'Active' WHEN 'I' THEN 'Inactive' ELSE 'Unknown' END
```

### `IIF` / `IF` (dialect)
```sql
IF(score >= 50, 'pass', 'fail')   -- MySQL
IIF(score >= 50, 'pass', 'fail')  -- SQL Server
```

```mermaid
flowchart LR
    Row --> Case{"salary >= 100000?"}
    Case -->|yes| Senior["'senior'"]
    Case -->|no| Case2{"salary >= 60000?"}
    Case2 -->|yes| Mid["'mid'"]
    Case2 -->|no| Junior["'junior'"]
```

---

## String functions
| Task | MySQL / standard |
|------|------------------|
| Length | `LENGTH(s)` (bytes), `CHAR_LENGTH(s)` (chars) |
| Case | `UPPER(s)`, `LOWER(s)` |
| Trim | `TRIM(s)`, `LTRIM`, `RTRIM` |
| Substring | `SUBSTRING(s, start, len)` |
| Replace | `REPLACE(s, from, to)` |
| Concat | `CONCAT(a, b)`, `||` (standard) |
| Find | `LOCATE(sub, s)`, `INSTR`, `POSITION` |
| Left/right | `LEFT(s, n)`, `RIGHT(s, n)` |
| Pad | `LPAD(s, n, p)`, `RPAD` |

```sql
SELECT CONCAT(UPPER(LEFT(first_name, 1)), LOWER(SUBSTRING(first_name, 2)))
         AS formatted
FROM users;

SELECT REPLACE(phone, '-', '') AS digits FROM contacts;
```
> `CONCAT` with a `NULL` argument yields `NULL` in most databases — wrap with
> `COALESCE`.

---

## Numeric functions
```sql
ABS(-5)          -- 5
ROUND(3.14159, 2)  -- 3.14
CEIL(3.2) / CEILING -- 4
FLOOR(3.8)       -- 3
MOD(10, 3)       -- 1
POWER(2, 10)     -- 1024
TRUNCATE(3.789, 1) -- 3.7 (MySQL)
```

---

## Date & time functions
| Task | MySQL | PostgreSQL |
|------|-------|------------|
| Now | `NOW()`, `CURDATE()` | `NOW()`, `CURRENT_DATE` |
| Add interval | `DATE_ADD(d, INTERVAL 7 DAY)` | `d + INTERVAL '7 days'` |
| Diff (days) | `DATEDIFF(a, b)` | `a - b` (integer days) |
| Format | `DATE_FORMAT(d, '%Y-%m')` | `TO_CHAR(d, 'YYYY-MM')` |
| Extract | `YEAR(d)`, `MONTH(d)` | `EXTRACT(YEAR FROM d)` |

```sql
-- MySQL: users created in the last 30 days, grouped by month
SELECT DATE_FORMAT(created_at, '%Y-%m') AS month, COUNT(*)
FROM users
WHERE created_at >= NOW() - INTERVAL 30 DAY
GROUP BY month;
```
```mermaid
flowchart LR
    Now["NOW()"] --> Sub["- INTERVAL 30 DAY"]
    Sub --> Filter["WHERE created_at >= ..."]
    Filter --> Group["GROUP BY formatted month"]
```

> Store timestamps in **UTC** (`TIMESTAMP` / `timestamptz`); format at the
> presentation layer. Avoid functions on indexed columns in `WHERE` (they defeat
> the index).

---

## Grouping helpers
```sql
GROUP BY ROLLUP(dept_id, role)    -- subtotal + grand total
GROUP BY GROUPING SETS ((dept_id), (role), ())
```
Window-style within groups:
```sql
SELECT dept_id, name, salary,
       RANK() OVER (PARTITION BY dept_id ORDER BY salary DESC) AS rnk
FROM employees;
```
(Full window coverage is in note 05.)

---

## Common Pitfalls
- `= NULL` instead of `IS NULL`.
- Counting wrong: `COUNT(col)` skips NULLs vs `COUNT(*)`.
- `CONCAT` returning NULL when any argument is NULL.
- Applying functions to indexed columns in `WHERE` (kills index use).
- Using `HAVING` where `WHERE` suffices (slower).
- Relying on dialect-specific functions (`IFNULL`, `DATE_FORMAT`) in portable
  code.
- String length confusion: bytes vs characters with multibyte text.
- `SUM` returning NULL for empty groups (wrap with `COALESCE`).

## Revision Points
1. `WHERE` filters rows; `HAVING` filters after aggregation.
2. `NULL` is unknown: comparisons yield `NULL`; use `IS NULL`.
3. `COALESCE`/`NULLIF` handle NULLs and divide-by-zero safely.
4. `CASE` enables inline conditional logic.
5. Aggregates ignore NULL (except `COUNT(*)`).
6. Date/numeric/string functions are dialect-specific — verify portability.
7. Avoid wrapping indexed columns in functions in `WHERE`.

## Practice Exercises

1. **Basic — NULL-safe display.** With rows `('Arjun',NULL,'Arjun')`, `('Mia',NULL,NULL)`, run `SELECT COALESCE(nickname, first_name, 'anonymous') FROM users;`. Expected: `Arjun`, `anonymous`.
2. **Intermediate — Salary bands.** `SELECT name, CASE WHEN salary>=100000 THEN 'senior' WHEN salary>=60000 THEN 'mid' ELSE 'junior' END band FROM employees;`. Expected: `150000→senior`, `70000→mid`, `40000→junior`.
3. **Challenge — Safe ratio + date grouping.** Use `total / NULLIF(count,0)` to avoid divide-by-zero, and `DATE_FORMAT(created_at,'%Y-%m')` grouping for rows in the last 30 days. Expected: no errors; `count=0` yields `NULL`, and results group by month.
