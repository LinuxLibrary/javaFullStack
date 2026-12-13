# 07 - SQL Functions & NULL Handling — Practice

Source: [07 - SQL Functions & NULL Handling](../../database/notes/07-sql-functions-null-handling.md)

## Practice Exercises

1. **Basic — NULL-safe display.** With rows `('Arjun',NULL,'Arjun')`, `('Mia',NULL,NULL)`, run `SELECT COALESCE(nickname, first_name, 'anonymous') FROM users;`. Expected: `Arjun`, `anonymous`.
2. **Intermediate — Salary bands.** `SELECT name, CASE WHEN salary>=100000 THEN 'senior' WHEN salary>=60000 THEN 'mid' ELSE 'junior' END band FROM employees;`. Expected: `150000→senior`, `70000→mid`, `40000→junior`.
3. **Challenge — Safe ratio + date grouping.** Use `total / NULLIF(count,0)` to avoid divide-by-zero, and `DATE_FORMAT(created_at,'%Y-%m')` grouping for rows in the last 30 days. Expected: no errors; `count=0` yields `NULL`, and results group by month.
