# 05 - Advanced SQL (Subqueries, Views, Stored Procedures, Window Functions)

## Overview
Beyond basic CRUD, SQL supports subqueries, CTEs, views, stored procedures,
triggers, and window functions. These tools help encapsulate logic and perform
advanced analytics directly in the database.

## Why it matters
- Complex reporting often needs subqueries/CTEs/window functions.
- Views simplify access and enforce security.
- Stored procedures centralize business logic in the database.

## Diagram — Subquery types
```mermaid
flowchart TD
    Sub[Subquery] --> Scalar["Scalar (one value)"]
    Sub --> Row["Row (one row)"]
    Sub --> Table["Table (many rows)"]
    Sub --> Correlated["Correlated (references outer query)"]
```

## Subqueries
```sql
-- Scalar: customers who spent above average
SELECT name
  FROM customer
 WHERE id IN (SELECT customer_id
                FROM orders
               GROUP BY customer_id
              HAVING SUM(total) > (SELECT AVG(total) FROM orders));

-- EXISTS
SELECT c.name
  FROM customer c
 WHERE EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id);
```

## Common Table Expressions (CTE)
A named temporary result set that makes complex queries readable.
```sql
WITH order_totals AS (
    SELECT customer_id, SUM(total) AS spent
      FROM orders
     GROUP BY customer_id
)
SELECT c.name, ot.spent
  FROM customer c
  JOIN order_totals ot ON ot.customer_id = c.id
 WHERE ot.spent > 1000;
```

### Recursive CTE
```sql
WITH RECURSIVE org AS (
    SELECT id, name, manager_id, 1 AS level
      FROM employee WHERE manager_id IS NULL
    UNION ALL
    SELECT e.id, e.name, e.manager_id, o.level + 1
      FROM employee e
      JOIN org o ON e.manager_id = o.id
)
SELECT * FROM org ORDER BY level;
```

## Views
A view is a stored query presented as a table.
```sql
CREATE VIEW active_customers AS
SELECT id, name, email
  FROM customer
 WHERE status = 'ACTIVE';

SELECT * FROM active_customers;
```
- Simplify complex queries.
- Restrict column/row access (security).
- Materialized views cache results (engine-dependent).

## Stored procedures & functions
```sql
CREATE PROCEDURE transfer_funds(
    IN from_id BIGINT, IN to_id BIGINT, IN amount DECIMAL(10,2))
BEGIN
    START TRANSACTION;
    UPDATE account SET balance = balance - amount WHERE id = from_id;
    UPDATE account SET balance = balance + amount WHERE id = to_id;
    COMMIT;
END;

CALL transfer_funds(1, 2, 100.00);
```

## Triggers
Automatically run on insert/update/delete.
```sql
CREATE TRIGGER trg_audit
AFTER UPDATE ON account
FOR EACH ROW
INSERT INTO audit_log(account_id, old_balance, new_balance, changed_at)
VALUES (OLD.id, OLD.balance, NEW.balance, NOW());
```

## Window functions
Compute across a set of rows without collapsing them.
```sql
SELECT name, dept, salary,
       RANK() OVER (PARTITION BY dept ORDER BY salary DESC) AS rank_in_dept,
       AVG(salary) OVER (PARTITION BY dept) AS dept_avg,
       SUM(salary) OVER (ORDER BY id) AS running_total
  FROM employee;
```

| Function | Purpose |
|----------|---------|
| `ROW_NUMBER()` | Sequential number |
| `RANK()` / `DENSE_RANK()` | Rank with/without gaps |
| `LAG()` / `LEAD()` | Previous/next row value |
| `NTILE(n)` | Bucketize |
| `SUM() OVER (...)` | Running/cumulative totals |

### Top N per group
```sql
SELECT * FROM (
    SELECT name, dept, salary,
           ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC) AS rn
      FROM employee
) t WHERE rn <= 3;
```

## Set operations
```sql
SELECT id FROM a
UNION          -- distinct
SELECT id FROM b;

SELECT id FROM a
UNION ALL      -- keep duplicates (faster)
SELECT id FROM b;

SELECT id FROM a INTERSECT SELECT id FROM b;
SELECT id FROM a EXCEPT    SELECT id FROM b;
```

## Common Pitfalls
- Correlated subqueries that run per row → slow.
- `UNION` vs `UNION ALL` (unnecessary dedup cost).
- Business logic split between app and stored procedures (hard to version).
- Window function in `WHERE` (must use a subquery/CTE).
- Triggers causing hidden side effects.

## Revision Points
1. Subqueries can be scalar, row, table, or correlated.
2. CTEs improve readability; recursive CTEs traverse hierarchies.
3. Views encapsulate queries and enforce security.
4. Window functions compute per-partition without collapsing rows.
5. `UNION ALL` is faster than `UNION` when duplicates are acceptable.

## Practice Exercises

1. **Basic — CTE threshold.** With `orders(customer_id, total)` rows `(1,600),(1,500),(2,300)`, `WITH t AS (SELECT customer_id, SUM(total) s FROM orders GROUP BY customer_id) SELECT * FROM t WHERE s>1000;` Expected: `1 | 1100`.
2. **Intermediate — Top 3 per department.** Use `ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC)` and filter `rn <= 3`. Expected: at most three rows per `dept`.
3. **Challenge — Org hierarchy.** A recursive CTE from `employee(id, manager_id)` where roots have `manager_id IS NULL` yields each row's `level`. Expected: the CEO at `level 1`, direct reports at `2`, and so on.
