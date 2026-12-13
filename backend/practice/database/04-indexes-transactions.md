# 04 - Indexes, Transactions and Concurrency — Practice

Source: [04 - Indexes, Transactions and Concurrency](../../database/notes/04-indexes-transactions.md)

## Practice Exercises

1. **Basic — Add an index.** Run `CREATE INDEX idx_email ON customer(email);` then `EXPLAIN SELECT * FROM customer WHERE email='a@b.com';`. Expected: `type: ref`, `key: idx_email` (not `ALL`).
2. **Intermediate — Leftmost prefix.** With `INDEX idx_a_b_c ON t(a,b,c)`, `WHERE a=? AND b=?` uses it; `WHERE b=?` does not. Expected: first plan shows the index, second shows `key: NULL`/`ALL`.
3. **Challenge — Safe transfer.** `BEGIN; SELECT * FROM account WHERE id=1 FOR UPDATE;` debit, credit, `COMMIT`; on failure `ROLLBACK`. Expected: a failed step leaves both balances unchanged.
