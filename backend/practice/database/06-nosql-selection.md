# 06 - NoSQL & Database Selection — Practice

Source: [06 - NoSQL & Database Selection](../../database/notes/06-nosql-selection.md)

## Practice Exercises

1. **Basic — Cache a session in Redis.** `SET user:1 '{"name":"Arjun"}'`, `EXPIRE user:1 3600`, then `GET user:1`. Expected: the JSON string is returned and `TTL user:1` is near `3600`.
2. **Intermediate — Query embedded orders.** In MongoDB, store orders inside a user document and run `db.users.find({"orders.total": {$gt: 50}})`. Expected: only users having an order over `50`.
3. **Challenge — Polyglot choice.** Map sessions→Redis, orders/payments→PostgreSQL, recommendations→Neo4j, and justify each by access pattern and consistency need. Expected: a one-line rationale per store (TTL cache, ACID, graph traversal).
