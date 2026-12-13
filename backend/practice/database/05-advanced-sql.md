# 05 - Advanced SQL (Subqueries, Views, Stored Procedures, Window Functions) — Practice

Source: [05 - Advanced SQL (Subqueries, Views, Stored Procedures, Window Functions)](../../database/notes/05-advanced-sql.md)

## Practice Exercises

1. **Basic — CTE threshold.** With `orders(customer_id, total)` rows `(1,600),(1,500),(2,300)`, `WITH t AS (SELECT customer_id, SUM(total) s FROM orders GROUP BY customer_id) SELECT * FROM t WHERE s>1000;` Expected: `1 | 1100`.
2. **Intermediate — Top 3 per department.** Use `ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC)` and filter `rn <= 3`. Expected: at most three rows per `dept`.
3. **Challenge — Org hierarchy.** A recursive CTE from `employee(id, manager_id)` where roots have `manager_id IS NULL` yields each row's `level`. Expected: the CEO at `level 1`, direct reports at `2`, and so on.
