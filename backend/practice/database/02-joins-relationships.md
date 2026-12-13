# 02 - Joins and Relationships — Practice

Source: [02 - Joins and Relationships](../../database/notes/02-joins-relationships.md)

## Practice Exercises

```sql
-- customer(id,name): (1,'Arjun'),(2,'Mia'),(3,'Zara')
-- orders(id,customer_id,total): (10,1,99.5),(11,1,20.0),(12,2,15.0)
```
1. **Basic — Inner join.** `SELECT c.name, o.total FROM customer c JOIN orders o ON o.customer_id=c.id;` Expected: `Arjun|99.5`, `Arjun|20.0`, `Mia|15.0` (3 rows).
2. **Intermediate — Customers without orders.** `SELECT c.name FROM customer c LEFT JOIN orders o ON o.customer_id=c.id WHERE o.id IS NULL;` Expected: `Zara`.
3. **Challenge — Spend per customer.** `SELECT c.name, COUNT(o.id) n, COALESCE(SUM(o.total),0) spent FROM customer c LEFT JOIN orders o ON o.customer_id=c.id GROUP BY c.id,c.name;` Expected: `Arjun|2|119.5`, `Mia|1|15.0`, `Zara|0|0`.
