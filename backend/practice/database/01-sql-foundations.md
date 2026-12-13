# 01 - SQL Foundations (DDL, DML, DQL, DCL) — Practice

Source: [01 - SQL Foundations (DDL, DML, DQL, DCL)](../../database/notes/01-sql-foundations.md)

## Practice Exercises

```sql
-- customer(name, city, phone)
-- ('Arjun','Hyderabad','111'), ('Mia','Pune',NULL),
-- ('Asha','Hyderabad','222'), ('Ravi','Pune','333')
```
1. **Basic — Prefix filter.** `SELECT name FROM customer WHERE name LIKE 'A%';` Expected: `Arjun`, `Asha`.
2. **Intermediate — Filtered groups.** `SELECT city, COUNT(*) c FROM customer GROUP BY city HAVING COUNT(*) > 1;` Expected: `Hyderabad | 2`, `Pune | 2`.
3. **Challenge — Missing values.** `SELECT name, COALESCE(phone,'N/A') FROM customer WHERE phone IS NULL;` Expected: `Mia | N/A`.
