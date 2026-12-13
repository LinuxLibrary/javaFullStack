# 08 - MySQL Specifics — Practice

Source: [08 - MySQL Specifics](../../database/notes/08-mysql-specifics.md)

## Practice Exercises

1. **Basic — Upsert a counter.** Run `INSERT INTO counters(name,count) VALUES('visits',1) ON DUPLICATE KEY UPDATE count=count+1;` twice. Expected: `counters` has one row `visits | 2`.
2. **Intermediate — Filter JSON.** With `events(payload JSON)` holding `{"type":"click"}`, run `SELECT payload->>'$.type' FROM events WHERE payload->>'$.type'='click';`. Expected: only `click` rows, returned as text.
3. **Challenge — Engine + index check.** Create `users` with `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4`, add `INDEX idx_email(email)`, then `EXPLAIN SELECT * FROM users WHERE email='a@b.com';`. Expected: `type: ref`, `key: idx_email`, and no `ALL`.
