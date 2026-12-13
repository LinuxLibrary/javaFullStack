# 06 - JDBC Advanced — Practice

Source: [06 - JDBC Advanced](../../advancedJava/notes/06-jdbc-advanced.md)

## Practice Exercises

1. **Basic — Parameterized lookup.** Query `SELECT id, name FROM users WHERE active = ?` with `ps.setBoolean(1, true)`. Expected: only active users, and input `' OR '1'='1` is treated as data.
2. **Intermediate — Atomic transfer.** With `setAutoCommit(false)`, debit and credit accounts, then `commit()`; on insufficient balance `rollback()`. Expected: balances unchanged after a failed transfer.
3. **Challenge — Bulk insert with keys.** Batch-insert 1000 rows into `logs` and read `getGeneratedKeys()`. Expected: ids `1..1000` returned with one `executeBatch()` round-trip.
