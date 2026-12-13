# 41 - JDBC Basics (Core Java View) — Practice

Source: [41 - JDBC Basics (Core Java View)](../../coreJava/notes/41-jdbc-basics.md)

## Practice Exercises

1. **Basic — Parameterized query.** With `PreparedStatement"SELECT id, name FROM product WHERE price > ?"`, bind `100.0` and print `id - name` per row. Expected for two matches: `1 - Laptop` then `3 - Monitor`.
2. **Intermediate — Transaction commit/rollback.** Set `autoCommit(false)`, run two `executeUpdate()` inserts, `commit()` on success, `rollback()` if any returns 0. Expected: both rows present on success, none on failure.
3. **Challenge — Batch insert.** Loop products with `setString`/`setDouble`, `addBatch()`, then `executeBatch()`. Expected: returned `int[]` length equals products inserted, e.g. `inserted 3 rows`.

```java
int[] counts = ps.executeBatch();   // e.g. [1, 1, 1]
```
