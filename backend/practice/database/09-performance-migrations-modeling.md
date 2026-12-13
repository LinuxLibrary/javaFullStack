# 09 - Query Performance, Schema Migrations & Data Modeling — Practice

Source: [09 - Query Performance, Schema Migrations & Data Modeling](../../database/notes/09-performance-migrations-modeling.md)

## Practice Exercises

1. **Basic — Index the filter+sort.** Add `CREATE INDEX idx_customer_date ON orders(customer_id, created_at);` and `EXPLAIN` a `WHERE customer_id=? ORDER BY created_at DESC LIMIT 20`. Expected: `key: idx_customer_date` and no `Using filesort`.
2. **Intermediate — Keyset vs offset.** Page 21 of 20-row pages: compare `LIMIT 20 OFFSET 400` with `WHERE id > :lastSeenId ORDER BY id LIMIT 20`. Expected: both return rows 401–420, but keyset avoids scanning discarded rows.
3. **Challenge — Add a migration.** Create `V1__create_users.sql` then `V2__add_email_index.sql` (never edit `V1`); let Flyway apply them. Expected: `flyway_schema_history` lists versions `1` and `2`, and `users(email)` is indexed.
